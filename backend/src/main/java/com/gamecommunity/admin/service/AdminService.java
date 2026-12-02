
package com.gamecommunity.admin.service;

import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.dto.PostPage;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final PostRepository posts;
    private final MemberService members;

    // 게시글 조회와 현재 로그인한 사용자 확인을 위한 의존성 주입
    public AdminService(PostRepository posts, MemberService members) {
        this.posts = posts;
        this.members = members;
    }

    // 관리자 권한을 확인한 후 전체 게시글 목록 조회
    public PostPage moderate(Principal principal, int page) {

        // 현재 로그인한 사용자의 권한이 ADMIN인지 확인
        // 관리자가 아니면 403 Forbidden 예외 발생
        if (!"ADMIN".equals(members.currentUser(principal).getRole())) {
            throw ResourceErrors.forbidden();
        }

        // 모든 게시글을 최신 작성 순서로 조회하고 페이지 형태로 반환
        return PostPage.from(
            posts.findAllByOrderByCreatedAtDescIdDesc(PostPage.request(page))
        );
    }
}
