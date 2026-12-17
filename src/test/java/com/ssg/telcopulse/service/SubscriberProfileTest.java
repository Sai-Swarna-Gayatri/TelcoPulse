package com.ssg.telcopulse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import com.ssg.telcopulse.dto.SubscriberProfileRequestDto;
import com.ssg.telcopulse.dto.SubscriberProfileResponseDto;
import com.ssg.telcopulse.exception.SubscriberNotFoundException;
import com.ssg.telcopulse.model.SubscriberProfile;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;
import com.ssg.telcopulse.repository.SubscriberProfileRepository;
import com.ssg.telcopulse.repository.SubscriberRepository;
import com.ssg.telcopulse.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
public class SubscriberProfileTest {

    @Mock
    private SubscriberProfileRepository subscriberProfileRepository;

    @Mock
    private SubscriberRepository subscriberRepository;

    @InjectMocks
    private SubscriberProfileService subscriberProfileService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAllSubscriberProfiles_ShouldReturnProfiles() {

        Pageable pageable = PageRequest.of(0, 10);

        SubscriberProfile profile = new SubscriberProfile("email", "kycId", "test address");
        profile.setId(1L);

        Page<SubscriberProfile> profilePage = new PageImpl<>(List.of(profile), pageable, 1);

        when(subscriberProfileRepository.findAll(pageable)).thenReturn(profilePage);

        Page<SubscriberProfileResponseDto> result = subscriberProfileService.getAllSubscriberProfiles(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).id());

        verify(subscriberProfileRepository).findAll(pageable);
    }

    @Test
    void getAllSubscriberProfiles_WhenNoProfilesExist_ShouldReturnEmptyPage() {

        Pageable pageable = PageRequest.of(0, 10);

        when(subscriberProfileRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        Page<SubscriberProfileResponseDto> result = subscriberProfileService.getAllSubscriberProfiles(pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(subscriberProfileRepository).findAll(pageable);
    }

    @Test
    void getSubscriberProfileById_WhenProfileExists_ShouldReturnProfile() {

        SubscriberProfile profile = new SubscriberProfile("subsemail", "kycId", "test address");
        profile.setId(1L);

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.ACTIVE);
        subscriber.setId(101L);
        
        profile.setSubscriber(subscriber);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(subscriberProfileRepository.findById(1L)).thenReturn(Optional.of(profile));

        SubscriberProfileResponseDto result = subscriberProfileService.getSubscriberProfileById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());

        verify(subscriberProfileRepository).findById(1L);
    }

    @Test
    void getSubscriberProfileById_WhenProfileDoesNotExist_ShouldThrowException() {

        Long profileId = 100L;

        when(subscriberProfileRepository.findById(profileId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> subscriberProfileService.getSubscriberProfileById(profileId));

        assertEquals("Subscriber profile not found with id: 100", exception.getMessage());

        verify(subscriberProfileRepository).findById(profileId);
    }

    @Test
    void saveSubscriberProfile_WhenSubscriberExists_ShouldSaveProfile() {

        Long subscriberId = 1L;

        Subscriber subscriber = new Subscriber("Test Subscriber", "+12345678", "test Plan", SubscriberStatus.ACTIVE);
        subscriber.setId(subscriberId);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        SubscriberProfileRequestDto request = new SubscriberProfileRequestDto("john@gmail.com", "KYC123",
                "Atlanta, GA");

        when(subscriberRepository.findById(subscriberId)).thenReturn(Optional.of(subscriber));

        when(subscriberProfileRepository.save(any(SubscriberProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SubscriberProfileResponseDto result = subscriberProfileService.saveSubscriberProfile(request, subscriberId);

        assertNotNull(result);

        ArgumentCaptor<SubscriberProfile> captor = ArgumentCaptor.forClass(SubscriberProfile.class);

        verify(subscriberProfileRepository).save(captor.capture());

        assertEquals(subscriber, captor.getValue().getSubscriber());

        verify(subscriberRepository).findById(subscriberId);
    }

    @Test
    void saveSubscriberProfile_WhenSubscriberDoesNotExist_ShouldThrowException() {

        Long subscriberId = 100L;

        SubscriberProfileRequestDto request = new SubscriberProfileRequestDto("john@gmail.com", "KYC123",
                "Atlanta, GA");

        when(subscriberRepository.findById(subscriberId)).thenReturn(Optional.empty());

        assertThrows(SubscriberNotFoundException.class,
                () -> subscriberProfileService.saveSubscriberProfile(request, subscriberId));

        verify(subscriberRepository).findById(subscriberId);

        verify(subscriberProfileRepository, never()).save(any());
    }

    @Test
    void deleteSubscriberProfile_WhenProfileExists_ShouldDeleteProfile() {

        Long profileId = 1L;

        Subscriber subscriber = new Subscriber("New Subscriber", "+1122334455", "Premium", SubscriberStatus.PENDING);
        subscriber.setId(10L);

        SubscriberProfile profile = new SubscriberProfile("email", "kycId", "test address");

        profile.setId(profileId);
        profile.setSubscriber(subscriber);

        subscriber.setProfile(profile);

        when(subscriberProfileRepository.findById(profileId)).thenReturn(Optional.of(profile));

        subscriberProfileService.deleteSubscriberProfile(profileId);

        assertNull(subscriber.getProfile());

        verify(subscriberProfileRepository).findById(profileId);
        verify(subscriberProfileRepository).delete(profile);
    }

    @Test
    void deleteSubscriberProfile_WhenSubscriberIsNull_ShouldDeleteProfile() {

        Long profileId = 1L;

        SubscriberProfile profile = new SubscriberProfile("email", "kycId", "test address");

        profile.setId(profileId);
        profile.setSubscriber(null);

        when(subscriberProfileRepository.findById(profileId)).thenReturn(Optional.of(profile));

        subscriberProfileService.deleteSubscriberProfile(profileId);

        verify(subscriberProfileRepository).delete(profile);
    }

    @Test
    void deleteSubscriberProfile_WhenProfileDoesNotExist_ShouldThrowException() {

        Long profileId = 100L;

        when(subscriberProfileRepository.findById(profileId)).thenReturn(Optional.empty());

        assertThrows(SubscriberNotFoundException.class,
                () -> subscriberProfileService.deleteSubscriberProfile(profileId));

        verify(subscriberProfileRepository).findById(profileId);

        verify(subscriberProfileRepository, never()).delete(any());
    }

}
