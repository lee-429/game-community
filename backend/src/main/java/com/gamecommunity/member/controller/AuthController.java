package com.gamecommunity.member.controller;

import com.gamecommunity.member.dto.*;
import com.gamecommunity.member.service.MemberService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final MemberService members;

    public AuthController(MemberService members) {
        this.members = members;
    }

    @PostMapping("/register") // 회원가입 요청을 처리하는 POST API
    @ResponseStatus(HttpStatus.CREATED) // 회원가입 성공 시 HTTP 201 응답
    public MemberResponse register(
        @Valid @RequestBody RegisterRequest input) {

        // 요청으로 전달받은 회원 정보를 Service 계층에 전달
        return members.register(input);
    }


    @PostMapping("/login") // 로그인 요청을 처리하는 POST API
    public LoginResponse login(
        @Valid @RequestBody LoginRequest input) {

        // 전달받은 로그인 정보를 Service 계층에 전달
        return members.login(input);
    }


    @GetMapping("/me")
    public MemberResponse me(Principal principal) {
        return MemberResponse.from(members.currentUser(principal));
    }
}
