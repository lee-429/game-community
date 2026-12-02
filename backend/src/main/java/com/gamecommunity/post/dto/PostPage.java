package com.gamecommunity.post.dto;

import com.gamecommunity.post.entity.GamePost;
import java.util.List;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record PostPage(List<PostView> items, int page, int totalPages) {
    public static PageRequest request(int page) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호는 0 이상이어야 합니다.");
        }
        return PageRequest.of(page, 10);
    }

    public static PostPage from(Page<GamePost> posts) {
        var items = posts.getContent().stream().map(post -> PostView.from(post, null)).toList();
        return new PostPage(items, posts.getNumber(), posts.getTotalPages());
    }
}
