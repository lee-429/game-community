
package com.gamecommunity.config;

import com.gamecommunity.security.JwtTokenProvider;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
class SecurityConfig {

    // 사용자 비밀번호를 안전하게 해시 처리하기 위한 암호화 객체 등록
    @Bean
    PasswordEncoder passwords() {
        return new BCryptPasswordEncoder();
    }

    // 환경 변수에 저장된 비밀 키를 이용해 JWT 서명에 사용할 키 생성
    @Bean
    SecretKey signingKey(@Value("${app.jwt-secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);

        // 보안을 위해 비밀 키가 32바이트 미만이면 애플리케이션 실행 중단
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET에 32바이트 이상의 무작위 비밀 값을 지정해 주세요.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // JWT 발급에 사용할 인코더 등록
    @Bean
    JwtEncoder tokenEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    // JWT 토큰 검증에 사용할 디코더 등록
    @Bean
    JwtDecoder tokenDecoder(SecretKey key) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(key)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        // 토큰 발급자(issuer)와 기본 유효성 검사 설정
        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(JwtTokenProvider.ISSUER)
        );

        return decoder;
    }

    // Spring Security의 전반적인 보안 및 접근 권한 설정
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {

        // JWT에 저장된 사용자 권한 정보를 Spring Security 권한으로 변환
        JwtGrantedAuthoritiesConverter roles =
            new JwtGrantedAuthoritiesConverter();

        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwt =
            new JwtAuthenticationConverter();

        jwt.setJwtGrantedAuthoritiesConverter(roles);

        // 인증되지 않은 사용자의 접근 시 HTTP 401 반환
        AuthenticationEntryPoint unauthorized = (req, res, err) ->
            writeError(res, 401, "로그인이 필요합니다.");

        // 로그인은 했지만 권한이 부족한 사용자의 접근 시 HTTP 403 반환
        AccessDeniedHandler forbidden = (req, res, err) ->
            writeError(res, 403, "접근 권한이 없습니다.");

        return http

            // JWT 기반 인증을 사용하므로 CSRF 보호 비활성화
            .csrf(csrf -> csrf.disable())

            // 서버 세션을 저장하지 않는 무상태(STATELESS) 인증 방식 설정
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // API별 접근 권한 설정
            .authorizeHttpRequests(auth -> auth

                // 오류 처리 요청은 인증 없이 접근 허용
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // 회원가입 및 로그인은 인증 없이 접근 가능
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                // 관리자 API는 ADMIN 권한을 가진 사용자만 접근 가능
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // 게임 등록은 관리자만 가능
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/games"
                ).hasRole("ADMIN")

                // 게임 및 게시글 조회는 누구나 접근 가능
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/games",
                    "/api/games/*/posts",
                    "/api/posts/*",
                    "/api/posts/*/comments"
                ).permitAll()

                // 게시글 조회수 증가 요청은 인증 없이 허용
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/posts/*/view"
                ).permitAll()

                // 위에서 별도로 허용하지 않은 API는 로그인한 사용자만 접근 가능
                .anyRequest().authenticated()
            )

            // 인증 실패 및 권한 부족 상황에 대한 공통 오류 처리
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden)
            )

            // JWT 토큰을 이용한 사용자 인증 처리 활성화
            .oauth2ResourceServer(oauth -> oauth
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden)
                .jwt(config ->
                    config.jwtAuthenticationConverter(jwt)
                )
            )

            .build();
    }

    // 인증 및 권한 오류 발생 시 JSON 형식으로 응답 반환
    private static void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
