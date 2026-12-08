package com.ssg.telcopulse.controller;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.ssg.telcopulse.dto.AppUserOtpVerificationRequestDto;
import com.ssg.telcopulse.dto.AppUserRequestDto;
import com.ssg.telcopulse.dto.AppUserResponseDto;
import com.ssg.telcopulse.dto.LoginRequestDto;
import com.ssg.telcopulse.dto.LoginResponseDto;
import com.ssg.telcopulse.dto.RefreshTokenRequestDto;
import com.ssg.telcopulse.dto.RefreshTokenResponseDto;
import com.ssg.telcopulse.exception.DuplicateUserException;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.service.AppUserService;
import com.ssg.telcopulse.security.JwtService;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(AppUserController.class)
public class AppUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private AppUserService appUserService;

    // Mocking beans required by JWT filter
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void shouldCreateUser_success() throws Exception {
        Long id = 100L;
        AppUserRequestDto request = new AppUserRequestDto("TestUserA", "Passw0rd@1", "+14045550199");

        AppUserResponseDto response = new AppUserResponseDto(id, "TestUserA", UserRole.USER);

        when(appUserService.createUser(request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("TestUserA")).andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.id").value(100));

        verify(appUserService).createUser(request);

    }

    @Test
    void shouldCreateUser_duplicateUser() throws Exception {
        Long id = 100L;
        AppUserRequestDto request = new AppUserRequestDto("TestUserA", "Passw0rd@123", "+14045550199");

        when(appUserService.createUser(request)).thenThrow(DuplicateUserException.class);

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isConflict());

        verify(appUserService).createUser(request);
    }

    @Test
    void verifyOtp_shouldReturn200_whenOtpVerified() throws Exception {

        AppUserOtpVerificationRequestDto request = new AppUserOtpVerificationRequestDto("+12345678901", "123456");

        when(appUserService.verifyOtp(any(AppUserOtpVerificationRequestDto.class)))
                .thenReturn("Phone number verified successfully");

        mockMvc.perform(post("/api/v1/auth/verify-otp").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(content().string("Phone number verified successfully"));

        verify(appUserService).verifyOtp(any(AppUserOtpVerificationRequestDto.class));
    }

    @Test
    void verifyOtp_shouldReturn400_whenRequestIsInvalid() throws Exception {
        AppUserOtpVerificationRequestDto request = new AppUserOtpVerificationRequestDto("", "");

        mockMvc.perform(post("/api/v1/auth/verify-otp").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isBadRequest());

        verifyNoInteractions(appUserService);
    }

    @Test
    void loginUser_shouldReturn200_whenLoginSuccessful() throws Exception {
        LoginRequestDto request = new LoginRequestDto("testuser", "password");

        LoginResponseDto response = new LoginResponseDto("jwt-token", "refresh-token");

        when(appUserService.loginUser(any(LoginRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").value("jwt-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));

        verify(appUserService).loginUser(any(LoginRequestDto.class));
    }

    @Test
    void loginUser_shouldPropagateException_whenAuthenticationFails() throws Exception {
        LoginRequestDto request = new LoginRequestDto("testuser", "wrongpassword");

        when(appUserService.loginUser(any(LoginRequestDto.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isUnauthorized());
    }

    @Test
    void generateNewToken_shouldReturn200_whenRefreshSuccessful() throws Exception {

        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-token");

        RefreshTokenResponseDto response = new RefreshTokenResponseDto("new-jwt-token");

        when(appUserService.generateNewToken(any(RefreshTokenRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isOk())
                .andExpect(jsonPath("$.jwtToken").value("new-jwt-token"));

        verify(appUserService).generateNewToken(any(RefreshTokenRequestDto.class));
    }

    @Test
    void generateNewToken_shouldReturn400_whenRefreshTokenIsMissing() throws Exception {

        RefreshTokenRequestDto request = new RefreshTokenRequestDto("");

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))).andExpect(status().isBadRequest());

        verifyNoInteractions(appUserService);
    }
}
