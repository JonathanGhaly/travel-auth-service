package com.JonathanGhaly.travel.auth.service.Impl;

import com.JonathanGhaly.travel.auth.dto.TokenResponseDto;
import com.JonathanGhaly.travel.auth.config.KeycloakProperties;
import com.JonathanGhaly.travel.auth.dto.*;
import com.JonathanGhaly.travel.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final KeycloakProperties properties;
    private final JwtDecoder jwtDecoder;
    private final RestClient keycloakRestClient; // Injected Bean

    private String tokenUri() {
        return "/realms/" + properties.realm() + "/protocol/openid-connect/token";
    }

    private String logoutUri() {
        return "/realms/" + properties.realm() + "/protocol/openid-connect/logout";
    }

    @Override
    public TokenResponseDto login(LoginRequestDto request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("username", request.username());
        form.add("password", request.password());

        Map<String,Object> response = keycloakRestClient
                .post()
                .uri(tokenUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        return buildTokenResponse(response);
    }

    @Override
    public TokenResponseDto refresh(RefreshTokenRequestDto request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("refresh_token", request.refreshToken());

        Map<String,Object> response = keycloakRestClient
                .post()
                .uri(tokenUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        return buildTokenResponse(response);
    }

    @Override
    public void logout(LogoutRequestDto request) {
        keycloakRestClient
                .post()
                .uri(logoutUri())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(
                        "client_id=" + properties.clientId() +
                                "&client_secret=" + properties.clientSecret() +
                                "&refresh_token=" + request.refreshToken()
                )
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public boolean validate(String token) {
        try {
            jwtDecoder.decode(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Map<String, Object> extractUser(String token) {
        Jwt jwt = jwtDecoder.decode(token);
        return jwt.getClaims();
    }

    private TokenResponseDto buildTokenResponse(Map<String, Object> body) {
        if (body == null) throw new IllegalStateException("Empty response from Keycloak");
        return new TokenResponseDto(
                (String) body.get("access_token"),
                (String) body.get("refresh_token"),
                ((Number) body.get("expires_in")).longValue()
        );
    }
}