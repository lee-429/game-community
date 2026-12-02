
package com.gamecommunity.like.service;

import com.gamecommunity.like.entity.PostLike;
import com.gamecommunity.like.repository.LikeRepository;
import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {
    private final LikeRepository likes;
    private final PostRepository posts;
    private final MemberService members;

    // 좋아요, 게시글, 회원 관련 의존성 주입
    public LikeService(LikeRepository likes, PostRepository posts, MemberService members) {
        this.likes = likes;
        this.posts = posts;
        this.members = members;
    }

    // 게시글 좋아요 등록 및 취소 처리
    @Transactional
    public void setLike(long id, boolean desired, Principal principal) {

        // 중복 요청으로 좋아요 수가 잘못 변경되지 않도록 게시글 잠금
        GamePost post = posts.lockExisting(id);

        // 현재 로그인한 사용자 정보 조회
        AppUser user = members.currentUser(principal);

        // 해당 사용자가 게시글에 좋아요를 눌렀는지 확인
        Optional<PostLike> like = likes.findByPost_IdAndUser_Id(id, user.getId());

        // 좋아요 등록 요청이고 기존 좋아요가 없는 경우
        if (desired && like.isEmpty()) {
            // 좋아요 정보 저장 및 게시글의 좋아요 수 증가
            likes.save(new PostLike(post, user));
            post.recordLike();

            // 좋아요 취소 요청이고 기존 좋아요가 있는 경우
        } else if (!desired && like.isPresent()) {
            // 좋아요 정보 삭제 및 게시글의 좋아요 수 감소
            likes.delete(like.get());
            post.withdrawLike();
        }
    }
}
