package com.ssg.telcopulse.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.ssg.telcopulse.config.JpaAuditingConfig;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;

@DataJpaTest
@Import(JpaAuditingConfig.class)
public class AppUserRepositoryTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private TestEntityManager entityManager;

    // public boolean existsByUserName(String userName);
    @Test
    void shouldReturnTrue_whenUsernameExists() {
        AppUser user = new AppUser("AdminUSerA", "testPassw0rd");
        appUserRepository.save(user);

        assertTrue(appUserRepository.existsByUserName(user.getUserName()));
    }

    @Test
    void shouldReturnFalse_whenUsernameDoesNotExist() {
        String userName = "Test UserB";

        assertFalse(appUserRepository.existsByUserName(userName));
    }

    @Test
    void findByUserName_shouldReturnUser() {

        Subscriber subscriber = new Subscriber("testSubscriber", "+1234567890", "testPlan", SubscriberStatus.PENDING);
        entityManager.persist(subscriber);

        AppUser user = new AppUser("testuser", "encodedPassword", subscriber);

        entityManager.persist(user);
        entityManager.flush();
        entityManager.clear();

        Optional<AppUser> result = appUserRepository.findByUserName("testuser");

        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUserName());
    }

    @Test
    void shouldReturnNull_findByUserName_noUser() {

        Optional<AppUser> result = appUserRepository.findByUserName("unknown");
        assertTrue(result.isEmpty());
    }

    @Test
    void existsBySubscriberId_shouldReturnTrue_whenSubscriberExists() {

        Subscriber subscriber = new Subscriber("testSubscriber", "+1234567890", "testPlan", SubscriberStatus.PENDING);

        entityManager.persist(subscriber);

        AppUser user = new AppUser("testuser", "encodedPassword", subscriber);

        entityManager.persist(user);
        entityManager.flush();

        boolean result = appUserRepository.existsBySubscriber_Id(subscriber.getId());

        assertTrue(result);
    }

    @Test
    void existsBySubscriberId_shouldReturnFalse_whenSubscriberDoesNotExist() {

        boolean result = appUserRepository.existsBySubscriber_Id(99999L);

        assertFalse(result);
    }

    @Test
    void findBySubscriberMsisdn_shouldReturnUser_whenMsisdnExists() {

        Subscriber subscriber = new Subscriber("testSubscriber", "+1234567890", "testPlan", SubscriberStatus.PENDING);

        subscriber.setMsisdn("+12345678901");

        entityManager.persist(subscriber);

        AppUser user = new AppUser("testuser", "encodedPassword", subscriber);

        entityManager.persist(user);
        entityManager.flush();
        entityManager.clear();

        Optional<AppUser> result = appUserRepository.findBySubscriber_Msisdn("+12345678901");

        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUserName());
    }

    @Test
    void findBySubscriberMsisdn_shouldReturnEmpty_whenMsisdnDoesNotExist() {

        Optional<AppUser> result = appUserRepository.findBySubscriber_Msisdn("+19999999999");

        assertTrue(result.isEmpty());
    }
}
