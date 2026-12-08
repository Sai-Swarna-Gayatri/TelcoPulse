package com.ssg.telcopulse.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.mockito.InjectMocks;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.repository.AppUserRepository;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_shouldReturnCustomUserDetails_whenUserExists() {

        // Arrange
        String username = "testuser";

        AppUser appUser = new AppUser();
        appUser.setUserName(username);
        appUser.setPassword("encodedPassword");
        appUser.setRole(UserRole.USER);

        when(appUserRepository.findByUserName(username)).thenReturn(Optional.of(appUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(username);

        // Assert
        assertInstanceOf(CustomUserDetails.class, result);
        assertEquals(username, result.getUsername());
        assertEquals("encodedPassword", result.getPassword());

        verify(appUserRepository).findByUserName(username);
    }

    @Test
    void loadUserByUsername_shouldThrowException_whenUserDoesNotExist() {

        // Arrange
        String username = "unknownuser";

        when(appUserRepository.findByUserName(username)).thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername(username));

        assertEquals("User not found with userName " + username, exception.getMessage());

        verify(appUserRepository).findByUserName(username);
    }

}
