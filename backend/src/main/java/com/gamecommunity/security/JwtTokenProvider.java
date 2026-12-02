
package com.gamecommunity.security;

import com.gamecommunity.member.entity.AppUser;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    // JWT 발급자를 식별하기 위한 고유 값
    public static final String ISSUER = "game-community";

    // JWT 인코딩을 담당하는 객체
    private final JwtEncoder encoder;

    public JwtTokenProvider(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    // 사용자 정보를 바탕으로 JWT 인증 토큰을 발급하는 메서드
    public String issue(AppUser user) {
        // 토큰 발급 시각을 기준으로 만료 시각을 계산
        Instant now = Instant.now();

        // JWT에 포함할 사용자 정보와 토큰 관련 정보 설정
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(ISSUER)                         // 토큰 발급자
            .subject(user.getEmail())               // 토큰의 사용자 식별 정보
            .issuedAt(now)                          // 토큰 발급 시각
            .expiresAt(now.plus(Duration.ofHours(1)))   // 토큰 만료 시각 (1시간 후)
            .claim("role", user.getRole())           // 사용자 권한 정보
            .build();

        // HS256 알고리즘을 사용하여 JWT 서명 방식 설정
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        // 설정한 헤더와 사용자 정보를 바탕으로 JWT 생성 후 문자열로 반환
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
