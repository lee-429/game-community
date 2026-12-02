package com.gamecommunity.post.dto;

import com.gamecommunity.post.entity.PostCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PostInput(
    @NotNull PostCategory category,
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 10000) String body
) {}
