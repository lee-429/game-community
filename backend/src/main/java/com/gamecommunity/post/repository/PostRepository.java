package com.gamecommunity.post.repository;

import com.gamecommunity.board.repository.BoardPostQueries;
import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.post.entity.GamePost;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;


public interface PostRepository
    extends JpaRepository<GamePost, Long>, BoardPostQueries {

    // 인기 게시글 조회
    // 최근 7일 이내 게시글 중 조회수와 좋아요 수를 기준으로 정렬
    @EntityGraph(attributePaths = {"game", "author"})
    @Query(value = """
        select p from GamePost p
        where p.createdAt >= :since
        order by (p.views + 3 * p.likeCount) desc,
                 p.createdAt desc, p.id desc
        """,
        countQuery = """
        select count(p) from GamePost p
        where p.createdAt >= :since
        """)
    Page<GamePost> popular(Instant since, Pageable pageable);

    // 특정 사용자가 작성한 게시글을 최신순으로 조회
    @EntityGraph(attributePaths = {"game", "author"})
    Page<GamePost> findByAuthor_IdOrderByCreatedAtDescIdDesc(
        Long authorId, Pageable pageable);

    // 전체 게시글을 최신순으로 조회
    @EntityGraph(attributePaths = {"game", "author"})
    Page<GamePost> findAllByOrderByCreatedAtDescIdDesc(
        Pageable pageable);

    // 게시글 ID를 기준으로 상세 정보 조회
    @EntityGraph(attributePaths = {"game", "author"})
    @Query("select p from GamePost p where p.id = :id")
    Optional<GamePost> readPost(long id);

    // 게시글 수정 및 삭제 시 데이터 잠금 처리
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from GamePost p where p.id = :id")
    Optional<GamePost> lockPost(long id);

    // 게시글이 존재하지 않으면 예외 발생
    default GamePost lockExisting(long id) {
        return lockPost(id)
            .orElseThrow(() -> ResourceErrors.notFound("게시글"));
    }

    // 게시글 조회수 1 증가
    @Modifying
    @Query("update GamePost p set p.views = p.views + 1 where p.id = :id")
    int incrementViews(long id);
}

