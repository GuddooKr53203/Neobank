package com.neobank.controller;

import com.neobank.dto.AccountResponse;
import com.neobank.dto.AccountTransactionRequest;
import com.neobank.dto.CreateAccountRequest;
import com.neobank.dto.TransactionResponse;
import com.neobank.service.AccountService;
import com.neobank.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Account management and account transaction endpoints")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @PostMapping
    @Operation(summary = "Create account", description = "Creates account for authenticated user; ownership always from JWT context")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));
    }

    @GetMapping
    @Operation(summary = "List my accounts")
    public ResponseEntity<List<AccountResponse>> getAccounts() {
        return ResponseEntity.ok(accountService.getMyAccounts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get my account by id")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getMyAccountById(id));
    }

    /**
     * SRS FR-2 contract:
     * GET /api/accounts/{id}/transactions
     */
    @GetMapping("/{id}/transactions")
    @Operation(summary = "Get account transactions", description = "Paginated transaction history sorted by date descending")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(
        @PathVariable Long id,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(transactionService.getTransactionHistory(id, page, size));
    }

    /**
     * SRS FR-2 contract:
     * POST /api/accounts/{id}/transactions
     */
    @PostMapping("/{id}/transactions")
    @Operation(summary = "Create account transaction", description = "Creates CREDIT or DEBIT transaction with ownership, amount and overdraft checks")
    public ResponseEntity<TransactionResponse> createAccountTransaction(
        @PathVariable Long id,
        @Valid @RequestBody AccountTransactionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createTransaction(id, request));
    }

    /**
     * Day 8 Admin Dashboard
     * GET /api/admin/accounts - Get all accounts in the system
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all accounts (ADMIN)")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
}
