package com.ssg.telcopulse.service;

import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.ssg.telcopulse.dto.SubscriberProfileMapper;
import com.ssg.telcopulse.dto.SubscriberProfileRequestDto;
import com.ssg.telcopulse.dto.SubscriberProfileResponseDto;
import com.ssg.telcopulse.exception.SubscriberNotFoundException;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberProfile;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.repository.SubscriberProfileRepository;
import com.ssg.telcopulse.repository.SubscriberRepository;
import com.ssg.telcopulse.security.CustomUserDetails;
import jakarta.transaction.Transactional;

@Service
public class SubscriberProfileService {

    private final SubscriberProfileRepository subscriberProfileRepository;
    private final SubscriberRepository subscriberRepository;
    private static final Logger log = LoggerFactory.getLogger(SubscriberProfileService.class);

    public SubscriberProfileService(SubscriberProfileRepository subscriberProfileRepository,
            SubscriberRepository subscriberRepository) {
        this.subscriberProfileRepository = subscriberProfileRepository;
        this.subscriberRepository = subscriberRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<SubscriberProfileResponseDto> getAllSubscriberProfiles(Pageable pageable) {
        log.info("Getting all Subscriber profile details ");
        return subscriberProfileRepository.findAll(pageable).map(SubscriberProfileMapper::toDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public SubscriberProfileResponseDto getSubscriberProfileById(Long id) {
        SubscriberProfile profile = subscriberProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscriber profile not found with id: " + id));

        //User can access only his bill
         CustomUserDetails userDetails = (CustomUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();     
        // USER can access only their own profile
        if (userDetails.getRole() == UserRole.USER &&
            !Objects.equals(userDetails.getSubscriberId(), profile.getSubscriber().getId())) {
                throw new AccessDeniedException("You cannot access someone else's profile");
        }

        log.info("Subscriber profile for {} is  {}", id, profile);
        return SubscriberProfileMapper.toDto(profile);
    }

    @PreAuthorize("hasRole('USER')")
    public SubscriberProfileResponseDto saveSubscriberProfile(SubscriberProfileRequestDto request, Long subscriberId) {

        Subscriber subscriber = subscriberRepository.findById(subscriberId)
                .orElseThrow(() -> new SubscriberNotFoundException(subscriberId));
         //User can only create his profile
         CustomUserDetails userDetails = (CustomUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();     
        // USER can access only their own subscriber
        if (userDetails.getRole() == UserRole.USER &&
            !Objects.equals(userDetails.getSubscriberId(), subscriberId)) {
                throw new AccessDeniedException("You can only create your profile");
        }

        log.debug("Creating profile for subscriber id {} ", subscriber.getId());
        SubscriberProfile profile = SubscriberProfileMapper.toEntity(request);
        profile.setSubscriber(subscriber);
        return SubscriberProfileMapper.toDto(subscriberProfileRepository.save(profile));
    }

    @Transactional
    public void deleteSubscriberProfile(Long id) {
        log.info("Deleting profile with ID: {}", id);

        SubscriberProfile existingProfile = subscriberProfileRepository.findById(id)
                .orElseThrow(() -> new SubscriberNotFoundException(id));

        Subscriber subscriber = existingProfile.getSubscriber();
        if (subscriber != null) {
            subscriber.setProfile(null);
        }

        // Delete only the profile
        subscriberProfileRepository.delete(existingProfile);
        log.info("Profile deleted successfully.");
    }

}