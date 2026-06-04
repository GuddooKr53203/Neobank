package com.neobank.controller;

import com.neobank.dto.BillRequest;
import com.neobank.dto.BillResponse;
import com.neobank.dto.BillStatusUpdateRequest;
import com.neobank.service.BillService;
import com.neobank.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
@Tag(name = "Bill Management", description = "Sprint 2 FR-4 Bills APIs")
public class BillController {

    private final BillService billService;
    private final CurrentUserService currentUserService;

    public BillController(BillService billService, CurrentUserService currentUserService) {
        this.billService = billService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Create bill")
    @PostMapping
    public ResponseEntity<BillResponse> create(@Valid @RequestBody BillRequest req) {
        Long userId = currentUserService.getCurrentUser().getId();
        BillResponse created = billService.create(userId, req);
        return ResponseEntity.status(201).body(created);
    }

    @Operation(summary = "Update bill status")
    @PatchMapping("/{id}/status")
    public ResponseEntity<BillResponse> updateStatus(@PathVariable Long id, @Valid @RequestBody BillStatusUpdateRequest req) {
        Long userId = currentUserService.getCurrentUser().getId();
        BillResponse updated = billService.updateStatus(userId, id, req);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "List my bills")
    @GetMapping
    public List<BillResponse> listMine() {
        Long userId = currentUserService.getCurrentUser().getId();
        return billService.listWithReminder(userId);
    }

    @Operation(summary = "Get bill by id")
    @GetMapping("/{id}")
    public BillResponse getById(@PathVariable Long id) {
        Long userId = currentUserService.getCurrentUser().getId();
        return billService.getById(userId, id);
    }
}