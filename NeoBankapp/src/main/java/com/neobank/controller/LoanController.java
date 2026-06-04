package com.neobank.controller;

import com.neobank.dto.*;
import com.neobank.entity.LoanApplicationStatus;
import com.neobank.entity.LoanRepaymentStatus;
import com.neobank.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loan Management", description = "Sprint 3 Loan Management APIs")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @Operation(summary = "Create loan product (ADMIN only)")
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public LoanProductResponse createLoanProduct(@Valid @RequestBody LoanProductRequest request) {
        return loanService.createLoanProduct(request);
    }

    @Operation(summary = "Update loan product (ADMIN only)")
    @PutMapping("/products/{loanProductId}")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanProductResponse updateLoanProduct(@PathVariable Long loanProductId,
                                                 @Valid @RequestBody LoanProductRequest request) {
        return loanService.updateLoanProduct(loanProductId, request);
    }

    @Operation(summary = "List all available loan products")
    @GetMapping("/products")
    public List<LoanProductResponse> listLoanProducts() {
        return loanService.listLoanProducts();
    }

    @Operation(summary = "Get loan product by id")
    @GetMapping("/products/{id}")
    public LoanProductResponse getLoanProduct(@PathVariable Long id) {
        return loanService.getLoanProduct(id);
    }

    @Operation(summary = "Submit loan application (CUSTOMER only)")
    @PostMapping("/apply")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public LoanApplicationResponse apply(@Valid @RequestBody LoanApplicationRequest request) {
        return loanService.apply(request);
    }

    @Operation(summary = "Approve or reject a loan application (ADMIN only)")
    @PutMapping("/{loanApplicationId}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanApplicationResponse decide(@PathVariable Long loanApplicationId,
                                          @Valid @RequestBody LoanDecisionRequest request) {
        return loanService.decide(loanApplicationId, request);
    }

    @Operation(summary = "List current user's loan applications")
    @GetMapping("/applications/mine")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public List<LoanApplicationResponse> myApplications() {
        return loanService.listMyApplications();
    }

    @Operation(summary = "List current user's loan applications (spec path)")
    @GetMapping("/my-applications")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public List<LoanApplicationResponse> myApplicationsSpecPath() {
        return loanService.listMyApplications();
    }

    @Operation(summary = "List pending applications for admin review")
    @GetMapping("/applications/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LoanApplicationResponse> pendingApplications() {
        return loanService.listPendingApplications();
    }

    @Operation(summary = "List loan applications for admin with optional status filter")
    @GetMapping("/applications/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LoanApplicationResponse> adminApplications(@RequestParam(required = false) LoanApplicationStatus status) {
        return loanService.listAdminApplications(status);
    }

    @Operation(summary = "List loan applications for admin with optional status filter (spec path)")
    @GetMapping("/admin/applications")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LoanApplicationResponse> adminApplicationsSpecPath(@RequestParam(required = false) LoanApplicationStatus status) {
        return loanService.listAdminApplications(status);
    }

    @Operation(summary = "List current user's loan accounts")
    @GetMapping("/accounts/mine")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public List<LoanAccountResponse> myLoanAccounts() {
        return loanService.listMyLoanAccounts();
    }

    @Operation(summary = "List current user's loan accounts (spec path)")
    @GetMapping("/my-accounts")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public List<LoanAccountResponse> myLoanAccountsSpecPath() {
        return loanService.listMyLoanAccounts();
    }

    @Operation(summary = "Get repayment schedule for a loan account")
    @GetMapping("/{loanAccountId}/repayments")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public List<LoanRepaymentResponse> repayments(@PathVariable Long loanAccountId,
                                                  @RequestParam(required = false) LoanRepaymentStatus status,
                                                  @RequestParam(required = false) Integer page,
                                                  @RequestParam(required = false) Integer size) {
        return loanService.getRepayments(loanAccountId, status, page, size);
    }

    @Operation(summary = "Mark a loan repayment installment as paid")
    @PatchMapping("/{loanAccountId}/repayments/{repaymentId}/pay")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public LoanRepaymentResponse payRepayment(@PathVariable Long loanAccountId,
                                              @PathVariable Long repaymentId) {
        return loanService.markRepaymentPaid(loanAccountId, repaymentId);
    }

    @Operation(summary = "Mark a loan repayment installment as paid (POST compatibility alias)")
    @PostMapping("/{loanAccountId}/repayments/{repaymentId}/pay")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public LoanRepaymentResponse payRepaymentPostAlias(@PathVariable Long loanAccountId,
                                                       @PathVariable Long repaymentId) {
        return loanService.markRepaymentPaid(loanAccountId, repaymentId);
    }
}
