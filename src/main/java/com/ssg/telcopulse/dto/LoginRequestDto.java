package com.ssg.telcopulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(
    @NotBlank(message = "Username is mandatory.")
    @Size(max = 10, message = "Username cannot exceed 10 characters.")
    String userName,
    
    @NotBlank(message = "Password is mandatory.")
    @Size(max = 12, message = "Password cannot exceed 72 characters.")
    String password) {

}
