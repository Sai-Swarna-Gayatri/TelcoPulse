package com.ssg.telcopulse.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDto(
     @NotBlank(message="Refresh token can not be blank")
    String refreshToken) {

}
