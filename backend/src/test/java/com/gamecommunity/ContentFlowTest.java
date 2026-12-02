package com.gamecommunity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:content;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.jwt-secret=mockmvc-test-signing-key-only-0123456789abcdef",
    "app.admin-email=moderation@example.test", "app.admin-password=OnlyForTests123"
})
@AutoConfigureMockMvc
class ContentFlowTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate sql;
    long gameId;
    String author;

    @BeforeEach
    void prepare() throws Exception {
        sql.update("delete from posts");
        gameId = result(request(get("/api/games"), null, null).andExpect(status().isOk())).get(0).get("id").asLong();
        author = register();
    }

    @Test
    void enforcesOwnershipAndCascadesRelatedRecords() throws Exception {
        String peer = register();
        String admin = login("moderation@example.test");
        long id = createPost("와드 위치", "시야 공략", "GUIDE");
        String path = "/api/posts/" + id;
        var changes = Map.of("title", "수정", "body", "본문", "category", "INFO");

        request(put(path), peer, changes).andExpect(status().isForbidden());
        request(delete(path), peer, null).andExpect(status().isForbidden());
        request(put(path), admin, changes).andExpect(status().isForbidden());
        request(put(path), author, changes).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("수정"));
        request(get("/api/me/posts"), peer, null).andExpect(jsonPath("$.items").isEmpty());
        request(get("/api/me/posts"), author, null).andExpect(jsonPath("$.items[0].id").value(id));
        request(get("/api/admin/posts"), peer, null).andExpect(status().isForbidden());
        request(get("/api/admin/posts"), admin, null).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(id));

        long comment = result(request(post(path + "/comments"), peer, Map.of("body", "첫 댓글"))
            .andExpect(status().isCreated())).get("id").asLong();
        String commentPath = "/api/comments/" + comment;
        request(put(commentPath), author, Map.of("body", "권한 없음")).andExpect(status().isForbidden());
        request(put(commentPath), peer, Map.of("body", "내용 수정")).andExpect(status().isOk());
        request(get(path + "/comments"), null, null).andExpect(jsonPath("$[0].body").value("내용 수정"));
        request(delete(commentPath), author, null).andExpect(status().isForbidden());
        request(delete(commentPath), admin, null).andExpect(status().isNoContent());

        request(post(path + "/comments"), peer, Map.of("body", "관련 데이터"));
        request(put(path + "/like"), peer, null).andExpect(status().isNoContent());
        request(delete(path), admin, null).andExpect(status().isNoContent());
        request(get(path), null, null).andExpect(status().isNotFound());
        assertThat(sql.queryForObject("select count(*) from post_comments where post_id = ?", Long.class, id)).isZero();
        assertThat(sql.queryForObject("select count(*) from post_likes where post_id = ?", Long.class, id)).isZero();
    }

    @Test
    void recordsExplicitViewsAndOneLikePerUser() throws Exception {
        long id = createPost("초보 가이드", "연습 모드", "GUIDE");
        String path = "/api/posts/" + id;
        request(get(path), null, null).andExpect(jsonPath("$.views").value(0));
        request(get(path), null, null).andExpect(jsonPath("$.views").value(0));
        request(post(path + "/view"), null, null).andExpect(status().isNoContent());
        request(put(path + "/like"), null, null).andExpect(status().isUnauthorized());
        for (int i = 0; i < 2; i++) request(put(path + "/like"), author, null).andExpect(status().isNoContent());
        request(get(path), author, null).andExpect(jsonPath("$.likeCount").value(1))
            .andExpect(jsonPath("$.likedByMe").value(true)).andExpect(jsonPath("$.views").value(1));
        request(get(path), null, null).andExpect(jsonPath("$.likedByMe").value(false));
        for (int i = 0; i < 2; i++) request(delete(path + "/like"), author, null).andExpect(status().isNoContent());
        request(get(path), author, null).andExpect(jsonPath("$.likeCount").value(0))
            .andExpect(jsonPath("$.likedByMe").value(false));
    }

    @Test
    void filtersBoardAndRanksOnlyPostsPublishedWithinSevenDays() throws Exception {
        long original = createPost("명중률 80%", "스킬 연습", "GUIDE");
        long second = createPost("두 번째", "스킬 패치", "INFO");
        long excluded = createPost("예전 글", "과거", "FREE");
        String board = "/api/games/" + gameId + "/posts";
        request(get(board).param("q", "%"), null, null).andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.items[0].id").value(original));
        request(get(board).param("q", "스킬").param("category", "INFO"), null, null)
            .andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.items[0].id").value(second));
        request(get(board).param("page", "-1"), null, null).andExpect(status().isBadRequest());

        Timestamp equalCreatedAt = Timestamp.from(Instant.now().minus(2, ChronoUnit.DAYS));
        sql.update("update posts set created_at = ? where id in (?, ?)", equalCreatedAt, original, second);
        sql.update("update posts set views = ?, created_at = ? where id = ?", 100,
            Timestamp.from(Instant.now().minus(8, ChronoUnit.DAYS)), excluded);
        request(get("/api/posts/popular"), null, null).andExpect(jsonPath("$.items.length()").value(2))
            .andExpect(jsonPath("$.items[0].id").value(second));
        request(put("/api/posts/" + original + "/like"), author, null).andExpect(status().isNoContent());
        for (int i = 0; i < 2; i++) request(post("/api/posts/" + second + "/view"), null, null).andExpect(status().isNoContent());
        request(get("/api/posts/popular"), null, null).andExpect(jsonPath("$.items[0].id").value(original));
    }

    private long createPost(String title, String body, String category) throws Exception {
        var input = Map.of("title", title, "body", body, "category", category);
        return result(request(post("/api/games/" + gameId + "/posts"), author, input)
            .andExpect(status().isCreated())).get("id").asLong();
    }

    private String register() throws Exception {
        String nickname = UUID.randomUUID().toString().substring(0, 12);
        String email = nickname + "@example.test";
        request(post("/api/auth/register"), null, Map.of("email", email, "nickname", nickname, "password", "OnlyForTests123"))
            .andExpect(status().isCreated());
        return login(email);
    }

    private String login(String email) throws Exception {
        return result(request(post("/api/auth/login"), null, Map.of("email", email, "password", "OnlyForTests123"))
            .andExpect(status().isOk())).get("token").asText();
    }

    private ResultActions request(MockHttpServletRequestBuilder builder, String token, Object body) throws Exception {
        if (token != null) builder.header("Authorization", "Bearer " + token);
        if (body != null) builder.contentType("application/json").content(json.writeValueAsBytes(body));
        return http.perform(builder);
    }

    private JsonNode result(ResultActions response) throws Exception {
        return json.readTree(response.andReturn().getResponse().getContentAsByteArray());
    }
}
