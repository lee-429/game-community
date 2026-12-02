package com.gamecommunity.member.dto;

public record LoginResponse(String token, MemberResponse user) {}
