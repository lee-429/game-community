package com.gamecommunity.like.entity;

import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.post.entity.GamePost;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "post_likes", uniqueConstraints = @UniqueConstraint(
    name = "uq_likes_post_user", columnNames = {"post_id", "user_id"}))
public class PostLike {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private GamePost post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    protected PostLike() { }

    public PostLike(GamePost post, AppUser user) {
        this.post = post;
        this.user = user;
    }
}
