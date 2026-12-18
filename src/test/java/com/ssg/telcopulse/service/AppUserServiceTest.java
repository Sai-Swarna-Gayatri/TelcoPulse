package com.ssg.telcopulse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.mockito.ArgumentMatchers.argThat;
import java.util.Optional;
import com.ssg.telcopulse.dto.AppUserOtpVerificationRequestDto;
import com.ssg.telcopulse.dto.AppUserRequestDto;
import com.ssg.telcopulse.dto.AppUserResponseDto;
import com.ssg.telcopulse.dto.LoginRequestDto;
import com.ssg.telcopulse.dto.LoginResponseDto;
import com.ssg.telcopulse.dto.RefreshTokenRequestDto;
import com.ssg.telcopulse.dto.RefreshTokenResponseDto;
import com.ssg.telcopulse.exception.DuplicateUserException;
import com.ssg.telcopulse.exception.RefreshTokenException;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.RefreshToken;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.repository.AppUserRepository;
import com.ssg.telcopulse.repository.SubscriberRepository;
import com.ssg.telcopulse.security.CustomUserDetails;
import com.ssg.telcopulse.security.JwtService;
import com.ssg.telcopulse.security.RefreshTokenService;
import com.ssg.telcopulse.integration.twilio.TwilioOtpService;

@ExtendWith(MockitoExtension.class)
public class AppUserServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private SubscriberRepository subscriberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AppUserService appUserService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private TwilioOtpService twilioService;

    @Test
    void shouldCreateUser_success() {
        Long id = 100L;

        Long subscriberId = 1L;

        Subscriber subscriberMock = new Subscriber("Alice Bob", "+14045550199", "Premium", SubscriberStatus.ACTIVE);
        subscriberMock.setId(subscriberId);

        AppUserRequestDto request = new AppUserRequestDto("TestUserA", "testPassw0rd@1", "+14045550199");

        when(subscriberRepository.findByMsisdn(request.msisdn())).thenReturn(Optional.of(subscriberMock));
        when(appUserRepository.existsByUserName(request.userName())).thenReturn(false);
        when(appUserRepository.existsBySubscriber_Id(subscriberId)).thenReturn(false);

        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");

        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser userToCreate = invocation.getArgument(0);
            userToCreate.setId(id);
            return userToCreate;
        });

        when(twilioService.sendOtp(request.msisdn())).thenReturn("approved");

        AppUserResponseDto response = appUserService.createUser(request);
        assertEquals("TestUserA", response.userName());
        assertEquals(id, response.id());
        assertEquals(UserRole.USER, response.role());

        verify(appUserRepository).existsByUserName(request.userName());
        verify(appUserRepository).save(argThat(user -> user.getPassword().equals("encodedPassword")));
        verify(appUserRepository).save(any(AppUser.class));

    }

    @Test
    void shouldCreateUser_duplicateUser() {
        AppUserRequestDto request = new AppUserRequestDto("TestUserA", "testPassw0rd@12", "+14045550199");

        when(appUserRepository.existsByUserName(request.userName())).thenReturn(true);

        DuplicateUserException exception = assertThrows(DuplicateUserException.class,
                () -> appUserService.createUser(request));

        assertEquals("UserName " + request.userName() + " already exists. Please select a different user name.",
                exception.getMessage());

        verify(appUserRepository).existsByUserName(request.userName());
        verify(passwordEncoder, never()).encode(anyString());
        verify(appUserRepository, never()).save(any(AppUser.class));

    }

    @Test
    void shouldReturnNewJwtToken() {

        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-token-123");

        AppUser appUser = new AppUser("AdminUser", "encodedPass");

        when(refreshTokenService.getNewJwtToken("refresh-token-123")).thenReturn(appUser);

        when(jwtService.generateToken(any(CustomUserDetails.class))).thenReturn("new-jwt-token");

        // Act
        RefreshTokenResponseDto response = appUserService.generateNewToken(request);

        // Assert
        assertNotNull(response);
        assertEquals("new-jwt-token", response.jwtToken());

        verify(refreshTokenService).getNewJwtToken("refresh-token-123");
        verify(jwtService).generateToken(any(CustomUserDetails.class));
    }

    @Test
    void generateNewToken_shouldThrowException_whenRefreshTokenInvalid() {

        RefreshTokenRequestDto request = new RefreshTokenRequestDto("expired-token");

        when(refreshTokenService.getNewJwtToken("expired-token"))
                .thenThrow(new RefreshTokenException("Refresh token is expired"));

        assertThrows(RefreshTokenException.class, () -> appUserService.generateNewToken(request));

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void verifyOtp_shouldVerifyPhoneNumber_whenOtpApproved() {
        AppUserOtpVerificationRequestDto request = new AppUserOtpVerificationRequestDto("+1234567890", "123456");

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);

        AppUser user = new AppUser("testuser", "encodedPassword", subscriber);

        when(appUserRepository.findBySubscriber_Msisdn(request.msisdn())).thenReturn(Optional.of(user));

        when(twilioService.verifyOtp(request.msisdn(), request.otp())).thenReturn("approved");

        String response = appUserService.verifyOtp(request);

        assertEquals("Phone number verified successfully", response);
        assertTrue(user.isPhoneVerified());

        verify(twilioService).verifyOtp(request.msisdn(), request.otp());
    }

    @Test
    void verifyOtp_shouldThrowException_whenUserNotFound() {

        AppUserOtpVerificationRequestDto request = new AppUserOtpVerificationRequestDto("+12345678901", "123456");

        when(appUserRepository.findBySubscriber_Msisdn(request.msisdn())).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> appUserService.verifyOtp(request));

        verify(twilioService, never()).verifyOtp(anyString(), anyString());
    }

    @Test
    void verifyOtp_shouldThrowException_whenPhoneAlreadyVerified() {

        AppUserOtpVerificationRequestDto request = new AppUserOtpVerificationRequestDto("+1234567890", "123456");

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);

        AppUser user = new AppUser("testuser", "encodedPassword", subscriber);

        user.setPhoneVerified(true);

        when(appUserRepository.findBySubscriber_Msisdn(request.msisdn())).thenReturn(Optional.of(user));

        assertThrows(IllegalStateException.class, () -> appUserService.verifyOtp(request));

        verify(twilioService, never()).verifyOtp(anyString(), anyString());
    }

    @Test
    void verifyOtp_shouldThrowException_whenOtpNotApproved() {

        AppUserOtpVerificationRequestDto request = new AppUserOtpVerificationRequestDto("+1234567890", "123456");

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);

        AppUser user = new AppUser("testuser", "encodedPassword", subscriber);

        when(appUserRepository.findBySubscriber_Msisdn(request.msisdn())).thenReturn(Optional.of(user));

        when(twilioService.verifyOtp(request.msisdn(), request.otp())).thenReturn("pending");

        assertThrows(BadCredentialsException.class, () -> appUserService.verifyOtp(request));

        assertFalse(user.isPhoneVerified());
    }

    @Test
    void loginUser_shouldReturnTokens_whenUserIsVerified() {

        LoginRequestDto request = new LoginRequestDto("testuser", "password");

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);
        appUser.setPhoneVerified(true);

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");

        RefreshToken refreshToken = mock(RefreshToken.class);

        when(refreshTokenService.createRefreshToken(appUser)).thenReturn(refreshToken);

        when(refreshToken.getRawToken()).thenReturn("refresh-token");

        LoginResponseDto response = appUserService.loginUser(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.jwtToken());
        assertEquals("refresh-token", response.refreshToken());

        verify(jwtService).generateToken(userDetails);
        verify(refreshTokenService).createRefreshToken(appUser);
    }

    @Test
    void loginUser_shouldThrowDisabledException_whenPhoneNotVerified() {

        LoginRequestDto request = new LoginRequestDto("testuser", "password");

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        assertThrows(DisabledException.class, () -> appUserService.loginUser(request));

        verify(jwtService, never()).generateToken(any());
        verify(refreshTokenService, never()).createRefreshToken(any());
    }

    @Test
    void loginUser_shouldAllowAdminLogin_withoutPhoneVerification() {

        LoginRequestDto request = new LoginRequestDto("admin", "password");

        AppUser appUser = new AppUser("admin", "encodedPassword");

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.generateToken(userDetails)).thenReturn("admin-jwt");

        RefreshToken refreshToken = mock(RefreshToken.class);

        when(refreshTokenService.createRefreshToken(appUser)).thenReturn(refreshToken);

        when(refreshToken.getRawToken()).thenReturn("admin-refresh");

        LoginResponseDto response = appUserService.loginUser(request);

        assertNotNull(response);
        assertEquals("admin-jwt", response.jwtToken());
        assertEquals("admin-refresh", response.refreshToken());
    }

    @Test
    void loginUser_shouldThrowException_whenAuthenticationFails() {

        LoginRequestDto request = new LoginRequestDto("testuser", "wrongpassword");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> appUserService.loginUser(request));

        verify(jwtService, never()).generateToken(any());
        verify(refreshTokenService, never()).createRefreshToken(any());
    }

    @Test
    void createUser_shouldThrowDuplicateUserException_whenSubscriberAlreadyRegistered() {

        // Arrange
        String username = "testuser";
        String msisdn = "+12345678901";

        AppUserRequestDto request = new AppUserRequestDto(username, "password123", msisdn);

        Subscriber subscriber = new Subscriber("Test Subscriber", msisdn, "Premium", SubscriberStatus.PENDING);
        subscriber.setId(1L);

        when(appUserRepository.existsByUserName(username)).thenReturn(false);

        when(subscriberRepository.findByMsisdn(msisdn)).thenReturn(Optional.of(subscriber));

        when(appUserRepository.existsBySubscriber_Id(1L)).thenReturn(true);

        // Act & Assert
        DuplicateUserException exception = assertThrows(DuplicateUserException.class,
                () -> appUserService.createUser(request));

        assertEquals("An account is already registered with MSISDN " + msisdn, exception.getMessage());

        verify(appUserRepository, never()).save(any(AppUser.class));
        verify(twilioService, never()).sendOtp(anyString());
    }

    @Test
    void createUser_WhenSubscriberIsInactive_ShouldThrowException() {

         String msisdn = "+12345678901";
         String username = "testuser";

        AppUserRequestDto request = new AppUserRequestDto(username, "password123", msisdn);

        Subscriber subscriber = new Subscriber("Test Subscriber", msisdn, "Premium", SubscriberStatus.INACTIVE);
        subscriber.setId(1L);

        when(subscriberRepository.findByMsisdn(anyString()))
                .thenReturn(Optional.of(subscriber));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> appUserService.createUser(request));

        assertEquals(
                "Inactive subscribers cannot register for an account.",
                exception.getMessage());

        verify(appUserRepository, never()).save(any(AppUser.class));
    }

}
