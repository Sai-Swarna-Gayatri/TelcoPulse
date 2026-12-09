package com.ssg.telcopulse.service;

import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.ssg.telcopulse.dto.BillMapper;
import com.ssg.telcopulse.dto.BillRequestDto;
import com.ssg.telcopulse.dto.BillResponseDto;
import com.ssg.telcopulse.dto.BillSummaryDto;
import com.ssg.telcopulse.exception.SubscriberNotFoundException;
import com.ssg.telcopulse.model.Bill;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.UserRole;
import com.ssg.telcopulse.repository.BillRepository;
import com.ssg.telcopulse.repository.SubscriberRepository;
import com.ssg.telcopulse.security.CustomUserDetails;

@Service 
public class BillService {

    private final BillRepository billRepository;
    private final SubscriberRepository subscriberRepository;
    private static final Logger log = LoggerFactory.getLogger(BillService.class);

    public BillService(BillRepository billRepository,SubscriberRepository subscriberRepository) {
        this.billRepository=billRepository;
        this.subscriberRepository=subscriberRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public BillResponseDto createBill(Long subscriberId,BillRequestDto requestBill)
    {
        log.info("Generating new bill for subscriber ID: {}", subscriberId);
        Subscriber subscriber= subscriberRepository.findById(subscriberId).orElseThrow(()->new SubscriberNotFoundException(subscriberId));
        Bill bill = BillMapper.toEntity(requestBill);
        subscriber.addBill(bill);
        Bill createdBill = billRepository.save(bill);
        log.debug("New bill created with values {} " , createdBill);
        return BillMapper.toDto(createdBill);
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<BillSummaryDto> getBillsForASubscriber(Long subscriberId)
    {
        log.info("Fetching all bills for subscriber ID: {}", subscriberId);

        //User can access only his bill
         CustomUserDetails userDetails = (CustomUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();     
        // USER can access only their own bills
        if (userDetails.getRole() == UserRole.USER &&
            !Objects.equals(userDetails.getSubscriberId(), subscriberId)) {
                throw new AccessDeniedException("You cannot access someone else's bill");
        }

        //Using DTO Projections to fetch subscriber name and msisdn along with bill details
        return billRepository.findBySubscriberId(subscriberId);
    }


}
