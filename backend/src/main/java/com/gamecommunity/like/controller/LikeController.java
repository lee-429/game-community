
package com.gamecommunity.like.controller;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import com.gamecommunity.like.service.LikeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LikeController {
    private final LikeService service;

    // 좋아요 서비스 의존성 주입
    public LikeController(LikeService service) {
        this.service = service;
    }

    // 게시글 좋아요 등록
    @PutMapping("/posts/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@PathVariable long id, Principal principal) {
        service.setLike(id, true, principal);
    }

    // 게시글 좋아요 취소
    @DeleteMapping("/posts/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable long id, Principal principal) {
        service.setLike(id, false, principal);
    }
}
