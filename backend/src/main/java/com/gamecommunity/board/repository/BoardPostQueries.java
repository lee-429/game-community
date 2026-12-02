
package com.gamecommunity.board.repository;

import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.entity.PostCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

/**
 * 특정 게임 게시판의 게시글 조회 및 검색 기능
 */
public interface BoardPostQueries {

    // 게임 게시판, 카테고리, 제목 및 내용 검색
    @EntityGraph(attributePaths = {"game", "author"})
    @Query("""
        select p from GamePost p
        where p.game.id = :gameId
          and (:category is null or p.category = :category)
          and (:pattern is null or lower(p.title) like :pattern escape '!'
               or lower(p.body) like :pattern escape '!')
        order by p.createdAt desc, p.id desc
        """)
    Page<GamePost> board(
        long gameId,
        PostCategory category,
        String pattern,
        Pageable pageable
    );
}
