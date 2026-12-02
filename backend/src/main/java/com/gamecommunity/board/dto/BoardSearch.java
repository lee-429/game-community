package com.gamecommunity.board.dto;

import com.gamecommunity.post.entity.PostCategory;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record BoardSearch(String q, PostCategory category) {
    public String titleOrBodyPattern() {
        if (q == null || q.isBlank()) return null;
        if (q.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "검색어는 100자 이내로 입력하세요.");
        }
        String escaped = q.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }
}
