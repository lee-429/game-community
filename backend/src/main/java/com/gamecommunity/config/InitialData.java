package com.gamecommunity.config;

import com.gamecommunity.common.util.EmailAddress;
import com.gamecommunity.game.entity.Game;
import com.gamecommunity.game.repository.GameRepository;
import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.member.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class InitialData implements ApplicationRunner {
    private final GameRepository games;
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final String adminEmail;
    private final String adminPassword;

    InitialData(GameRepository games, UserRepository users, PasswordEncoder passwords,
                @Value("${app.admin-email}") String adminEmail,
                @Value("${app.admin-password}") String adminPassword) {
        this.games = games;
        this.users = users;
        this.passwords = passwords;
        this.adminEmail = EmailAddress.normalize(adminEmail);
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedGame("리그 오브 레전드", "league-of-legends");
        seedGame("메이플스토리", "maplestory");
        seedGame("발로란트", "valorant");
        if (adminEmail.isBlank() && adminPassword.isBlank()) return;
        if (!adminEmail.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+") || adminEmail.length() > 254
                || adminPassword.isBlank() || adminPassword.length() < 8
                || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("관리자 이메일과 비밀번호(8자 이상, 72바이트 이하)를 함께 지정해 주세요.");
        }
        if (hasAdmin()) return;
        try {
            users.saveAndFlush(new AppUser(adminEmail, "운영자", passwords.encode(adminPassword), "ADMIN"));
        } catch (DataIntegrityViolationException error) {
            if (!hasAdmin()) {
                throw new IllegalStateException("관리자 이메일 또는 '운영자' 닉네임이 이미 사용 중입니다.", error);
            }
        }
    }

    private boolean hasAdmin() {
        return users.findByEmail(adminEmail).map(user -> {
            if (!"ADMIN".equals(user.getRole())) {
                throw new IllegalStateException("관리자 이메일에 기존 일반 계정이 연결되어 있습니다.");
            }
            return true;
        }).orElse(false);
    }

    private void seedGame(String name, String slug) {
        if (games.existsBySlug(slug)) return;
        try {
            games.saveAndFlush(new Game(name, slug));
        } catch (DataIntegrityViolationException error) {
            if (!games.existsBySlug(slug)) throw error;
        }
    }
}
