package com.ssg.telcopulse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Collections;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.ssg.telcopulse.dto.BillRequestDto;
import com.ssg.telcopulse.dto.BillResponseDto;
import com.ssg.telcopulse.dto.BillSummaryDto;
import com.ssg.telcopulse.exception.SubscriberNotFoundException;
import com.ssg.telcopulse.model.AppUser;
import com.ssg.telcopulse.model.Bill;
import com.ssg.telcopulse.model.BillStatus;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.repository.BillRepository;
import com.ssg.telcopulse.repository.SubscriberRepository;
import com.ssg.telcopulse.security.CustomUserDetails;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private SubscriberRepository subscriberRepository;

    @InjectMocks
    private BillService billService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void setAuthentication(AppUser appUser) {
        CustomUserDetails userDetails = new CustomUserDetails(appUser);

        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void createBill_WhenSubscriberExists_ShouldCreateBill() {

        Long subscriberId = 1L;

        Subscriber subscriber = new Subscriber("New Subscriber", "+1234567890", "Premium", SubscriberStatus.PENDING);
        subscriber.setId(subscriberId);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);

        setAuthentication(appUser);

        BillRequestDto request = new BillRequestDto("B1101", new BigDecimal("100.00"), LocalDate.now(),
                BillStatus.GENERATED);

        when(subscriberRepository.findById(subscriberId)).thenReturn(Optional.of(subscriber));

        when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BillResponseDto result = billService.createBill(subscriberId, request);

        assertNotNull(result);

        ArgumentCaptor<Bill> captor = ArgumentCaptor.forClass(Bill.class);

        verify(billRepository).save(captor.capture());

        assertEquals(subscriber, captor.getValue().getSubscriber());

        verify(subscriberRepository).findById(subscriberId);
    }

    @Test
    void createBill_WhenSubscriberDoesNotExist_ShouldThrowException() {

        Long subscriberId = 100L;

        BillRequestDto request = mock(BillRequestDto.class);

        when(subscriberRepository.findById(subscriberId)).thenReturn(Optional.empty());

        assertThrows(SubscriberNotFoundException.class, () -> billService.createBill(subscriberId, request));

        verify(subscriberRepository).findById(subscriberId);

        verify(billRepository, never()).save(any(Bill.class));
    }

    @Test
    void getBillsForASubscriber_ShouldReturnBills() {

        Long subscriberId = 1L;
        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);
        subscriber.setId(subscriberId);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);

        setAuthentication(appUser);

        BillSummaryDto bill1 = mock(BillSummaryDto.class);
        BillSummaryDto bill2 = mock(BillSummaryDto.class);

        List<BillSummaryDto> bills = List.of(bill1, bill2);

        when(billRepository.findBySubscriberId(subscriberId)).thenReturn(bills);

        List<BillSummaryDto> result = billService.getBillsForASubscriber(subscriberId);

        assertEquals(2, result.size());

        verify(billRepository).findBySubscriberId(subscriberId);
    }

    @Test
    void getBillsForASubscriber_WhenNoBillsExist_ShouldReturnEmptyList() {

        Long subscriberId = 1L;

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);
        subscriber.setId(subscriberId);

        AppUser appUser = new AppUser("testuser", "encodedPassword", subscriber);

        setAuthentication(appUser);

        when(billRepository.findBySubscriberId(subscriberId)).thenReturn(Collections.emptyList());

        List<BillSummaryDto> result = billService.getBillsForASubscriber(subscriberId);

        assertTrue(result.isEmpty());

        verify(billRepository).findBySubscriberId(subscriberId);
    }

    @Test
    void getBillsForASubscriber_WhenUserAccessesOwnBills_ShouldReturnBills() {

        Long subscriberId = 1L;

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);
        subscriber.setId(subscriberId);

        BillSummaryDto bill1 = mock(BillSummaryDto.class);
        BillSummaryDto bill2 = mock(BillSummaryDto.class);
        List<BillSummaryDto> bills = List.of(bill1, bill2);

        AppUser user = new AppUser();
        user.setRole(UserRole.USER);
        user.setSubscriber(subscriber);

        setAuthentication(user);

        when(billRepository.findBySubscriberId(subscriberId))
                .thenReturn(bills);

        List<BillSummaryDto> result = billService.getBillsForASubscriber(subscriberId);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getBillsForASubscriber_WhenUserAccessesOtherSubscriberBills_ShouldThrowException() {

        Long loggedInSubscriberId = 1L;
        Long requestedSubscriberId = 2L;

        Subscriber subscriber = new Subscriber("New Sub", "+1234567890", "NewPlan", SubscriberStatus.PENDING);
        subscriber.setId(loggedInSubscriberId);

        AppUser user = new AppUser();
        user.setRole(UserRole.USER);
        user.setSubscriber(subscriber);

        setAuthentication(user);

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> billService.getBillsForASubscriber(requestedSubscriberId));

        assertEquals(
                "You cannot access someone else's bill",
                exception.getMessage());

        verify(billRepository, never())
                .findBySubscriberId(anyLong());
    }

    @Test
    void getBillsForASubscriber_WhenAdminAccessesOtherSubscriberBills_ShouldReturnBills() {

        Long requestedSubscriberId = 2L;
        BillSummaryDto bill1 = mock(BillSummaryDto.class);
        BillSummaryDto bill2 = mock(BillSummaryDto.class);

        List<BillSummaryDto> bills = List.of(bill1, bill2);

        AppUser admin = new AppUser();
        admin.setRole(UserRole.ADMIN);

        setAuthentication(admin);

        when(billRepository.findBySubscriberId(requestedSubscriberId))
                .thenReturn(bills);

        List<BillSummaryDto> result = billService.getBillsForASubscriber(requestedSubscriberId);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

}
