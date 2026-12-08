package com.ssg.telcopulse.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import com.ssg.telcopulse.config.JpaAuditingConfig;
import com.ssg.telcopulse.dto.BillSummaryDto;
import com.ssg.telcopulse.model.Bill;
import com.ssg.telcopulse.model.BillStatus;
import com.ssg.telcopulse.model.Subscriber;
import com.ssg.telcopulse.model.SubscriberStatus;

@DataJpaTest
@Import(JpaAuditingConfig.class)
class BillRepositoryTest {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private SubscriberRepository subscriberRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findBySubscriberId_ShouldReturnBillsForSubscriber() {

        Subscriber subscriber = new Subscriber("John", "+12345678901", "Premium", SubscriberStatus.ACTIVE);
        entityManager.persist(subscriber);

        Bill bill = new Bill();
        bill.setBillNumber("BILL001");
        bill.setAmount(new BigDecimal("150.00"));
        bill.setDueDate(LocalDate.of(2026, 12, 31));
        bill.setSubscriber(subscriber);
        bill.setBillStatus(BillStatus.GENERATED);

        entityManager.persist(bill);
        entityManager.flush();
        entityManager.clear();

        List<BillSummaryDto> result = billRepository.findBySubscriberId(subscriber.getId());

        assertEquals(1, result.size());
        assertEquals("John", result.get(0).name());
        assertEquals("+12345678901", result.get(0).msisdn());
        assertEquals("BILL001", result.get(0).billNumber());
        assertEquals(0, new BigDecimal("150.00").compareTo(result.get(0).amount()));
    }

    @Test
    void findBySubscriberId_WhenMultipleBillsExist_ShouldReturnAllBills() {

        Subscriber subscriber = new Subscriber("John", "+12345678901", "Premium", SubscriberStatus.ACTIVE);
        entityManager.persist(subscriber);

        Bill bill1 = new Bill();
        bill1.setBillNumber("BILL001");
        bill1.setAmount(new BigDecimal("100.00"));
        bill1.setDueDate(LocalDate.of(2026, 12, 31));
        bill1.setSubscriber(subscriber);
        bill1.setBillStatus(BillStatus.OVERDUE);

        Bill bill2 = new Bill();
        bill2.setBillNumber("BILL002");
        bill2.setAmount(new BigDecimal("200.00"));
        bill2.setDueDate(LocalDate.of(2027, 1, 31));
        bill2.setSubscriber(subscriber);
        bill2.setBillStatus(BillStatus.GENERATED);

        entityManager.persist(bill1);
        entityManager.persist(bill2);

        entityManager.flush();
        entityManager.clear();

        List<BillSummaryDto> result = billRepository.findBySubscriberId(subscriber.getId());

        assertEquals(2, result.size());

        assertTrue(result.stream().anyMatch(b -> b.billNumber().equals("BILL001")));

        assertTrue(result.stream().anyMatch(b -> b.billNumber().equals("BILL002")));
    }

    @Test
    void findBySubscriberId_WhenNoBillsExist_ShouldReturnEmptyList() {

        Subscriber subscriber = new Subscriber("John", "+12345678901", "Premium", SubscriberStatus.ACTIVE);

        entityManager.persist(subscriber);
        entityManager.flush();

        List<BillSummaryDto> result = billRepository.findBySubscriberId(subscriber.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void findBySubscriberId_ShouldReturnOnlyBillsOfRequestedSubscriber() {
        Subscriber subscriber1 = new Subscriber("John", "+12345678901", "Premium", SubscriberStatus.ACTIVE);
        Subscriber subscriber2 = new Subscriber("David", "+12345678902", "Basic", SubscriberStatus.ACTIVE);

        entityManager.persist(subscriber1);
        entityManager.persist(subscriber2);

        Bill bill1 = new Bill();
        bill1.setBillNumber("BILL001");
        bill1.setAmount(new BigDecimal("100.00"));
        bill1.setDueDate(LocalDate.of(2026, 12, 31));
        bill1.setSubscriber(subscriber1);
        bill1.setBillStatus(BillStatus.GENERATED);

        Bill bill2 = new Bill();
        bill2.setBillNumber("BILL002");
        bill2.setAmount(new BigDecimal("200.00"));
        bill2.setDueDate(LocalDate.of(2026, 12, 31));
        bill2.setSubscriber(subscriber2);
        bill2.setBillStatus(BillStatus.PAID);

        entityManager.persist(bill1);
        entityManager.persist(bill2);

        entityManager.flush();
        entityManager.clear();

        List<BillSummaryDto> result = billRepository.findBySubscriberId(subscriber1.getId());

        assertEquals(1, result.size());
        assertEquals("BILL001", result.get(0).billNumber());
        assertEquals("John", result.get(0).name());
    }

    @Test
    void findBySubscriberId_ShouldPopulateAllDtoFields() {

        Subscriber subscriber = new Subscriber("John", "+12345678901", "Premium", SubscriberStatus.ACTIVE);
        entityManager.persist(subscriber);

        Bill bill = new Bill();
        bill.setBillNumber("BILL001");
        bill.setAmount(new BigDecimal("250.50"));
        bill.setDueDate(LocalDate.of(2026, 12, 31));
        bill.setSubscriber(subscriber);
        bill.setBillStatus(BillStatus.PAID);

        entityManager.persist(bill);
        entityManager.flush();
        entityManager.clear();

        List<BillSummaryDto> result = billRepository.findBySubscriberId(subscriber.getId());

        BillSummaryDto dto = result.get(0);

        assertEquals("+12345678901", dto.msisdn());
        assertEquals("John", dto.name());
        assertEquals("BILL001", dto.billNumber());
        assertEquals(0, new BigDecimal("250.50").compareTo(dto.amount()));
        assertEquals(LocalDate.of(2026, 12, 31), dto.dueDate());
    }

}
