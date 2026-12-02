
package com.gamecommunity.comment.controller;

import com.gamecommunity.comment.dto.CommentInput;
import com.gamecommunity.comment.dto.CommentView;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import com.gamecommunity.comment.service.CommentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CommentController {
    private final CommentService service;

    // 댓글 서비스 의존성 주입
    public CommentController(CommentService service) {
        this.service = service;
    }

    // 특정 게시글의 댓글 목록 조회
    @GetMapping("/posts/{id}/comments")
    public List<CommentView> comments(@PathVariable long id) {
        return service.listComments(id);
    }

    // 특정 게시글에 새로운 댓글 등록
    @PostMapping("/posts/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentView comment(@PathVariable long id, @Valid @RequestBody CommentInput input, Principal principal) {
        return service.comment(id, input, principal);
    }

    // 기존 댓글 수정
    @PutMapping("/comments/{id}")
    public CommentView editComment(@PathVariable long id, @Valid @RequestBody CommentInput input, Principal principal) {
        return service.editComment(id, input, principal);
    }

    // 기존 댓글 삭제
    @DeleteMapping("/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeComment(@PathVariable long id, Principal principal) {
        service.removeComment(id, principal);
    }
}
