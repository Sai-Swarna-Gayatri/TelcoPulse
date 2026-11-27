package com.ssg.telcopulse.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.ssg.telcopulse.dto.AppUserMapper;
import com.ssg.telcopulse.dto.AppUserRequestDto;
import com.ssg.telcopulse.dto.AppUserResponseDto;
import com.ssg.telcopulse.dto.LoginRequestDto;
import com.ssg.telcopulse.dto.LoginResponseDto;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.RefreshToken;
import com.ssg.telcopulse.repository.AppUserRepository;
import com.ssg.telcopulse.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.ssg.telcopulse.exception.DuplicateUserException;
import com.ssg.telcopulse.security.RefreshTokenService;
import com.ssg.telcopulse.dto.RefreshTokenRequestDto;
import com.ssg.telcopulse.dto.RefreshTokenResponseDto;


@Service
public class AppUserService {

    private final AppUserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private static final Logger log = LoggerFactory.getLogger(AppUserService.class);

    public AppUserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService =  jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public AppUserResponseDto createUser(AppUserRequestDto request) {
        log.info("Creating a {} user", request.role());
        if (checkExistingUserName(request.userName())) {
            throw new DuplicateUserException(request.userName());
        }
        AppUser userToCreate = AppUserMapper.toEntity(request);
        userToCreate.setPassword(passwordEncoder.encode(userToCreate.getPassword()));

        AppUser createdUser = userRepository.save(userToCreate);
        log.debug("User created with id {} and role {}", createdUser.getId(), createdUser.getRole());
        return AppUserMapper.toDto(createdUser);
    }

    private boolean checkExistingUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }

    public LoginResponseDto loginUser(LoginRequestDto request) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.userName(), request.password()));
        log.info("Authentication successful");
                
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken =  jwtService.generateToken(userDetails);  
        
        AppUser appUser = userRepository.findByUserName(userDetails.getUsername())
       .orElseThrow(()->new UsernameNotFoundException("User not found with userName "+ userDetails.getUsername()));

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(appUser);

        LoginResponseDto response = new LoginResponseDto(jwtToken,refreshToken.getRawToken());
        return response;              
    }

    public RefreshTokenResponseDto generateNewToken(RefreshTokenRequestDto request)
    {
        AppUser appUser = refreshTokenService.getNewJwtToken(request.refreshToken());

        UserDetails user = User.withUsername(appUser.getUserName())
                .password(appUser.getPassword())
                .roles(appUser.getRole().toString())
                .build();

        String newToken = jwtService.generateToken(user);

        return new RefreshTokenResponseDto(newToken);
    }
}
