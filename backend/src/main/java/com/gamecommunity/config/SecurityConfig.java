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

    @Bean
    PasswordEncoder passwords() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey signingKey(@Value("${app.jwt-secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET에 32바이트 이상의 무작위 비밀 값을 지정해 주세요.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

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

        // 토큰 발급자(issuer) 등의 기본 유효성 검사 설정
        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(JwtTokenProvider.ISSUER)
        );

        return decoder;
    }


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

        // 권한이 없는 사용자의 접근 시 HTTP 403 반환
        AccessDeniedHandler forbidden = (req, res, err) ->
            writeError(res, 403, "접근 권한이 없습니다.");

        return http

            // CSRF 보호 비활성화
            .csrf(csrf -> csrf.disable())

            // 서버 세션을 사용하지 않는 JWT 인증 방식 설정
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // API별 접근 권한 설정
            .authorizeHttpRequests(auth -> auth

                // 오류 처리 요청은 접근 허용
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // 회원가입 및 로그인은 인증 없이 접근 가능
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                // 관리자 API는 ADMIN 권한 필요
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

                // 나머지 API는 로그인한 사용자만 접근 가능
                .anyRequest().authenticated()
            )

            // 인증 실패 및 권한 부족 시 오류 처리
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden)
            )

            // JWT 토큰을 이용한 인증 처리
            .oauth2ResourceServer(oauth -> oauth
                .authenticationEntryPoint(unauthorized)
                .accessDeniedHandler(forbidden)
                .jwt(config ->
                    config.jwtAuthenticationConverter(jwt)
                )
            )

            .build();
    }


    private static void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
