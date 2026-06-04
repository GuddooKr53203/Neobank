package com.neobank.service;

import com.neobank.dto.BillRequest;
import com.neobank.dto.BillStatusUpdateRequest;
import com.neobank.entity.Bill;
import com.neobank.entity.BillStatus;
import com.neobank.entity.User;
import com.neobank.repository.BillRepository;
import com.neobank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RewardService rewardService;

    @InjectMocks
    private BillService billService;

    @Test
    void create_withPastDueDate_returnsBadRequest() {
        BillRequest request = new BillRequest();
        request.setBillerName("Electricity");
        request.setAmount(new BigDecimal("1200.00"));
        request.setDueDate(LocalDate.now().minusDays(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> billService.create(1L, request));

        assertEquals(400, ex.getStatusCode().value());
        verify(billRepository, never()).save(org.mockito.ArgumentMatchers.any(Bill.class));
    }

    @Test
    void updateStatus_invalidTransition_returnsBadRequest() {
        User owner = new User();
        owner.setId(1L);

        Bill bill = new Bill();
        bill.setId(10L);
        bill.setUser(owner);
        bill.setStatus(BillStatus.PAID);

        BillStatusUpdateRequest request = new BillStatusUpdateRequest();
        request.setStatus(BillStatus.OVERDUE);

        when(billRepository.findById(10L)).thenReturn(Optional.of(bill));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> billService.updateStatus(1L, 10L, request));

        assertEquals(400, ex.getStatusCode().value());
        verify(billRepository, never()).save(org.mockito.ArgumentMatchers.any(Bill.class));
    }

    @Test
    void getById_crossUserAccess_returnsForbidden() {
        User owner = new User();
        owner.setId(99L);

        Bill bill = new Bill();
        bill.setId(5L);
        bill.setUser(owner);
        bill.setDueDate(LocalDate.now().plusDays(1));

        when(billRepository.findById(5L)).thenReturn(Optional.of(bill));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> billService.getById(1L, 5L));

        assertEquals(403, ex.getStatusCode().value());
    }
}
