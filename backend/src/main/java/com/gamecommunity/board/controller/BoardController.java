package com.gamecommunity.board.controller;

import com.gamecommunity.board.dto.BoardSearch;
import com.gamecommunity.post.dto.PostPage;
import com.gamecommunity.post.entity.PostCategory;
import com.gamecommunity.board.service.BoardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BoardController {
    private final BoardService service;

    public BoardController(BoardService service) {
        this.service = service;
    }

    @GetMapping("/games/{gameId}/posts")
    public PostPage board(@PathVariable long gameId, @RequestParam(name = "q", required = false) String query,
                          @RequestParam(required = false) PostCategory category, @RequestParam(defaultValue = "0") int page) {
        return service.board(gameId, new BoardSearch(query, category), page);
    }
}
