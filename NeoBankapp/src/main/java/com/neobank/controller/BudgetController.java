package com.neobank.controller;

import com.neobank.dto.BudgetRequest;
import com.neobank.dto.BudgetResponse;
import com.neobank.dto.BudgetSummaryResponse;
import com.neobank.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@Tag(name = "Budget Management", description = "Sprint 2 FR-3 Budgeting APIs")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Operation(summary = "Create monthly budget")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse create(@Valid @RequestBody BudgetRequest request) {
        return budgetService.create(request);
    }

    /** Simple list of all budgets for the authenticated user (no aggregation). */
    @Operation(summary = "List budgets for authenticated user")
    @GetMapping
    public List<BudgetResponse> listMine(@RequestParam(required = false) String month) {
        return budgetService.listForCurrentUser(month);
    }

    @Operation(summary = "Get budget summary for authenticated user")
    @GetMapping("/summary")
    public BudgetSummaryResponse summary(@RequestParam(required = false) String month) {
        String resolvedMonth = (month != null && !month.isBlank()) ? month : YearMonth.now().toString();
        return budgetService.getSummaryForCurrentUser(resolvedMonth);
    }

    @Operation(summary = "Get budget summary by user and month")
    @GetMapping({"/{userId}/{month}", "/summary/{userId}/{month}"})
    public BudgetSummaryResponse summaryByUserAndMonth(@PathVariable Long userId, @PathVariable String month) {
        return budgetService.getSummary(userId, month);
    }

    @Operation(summary = "Delete a budget entry")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        budgetService.deleteForCurrentUser(id);
    }
}