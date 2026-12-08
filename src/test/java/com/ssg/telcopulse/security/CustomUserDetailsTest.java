package com.ssg.telcopulse.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsTest {

    @Test
    void getSubscriberId_shouldReturnSubscriberId_whenSubscriberExists() {

        Subscriber subscriber = new Subscriber("Test Subscriber","+1234567890","Test Plan",SubscriberStatus.PENDING);
        subscriber.setId(1L);

        AppUser appUser = new AppUser();
        appUser.setSubscriber(subscriber);

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        assertEquals(1L, userDetails.getSubscriberId());
    }

    @Test
    void getSubscriberId_shouldReturnNull_whenSubscriberDoesNotExist() {

        AppUser appUser = new AppUser();
        appUser.setSubscriber(null);

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        assertNull(userDetails.getSubscriberId());
    }

    @Test
    void getPassword_shouldReturnAppUserPassword() {

        AppUser appUser = new AppUser();
        appUser.setPassword("encodedPassword123");

        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        assertEquals("encodedPassword123", userDetails.getPassword());
    }

}
