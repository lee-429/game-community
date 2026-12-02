
package com.gamecommunity.comment.service;

import com.gamecommunity.comment.dto.CommentInput;
import com.gamecommunity.comment.dto.CommentView;
import com.gamecommunity.comment.entity.PostComment;
import com.gamecommunity.comment.repository.CommentRepository;
import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.common.security.ContentPermissions;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CommentService {
    private final CommentRepository comments;
    private final PostRepository posts;
    private final MemberService members;

    // 댓글, 게시글, 회원 관련 의존성 주입
    public CommentService(CommentRepository comments, PostRepository posts, MemberService members) {
        this.comments = comments;
        this.posts = posts;
        this.members = members;
    }

    // 특정 게시글의 댓글 목록 조회
    public List<CommentView> listComments(long postId) {

        // 게시글이 존재하는지 확인 (존재하지 않으면 404 예외 발생)
        if (!posts.existsById(postId)) throw ResourceErrors.notFound("게시글");

        // 댓글을 작성 시간순으로 조회하고 응답 DTO로 변환
        return comments.findByPost_IdOrderByCreatedAtAscIdAsc(postId).stream()
            .map(CommentView::from).toList();
    }

    // 게시글에 새로운 댓글 등록
    @Transactional
    public CommentView comment(long postId, CommentInput input, Principal principal) {

        // 댓글을 작성할 게시글 조회 및 동시 접근을 고려한 잠금 처리
        GamePost post = posts.lockExisting(postId);

        // 현재 로그인한 사용자 정보를 이용하여 댓글 객체 생성
        var comment = new PostComment(post, members.currentUser(principal), input.body());

        // 댓글을 데이터베이스에 저장하고 응답 DTO로 변환
        return CommentView.from(comments.save(comment));
    }

    // 기존 댓글 수정
    @Transactional
    public CommentView editComment(long id, CommentInput input, Principal principal) {

        // 수정할 댓글 조회 및 잠금
        PostComment comment = lockComment(id);

        // 댓글 작성자와 현재 사용자를 비교하여 수정 권한 확인
        ContentPermissions.requireAuthor(comment.getAuthor(), members.currentUser(principal));

        // 권한 확인 후 댓글 내용 수정
        comment.edit(input.body());

        // 수정된 댓글 정보 반환
        return CommentView.from(comment);
    }

    // 기존 댓글 삭제
    @Transactional
    public void removeComment(long id, Principal principal) {

        // 삭제할 댓글 조회 및 잠금
        PostComment comment = lockComment(id);

        // 댓글 작성자 또는 삭제 권한이 있는 사용자인지 확인
        ContentPermissions.requireDeletePermission(comment.getAuthor(), members.currentUser(principal));

        // 권한 확인이 완료된 댓글 삭제
        comments.delete(comment);
    }

    // 댓글 ID를 이용하여 댓글 조회 및 잠금
    private PostComment lockComment(long id) {
        // 댓글이 존재하지 않으면 404 예외 발생
        return comments.lockComment(id).orElseThrow(() -> ResourceErrors.notFound("댓글"));
    }
}
