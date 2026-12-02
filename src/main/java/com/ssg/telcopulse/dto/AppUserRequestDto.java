package com.ssg.telcopulse.dto;

import jakarta.validation.constraints.*;

public record AppUserRequestDto(
    @NotBlank(message="User name is mandatory.")
    @Size(max=10,message="User Name can not exceed 10 characters.")
    @Pattern(
    regexp = "^(?=.*[a-zA-Z])[a-zA-Z0-9]+$",
    message = "User name can contain only letters and numbers with atleast one letter")
    String userName,

    @NotBlank(message="Password can not be blank.")
    @Size(max=12)
    @Pattern(
    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$",
    message = """
        Password must be at least 8 characters long and contain:
        - At least one lowercase letter.
        - At least one uppercase letter.
        - At least one digit.
        - At least one special character from @#$%^&+=!
        """)
    String password,   
     
    @NotBlank(message="Subscriber number is mandatory.")
    @Pattern(regexp="^\\+\\d{10,15}$", message="MSISDN must start with '+' and followed by country code and 10 digit number.")
    String msisdn) {

}
