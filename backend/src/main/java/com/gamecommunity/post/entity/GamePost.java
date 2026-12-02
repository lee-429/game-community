package com.gamecommunity.post.entity;

import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.game.entity.Game;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "posts", indexes = {
    @Index(name = "ix_posts_game_created", columnList = "game_id,created_at,id"),
    @Index(name = "ix_posts_author_created", columnList = "author_id,created_at,id"),
    @Index(name = "ix_posts_created", columnList = "created_at,id")
})
public class GamePost {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AppUser author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private PostCategory category;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false)
    private long views;

    @Column(name = "like_count", nullable = false)
    private long likeCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected GamePost() { }

    public GamePost(Game game, AppUser author, PostCategory category, String title, String body) {
        this.game = game;
        this.author = author;
        this.createdAt = Instant.now();
        edit(category, title, body);
    }

    public void edit(PostCategory category, String title, String body) {
        this.category = category;
        this.title = title.strip();
        this.body = body.strip();
    }

    public void recordLike() { likeCount++; }
    public void withdrawLike() { likeCount--; }
    public Long getId() { return id; }
    public Game getGame() { return game; }
    public AppUser getAuthor() { return author; }
    public PostCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public long getViews() { return views; }
    public long getLikeCount() { return likeCount; }
    public Instant getCreatedAt() { return createdAt; }
}
