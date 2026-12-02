package com.gamecommunity.game.dto;

import com.gamecommunity.game.entity.Game;

public record GameResponse(Long id, String name, String slug) {
    public static GameResponse from(Game game) {
        return new GameResponse(game.getId(), game.getName(), game.getSlug());
    }
}
