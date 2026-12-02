package com.gamecommunity.comment.repository;

import com.gamecommunity.comment.entity.PostComment;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface CommentRepository extends JpaRepository<PostComment, Long> {
    @EntityGraph(attributePaths = "author")
    List<PostComment> findByPost_IdOrderByCreatedAtAscIdAsc(Long postId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from PostComment c where c.id = :id")
    Optional<PostComment> lockComment(long id);
}
