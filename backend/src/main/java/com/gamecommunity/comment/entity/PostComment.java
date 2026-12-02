package com.gamecommunity.comment.entity;

import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.post.entity.GamePost;
import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "post_comments", indexes = @Index(name = "ix_comments_post_order", columnList = "post_id,created_at,id"))
public class PostComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private GamePost post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AppUser author;

    @Column(nullable = false, length = 1000)
    private String body;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PostComment() { }

    public PostComment(GamePost post, AppUser author, String body) {
        this.post = post;
        this.author = author;
        this.createdAt = Instant.now();
        edit(body);
    }

    public void edit(String body) { this.body = body.strip(); }
    public Long getId() { return id; }
    public AppUser getAuthor() { return author; }
    public String getBody() { return body; }
    public Instant getCreatedAt() { return createdAt; }
}
