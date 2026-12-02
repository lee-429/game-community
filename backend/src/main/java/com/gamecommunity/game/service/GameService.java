package com.gamecommunity.game.service;

import com.gamecommunity.game.dto.CreateGameRequest;
import com.gamecommunity.game.dto.GameResponse;
import com.gamecommunity.game.entity.Game;
import com.gamecommunity.game.repository.GameRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GameService {
    private final GameRepository games;

    public GameService(GameRepository games) {
        this.games = games;
    }

    @Transactional(readOnly = true)
    public List<GameResponse> list() {
        return games.findAll(Sort.by("id")).stream().map(GameResponse::from).toList();
    }

    @Transactional
    public GameResponse create(CreateGameRequest input) {
        String name = input.name().strip();
        if (games.existsByName(name) || games.existsBySlug(input.slug())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 게임 이름 또는 주소입니다.");
        }
        return GameResponse.from(games.saveAndFlush(new Game(name, input.slug())));
    }
}
