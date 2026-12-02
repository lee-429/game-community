package com.gamecommunity.game.repository;

import com.gamecommunity.game.entity.Game;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {
    Optional<Game> findBySlug(String slug);
    boolean existsBySlug(String slug);
    boolean existsByName(String name);
}
