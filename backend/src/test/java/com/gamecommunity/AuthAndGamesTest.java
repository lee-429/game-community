package com.gamecommunity;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:core_tests;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt-secret=local-test-signing-key-with-over-thirty-two-bytes",
        "app.admin-email=operator@example.test", "app.admin-password=test-only-password"
})
@AutoConfigureMockMvc
class AuthAndGamesTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;

    @Test
    void aMemberCanRegisterAndSignInButOnlyTheAdminCanOpenABoard() throws Exception {
        String member = json.writeValueAsString(Map.of("email", "hero@example.test", "nickname", "게임회원",
                "password", "test-password", "role", "ADMIN"));
        http.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(member))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        http.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(member))
                .andExpect(status().isConflict());
        http.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", "hero@example.test", "password", "wrong-pass"))))
                .andExpect(status().isUnauthorized());

        String memberToken = login("HERO@example.test", "test-password");
        http.perform(get("/api/auth/me").header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nickname").value("게임회원"));

        String game = json.writeValueAsString(Map.of("name", "테스트 게임", "slug", "test-game"));
        http.perform(post("/api/games").header("Authorization", "Bearer " + memberToken)
                        .contentType(MediaType.APPLICATION_JSON).content(game))
                .andExpect(status().isForbidden());
        String adminToken = login("operator@example.test", "test-only-password");
        http.perform(post("/api/games").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(game))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.slug").value("test-game"));
        http.perform(get("/api/games")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.slug == 'test-game')]").isNotEmpty());
    }

    private String login(String email, String password) throws Exception {
        String body = json.writeValueAsString(Map.of("email", email, "password", password));
        String result = http.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(result).get("token").asText();
    }
}
