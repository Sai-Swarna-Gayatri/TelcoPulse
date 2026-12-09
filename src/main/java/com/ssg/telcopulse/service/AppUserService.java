package com.ssg.telcopulse.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.ssg.telcopulse.dto.AppUserRequestDto;
import com.ssg.telcopulse.dto.AppUserResponseDto;
import com.ssg.telcopulse.dto.LoginRequestDto;
import com.ssg.telcopulse.dto.LoginResponseDto;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.model.RefreshToken;
import com.ssg.telcopulse.repository.AppUserRepository;
import com.ssg.telcopulse.repository.SubscriberRepository;
import com.ssg.telcopulse.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.ssg.telcopulse.exception.DuplicateUserException;
import com.ssg.telcopulse.exception.SubscriberNotFoundException;
import com.ssg.telcopulse.security.RefreshTokenService;
import com.ssg.telcopulse.dto.RefreshTokenRequestDto;
import com.ssg.telcopulse.dto.RefreshTokenResponseDto;
import com.ssg.telcopulse.security.CustomUserDetails;
import jakarta.transaction.Transactional;
import com.ssg.telcopulse.integration.twilio.TwilioOtpService;
import com.ssg.telcopulse.dto.AppUserOtpVerificationRequestDto;

@Service
public class AppUserService {

    private final AppUserRepository userRepository;

    private final SubscriberRepository subscriberRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private final TwilioOtpService twilioOtpService;

    private static final Logger log = LoggerFactory.getLogger(AppUserService.class);

    public AppUserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService
        ,SubscriberRepository subscriberRepository, TwilioOtpService twilioOtpService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService =  jwtService;
        this.refreshTokenService = refreshTokenService;
        this.subscriberRepository = subscriberRepository;
        this.twilioOtpService = twilioOtpService;
    
    }

    @Transactional
    public AppUserResponseDto createUser(AppUserRequestDto request) {
        log.info("Creating a new user");

        if (checkExistingUserName(request.userName())) {
            throw new DuplicateUserException("UserName "+ request.userName() +" already exists. Please select a different user name.");
        }

        Subscriber subscriber = subscriberRepository.findByMsisdn(request.msisdn())
        .orElseThrow(() -> new SubscriberNotFoundException(request.msisdn()));

        log.debug("Msisdn belongs to subscriber with id {} ",subscriber.getId());

        if (subscriber.getStatus() == SubscriberStatus.INACTIVE) {
            throw new IllegalStateException("Inactive subscribers cannot register for an account.");
        }
        
        if(checkExistingSubscriber(subscriber.getId()))
        {
            throw new DuplicateUserException("An account is already registered with MSISDN " + request.msisdn());
        }

        AppUser userToCreate = new AppUser(request.userName(),passwordEncoder.encode(request.password()),subscriber);

        AppUser createdUser = userRepository.save(userToCreate);
        //Call twilio and sent OTP to user
        String otpStatus = twilioOtpService.sendOtp(subscriber.getMsisdn());

        log.debug("User created with id {} and role {}", createdUser.getId(), createdUser.getRole());

        return new AppUserResponseDto(createdUser.getId(),createdUser.getUserName(),createdUser.getRole());

    }

    private boolean checkExistingUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }

    private boolean checkExistingSubscriber(Long subscriberId)
    {
        return userRepository.existsBySubscriber_Id(subscriberId);
    }

    @Transactional
    public String verifyOtp(AppUserOtpVerificationRequestDto request)
    {
        AppUser user = userRepository.findBySubscriber_Msisdn(request.msisdn())
                                        .orElseThrow(() ->  new UsernameNotFoundException("User not found"));

        if (user.isPhoneVerified()) {
            throw new IllegalStateException("Phone number is already verified");
        }

        String response = twilioOtpService.verifyOtp(request.msisdn(),request.otp());
        
        if(!"approved".equals(response))
        {
           throw new BadCredentialsException("Invalid or expired OTP");
        }
        user.setPhoneVerified(true);

        return "Phone number verified successfully";
    }


    public LoginResponseDto loginUser(LoginRequestDto request) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.userName(), request.password()));
        log.info("Authentication successful");
                
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        
        //Verifying is user is already verified his msisdn with OTP
        if(userDetails.getRole()==UserRole.USER && !userDetails.getAppUser().isPhoneVerified())
        {
            throw new DisabledException("Please verify your phone number before logging in");
        }

        String jwtToken =  jwtService.generateToken(userDetails);  
        
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getAppUser());  

        LoginResponseDto response = new LoginResponseDto(jwtToken,refreshToken.getRawToken());
        return response;              
    }

    public RefreshTokenResponseDto generateNewToken(RefreshTokenRequestDto request)
    {
        AppUser appUser = refreshTokenService.getNewJwtToken(request.refreshToken());

       /* UserDetails user = User.withUsername(appUser.getUserName())
                .password(appUser.getPassword())
                .roles(appUser.getRole().toString())
                .build(); */ 

        CustomUserDetails user = new CustomUserDetails(appUser);
        String newToken = jwtService.generateToken(user);

        return new RefreshTokenResponseDto(newToken);
    }
}
