package com.gamecommunity.board.service;

import com.gamecommunity.board.dto.BoardSearch;
import com.gamecommunity.board.repository.BoardPostQueries;
import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.game.repository.GameRepository;
import com.gamecommunity.post.dto.PostPage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BoardService {
    private final BoardPostQueries posts;
    private final GameRepository games;

    public BoardService(BoardPostQueries posts, GameRepository games) {
        this.posts = posts;
        this.games = games;
    }

    public PostPage board(long gameId, BoardSearch filter, int page) {
        if (!games.existsById(gameId)) throw ResourceErrors.notFound("게임 게시판");
        return PostPage.from(posts.board(gameId, filter.category(), filter.titleOrBodyPattern(), PostPage.request(page)));
    }
}
