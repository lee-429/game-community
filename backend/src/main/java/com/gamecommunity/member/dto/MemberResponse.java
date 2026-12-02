package com.gamecommunity.member.dto;

import com.gamecommunity.member.entity.AppUser;

public record MemberResponse(Long id, String nickname, String role) {
    public static MemberResponse from(AppUser user) {
        return new MemberResponse(user.getId(), user.getNickname(), user.getRole());
    }
}
