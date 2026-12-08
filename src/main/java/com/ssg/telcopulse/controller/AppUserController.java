package com.ssg.telcopulse.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ssg.telcopulse.dto.AppUserRequestDto;
import com.ssg.telcopulse.dto.AppUserResponseDto;
import com.ssg.telcopulse.dto.LoginRequestDto;
import com.ssg.telcopulse.dto.LoginResponseDto;
import com.ssg.telcopulse.dto.RefreshTokenRequestDto;
import com.ssg.telcopulse.dto.RefreshTokenResponseDto;
import com.ssg.telcopulse.dto.AppUserOtpVerificationRequestDto;
import com.ssg.telcopulse.service.AppUserService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AppUserController {

    AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<AppUserResponseDto> createUser(@RequestBody @Valid AppUserRequestDto userDto)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(appUserService.createUser(userDto));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody @Valid AppUserOtpVerificationRequestDto request)
    {
        return ResponseEntity.ok(appUserService.verifyOtp(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody LoginRequestDto request)
    {
        LoginResponseDto response=appUserService.loginUser(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponseDto> generateNewToken(@RequestBody @Valid RefreshTokenRequestDto request) 
    {
        RefreshTokenResponseDto response = appUserService.generateNewToken(request);
        
        return ResponseEntity.ok(response);
    }
    

}
