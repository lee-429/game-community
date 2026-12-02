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

    public AdminService(PostRepository posts, MemberService members) {
        this.posts = posts;
        this.members = members;
    }

    public PostPage moderate(Principal principal, int page) {
        if (!"ADMIN".equals(members.currentUser(principal).getRole())) throw ResourceErrors.forbidden();
        return PostPage.from(posts.findAllByOrderByCreatedAtDescIdDesc(PostPage.request(page)));
    }
}
