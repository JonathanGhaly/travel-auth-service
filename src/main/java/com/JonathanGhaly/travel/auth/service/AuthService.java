package com.JonathanGhaly.travel.auth.service;

import com.JonathanGhaly.travel.auth.dto.LoginRequestDto;
import com.JonathanGhaly.travel.auth.dto.LogoutRequestDto;
import com.JonathanGhaly.travel.auth.dto.RefreshTokenRequestDto;
import com.JonathanGhaly.travel.auth.dto.TokenResponseDto;

import java.util.Map;

public interface AuthService {

    TokenResponseDto login(LoginRequestDto request);

    TokenResponseDto refresh(RefreshTokenRequestDto request);

    void logout(LogoutRequestDto request);

    boolean validate(String token);

    Map<String, Object> extractUser(String token);
}