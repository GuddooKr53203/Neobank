package com.neobank.service;

import com.neobank.dto.BillRequest;
import com.neobank.dto.BillResponse;
import com.neobank.dto.BillStatusUpdateRequest;
import com.neobank.entity.Bill;
import com.neobank.entity.BillStatus;
import com.neobank.repository.BillRepository;
import com.neobank.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BillService {

    private final BillRepository billRepository;
    private final UserRepository userRepository;
    private final RewardService rewardService;

    public BillService(BillRepository billRepository, UserRepository userRepository, RewardService rewardService) {
        this.billRepository = billRepository;
        this.userRepository = userRepository;
        this.rewardService = rewardService;
    }

    @Transactional
    public BillResponse create(Long userId, BillRequest req) {
        if (req.getAmount() == null || req.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be greater than zero");
        }
        if (req.getDueDate() == null || !req.getDueDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dueDate must be in the future");
        }

        YearMonth ym = YearMonth.from(req.getDueDate());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        boolean duplicate = billRepository.existsByUser_IdAndBillerNameIgnoreCaseAndDueDateBetween(
                userId, req.getBillerName(), start, end
        );
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate bill for the same biller in this month");
        }

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Bill bill = new Bill();
        bill.setUser(user);
        bill.setBillerName(req.getBillerName());
        bill.setAmount(req.getAmount());
        bill.setDueDate(req.getDueDate());
        bill.setStatus(BillStatus.PENDING);

        Bill saved = billRepository.save(bill);
        return toResponse(saved, computeRemindMe(saved.getDueDate()));
    }

    @Transactional
    public BillResponse updateStatus(Long userId, Long billId, BillStatusUpdateRequest req) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill not found"));

        if (bill.getUser() == null || !userId.equals(bill.getUser().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden");
        }

        BillStatus oldStatus = bill.getStatus();
        BillStatus newStatus = req.getStatus();
        if (!isValidTransition(oldStatus, newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status transition");
        }

        bill.setStatus(newStatus);
        Bill saved = billRepository.save(bill);

        // Reward accrual: award 10 points when bill transitions PENDING → PAID
        if (oldStatus == BillStatus.PENDING && newStatus == BillStatus.PAID) {
            rewardService.addPoints(userId, 10);
        }

        return toResponse(saved, computeRemindMe(saved.getDueDate()));
    }

    @Transactional(readOnly = true)
    public List<BillResponse> listWithReminder(Long userId) {
        return billRepository.findByUser_IdOrderByDueDateAsc(userId).stream()
                .map(b -> toResponse(b, computeRemindMe(b.getDueDate())))
                .toList();
    }

    @Transactional(readOnly = true)
    public BillResponse getById(Long userId, Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill not found"));

        if (bill.getUser() == null || !userId.equals(bill.getUser().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden");
        }

        return toResponse(bill, computeRemindMe(bill.getDueDate()));
    }

    private boolean isValidTransition(BillStatus from, BillStatus to) {
        if (from == null || to == null) return false;
        // SRS BR-04: Only PENDING → PAID or PENDING → OVERDUE are valid
        return from == BillStatus.PENDING && (to == BillStatus.PAID || to == BillStatus.OVERDUE);
    }

    private boolean computeRemindMe(LocalDate dueDate) {
        if (dueDate == null) return false;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
        return days >= 0 && days <= 3;
    }

    private BillResponse toResponse(Bill bill, boolean remindMe) {
        BillResponse r = new BillResponse();
        r.setId(bill.getId());
        r.setBillerName(bill.getBillerName());
        r.setAmount(bill.getAmount() == null ? null : bill.getAmount().doubleValue());
        r.setDueDate(bill.getDueDate());
        r.setStatus(bill.getStatus());
        r.setRemindMe(remindMe);
        return r;
    }
}