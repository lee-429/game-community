package com.gamecommunity.comment.dto;

import com.gamecommunity.comment.entity.PostComment;
import java.time.Instant;

public record CommentView(Long id, String body, Long authorId, String authorNickname, Instant createdAt) {
    public static CommentView from(PostComment comment) {
        return new CommentView(comment.getId(), comment.getBody(), comment.getAuthor().getId(),
            comment.getAuthor().getNickname(), comment.getCreatedAt());
    }
}
