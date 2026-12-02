
package com.gamecommunity.post.service;

import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.common.security.ContentPermissions;
import com.gamecommunity.game.entity.Game;
import com.gamecommunity.game.repository.GameRepository;
import com.gamecommunity.like.repository.LikeRepository;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.dto.PostInput;
import com.gamecommunity.post.dto.PostPage;
import com.gamecommunity.post.dto.PostView;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository posts;
    private final GameRepository games;
    private final LikeRepository likes;
    private final MemberService members;

    // 게시글 처리에 필요한 Repository와 Service 의존성 주입
    public PostService(
        PostRepository posts,
        GameRepository games,
        LikeRepository likes,
        MemberService members) {
        this.posts = posts;
        this.games = games;
        this.likes = likes;
        this.members = members;
    }

    // 게시글 생성
    @Transactional
    public PostView create(
        long gameId,
        PostInput input,
        Principal principal) {

        // 게시글을 작성할 게임 게시판 조회 (존재하지 않으면 404 예외 발생)
        Game game = games.findById(gameId)
            .orElseThrow(() -> ResourceErrors.notFound("게임 게시판"));

        // 로그인한 사용자 정보를 바탕으로 게시글 객체 생성
        var post = new GamePost(
            game,
            members.currentUser(principal),
            input.category(),
            input.title(),
            input.body()
        );

        // 게시글을 데이터베이스에 저장하고 응답 DTO로 변환
        return PostView.from(posts.save(post), false);
    }

    // 최근 7일간의 인기 게시글 조회
    public PostPage popular(int page) {

        // 현재 시점으로부터 7일 전 시간 계산
        Instant since = Instant.now().minus(7, ChronoUnit.DAYS);

        // 조회 기간과 페이지 정보를 전달하여 인기 게시글 조회
        return PostPage.from(
            posts.popular(since, PostPage.request(page))
        );
    }

    // 로그인한 사용자가 작성한 게시글 조회
    public PostPage mine(Principal principal, int page) {

        // 현재 로그인한 사용자의 ID를 기준으로 게시글 조회
        return PostPage.from(
            posts.findByAuthor_IdOrderByCreatedAtDescIdDesc(
                members.currentUser(principal).getId(),
                PostPage.request(page)
            )
        );
    }

    // 게시글 상세 조회
    public PostView detail(long id, Principal principal) {

        // 게시글 ID를 이용하여 게시글 조회 (존재하지 않으면 404 예외 발생)
        GamePost post = posts.readPost(id)
            .orElseThrow(() -> ResourceErrors.notFound("게시글"));

        // 게시글 정보와 현재 사용자의 좋아요 여부를 함께 반환
        return PostView.from(post, likedBy(id, principal));
    }

    // 게시글 조회수 증가
    @Transactional
    public void recordView(long id) {

        // 게시글이 존재하면 조회수를 1 증가시키고, 존재하지 않으면 예외 발생
        if (posts.incrementViews(id) == 0) {
            throw ResourceErrors.notFound("게시글");
        }
    }

    // 게시글 수정
    @Transactional
    public PostView edit(
        long id,
        PostInput input,
        Principal principal) {

        // 수정할 게시글 조회 및 동시 수정 방지를 위한 잠금 처리
        GamePost post = posts.lockExisting(id);

        // 게시글 작성자와 현재 사용자를 비교하여 수정 권한 확인
        ContentPermissions.requireAuthor(
            post.getAuthor(),
            members.currentUser(principal)
        );

        // 권한 확인 후 게시글의 카테고리, 제목, 내용 수정
        post.edit(
            input.category(),
            input.title(),
            input.body()
        );

        // 수정된 게시글 정보와 현재 사용자의 좋아요 여부 반환
        return PostView.from(post, likedBy(id, principal));
    }

    // 게시글 삭제
    @Transactional
    public void remove(long id, Principal principal) {

        // 삭제할 게시글 조회 및 동시 수정 방지를 위한 잠금 처리
        GamePost post = posts.lockExisting(id);

        // 게시글 작성자 또는 삭제 권한이 있는 사용자인지 확인
        ContentPermissions.requireDeletePermission(
            post.getAuthor(),
            members.currentUser(principal)
        );

        // 권한 확인이 완료된 게시글 삭제
        posts.delete(post);
    }

    // 현재 사용자의 게시글 좋아요 여부 확인
    private boolean likedBy(long id, Principal principal) {
        // 로그인한 사용자만 좋아요 여부 확인
        return principal != null
            && likes.existsByPost_IdAndUser_Email(
            id,
            principal.getName()
        );
    }
}
