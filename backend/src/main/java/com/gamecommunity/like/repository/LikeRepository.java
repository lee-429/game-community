package com.gamecommunity.like.repository;

import com.gamecommunity.like.entity.PostLike;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByPost_IdAndUser_Email(Long postId, String email);
    Optional<PostLike> findByPost_IdAndUser_Id(Long postId, Long userId);
}
