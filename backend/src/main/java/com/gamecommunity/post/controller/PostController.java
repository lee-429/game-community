
package com.gamecommunity.post.controller;

import com.gamecommunity.post.dto.PostInput;
import com.gamecommunity.post.dto.PostPage;
import com.gamecommunity.post.dto.PostView;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import com.gamecommunity.post.service.PostService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PostController {

    private final PostService service;

    // PostService 의존성 주입
    public PostController(PostService service) {
        this.service = service;
    }

    // 게시글 목록에서 인기 게시글 조회 (페이지 번호를 기준으로 조회)
    @GetMapping("/posts/popular")
    public PostPage popular(
        @RequestParam(defaultValue = "0") int page) {
        return service.popular(page);
    }

    // 로그인한 사용자가 작성한 게시글 조회
    @GetMapping("/me/posts")
    public PostPage mine(
        Principal principal,
        @RequestParam(defaultValue = "0") int page) {
        return service.mine(principal, page);
    }

    // 게시글 ID를 이용해 특정 게시글의 상세 정보 조회
    @GetMapping("/posts/{id}")
    public PostView detail(
        @PathVariable long id,
        Principal principal) {
        return service.detail(id, principal);
    }

    // 게시글 조회수 증가 처리
    @PostMapping("/posts/{id}/view")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 처리 성공 시 응답 본문 없이 204 반환
    public void recordView(@PathVariable long id) {
        service.recordView(id);
    }

    // 특정 게임 게시판에 새 게시글 등록
    @PostMapping("/games/{gameId}/posts")
    @ResponseStatus(HttpStatus.CREATED) // 게시글 생성 성공 시 HTTP 201 반환
    public PostView create(
        @PathVariable long gameId,
        @Valid @RequestBody PostInput input, // 요청 본문을 DTO로 변환하고 유효성 검사
        Principal principal) {
        return service.create(gameId, input, principal);
    }

    // 게시글 ID를 기준으로 기존 게시글 수정
    @PutMapping("/posts/{id}")
    public PostView edit(
        @PathVariable long id,
        @Valid @RequestBody PostInput input,
        Principal principal) {
        return service.edit(id, input, principal);
    }

    // 게시글 ID를 기준으로 게시글 삭제
    @DeleteMapping("/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 삭제 성공 시 HTTP 204 반환
    public void remove(
        @PathVariable long id,
        Principal principal) {
        service.remove(id, principal);
    }
}
