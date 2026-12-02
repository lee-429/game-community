package com.gamecommunity.post.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.entity.PostCategory;
import java.time.Instant;

// List responses omit the body and viewer-specific like flag.
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PostView(
    Long id, String title, PostCategory category, Long gameId, String gameName,
    Long authorId, String authorNickname, long views, long likeCount, Instant createdAt,
    String body, Boolean likedByMe
) {
    public static PostView from(GamePost post, Boolean likedByMe) {
        return new PostView(post.getId(), post.getTitle(), post.getCategory(),
            post.getGame().getId(), post.getGame().getName(),
            post.getAuthor().getId(), post.getAuthor().getNickname(), post.getViews(),
            post.getLikeCount(), post.getCreatedAt(), likedByMe == null ? null : post.getBody(), likedByMe);
    }
}
