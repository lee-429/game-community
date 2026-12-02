package com.gamecommunity.member.service;

import com.gamecommunity.common.util.EmailAddress;
import com.gamecommunity.member.dto.*;
import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.member.repository.UserRepository;
import com.gamecommunity.security.JwtTokenProvider;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtTokenProvider tokens;
    private final String dummyHash;

    public MemberService(UserRepository users, PasswordEncoder passwords, JwtTokenProvider tokens) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
        this.dummyHash = passwords.encode("unused account lookup");
    }


    @Transactional
    public MemberResponse register(RegisterRequest input) {

        // 이메일 주소 정규화 (공백 및 대소문자 등 정리)
        String email = EmailAddress.normalize(input.email());

        // 닉네임 앞뒤 공백 제거
        String nickname = input.nickname().strip();

        // 비밀번호 길이 검증
        checkPasswordLength(input.password());

        // 닉네임은 최소 2자 이상이어야 함
        if (nickname.length() < 2) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "닉네임은 2자 이상 입력해 주세요."
            );
        }

        // 이메일 또는 닉네임 중복 여부 확인
        if (users.existsByEmail(email) || users.existsByNickname(nickname)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "이미 사용 중인 이메일 또는 닉네임입니다."
            );
        }

        // 비밀번호를 암호화하고 기본 권한을 USER로 설정하여 회원 객체 생성
        AppUser member = new AppUser(
            email,
            nickname,
            passwords.encode(input.password()),
            "USER"
        );

        // 회원 정보를 데이터베이스에 저장하고 응답 DTO로 변환
        return MemberResponse.from(users.saveAndFlush(member));
    }



    @Transactional(readOnly = true) // 데이터 변경 없이 조회만 수행하는 트랜잭션
    public LoginResponse login(LoginRequest input) {

        // 비밀번호 길이 검증
        checkPasswordLength(input.password());

        // 이메일을 정규화한 후 해당 회원 정보 조회
        // 일치하는 회원이 없으면 null 반환
        AppUser user = users.findByEmail(
            EmailAddress.normalize(input.email())
        ).orElse(null);

        // 입력한 비밀번호와 저장된 암호화 비밀번호 비교
        // 사용자가 존재하지 않는 경우에도 더미 해시를 사용하여 검증 수행
        boolean matches = passwords.matches(
            input.password(),
            user == null ? dummyHash : user.getPasswordHash()
        );

        // 회원이 존재하지 않거나 비밀번호가 일치하지 않으면 로그인 실패 처리
        if (user == null || !matches) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "이메일 또는 비밀번호를 확인해 주세요."
            );
        }

        // JWT 토큰 발급 및 회원 정보를 포함한 로그인 응답 반환
        return new LoginResponse(
            tokens.issue(user),
            MemberResponse.from(user)
        );
    }


    @Transactional(readOnly = true)
    public AppUser currentUser(Principal principal) {
        if (principal != null) {
            return users.findByEmail(principal.getName()).orElseThrow(MemberService::loginRequired);
        }
        throw loginRequired();
    }

    private static ResponseStatusException loginRequired() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "다시 로그인해 주세요.");
    }

    private static void checkPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }
    }
}
