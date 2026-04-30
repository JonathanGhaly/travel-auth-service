package com.JonathanGhaly.travel.auth.dto;

public record TokenResponseDto(
        String accessToken,
        String refreshToken,
        Long expiresIn
) {}