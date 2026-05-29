package org.example.controller.dto;

public record TokenResponse(
        String accessToken, String refreshToken
) {

}
