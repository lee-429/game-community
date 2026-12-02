package com.gamecommunity.game.controller;

import com.gamecommunity.game.dto.CreateGameRequest;
import com.gamecommunity.game.dto.GameResponse;
import com.gamecommunity.game.service.GameService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService games;

    public GameController(GameService games) {
        this.games = games;
    }

    @GetMapping
    public List<GameResponse> list() {
        return games.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameResponse create(@Valid @RequestBody CreateGameRequest request) {
        return games.create(request);
    }
}
