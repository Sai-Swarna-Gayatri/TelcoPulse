package com.ssg.telcopulse.dto;

import jakarta.validation.constraints.*;

public record AppUserOtpVerificationRequestDto(
    @NotBlank(message = "MSISDN is mandatory.")
    @Pattern(
        regexp = "^\\+\\d{10,15}$",
        message = "Enter a valid MSISDN."
    )
    String msisdn,

    @NotBlank(message = "OTP is mandatory.")
    @Pattern(
        regexp = "^\\d{6}$",
        message = "OTP must contain exactly 6 digits."
    )
    String otp) {

}
