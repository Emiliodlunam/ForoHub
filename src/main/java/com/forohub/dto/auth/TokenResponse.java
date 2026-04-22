package com.forohub.dto.auth;

public record TokenResponse(String token, String tipo, String email, String perfil) {
    public static TokenResponse of(String token, String email, String perfil) {
        return new TokenResponse(token, "Bearer", email, perfil);
    }
}
