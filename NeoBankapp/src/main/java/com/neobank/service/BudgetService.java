package com.neobank.service;

import com.neobank.dto.BudgetRequest;
import com.neobank.dto.BudgetResponse;
import com.neobank.dto.BudgetSummaryResponse;
import com.neobank.entity.Budget;
import com.neobank.entity.BudgetCategory;
import com.neobank.entity.Transaction;
import com.neobank.repository.BudgetRepository;
import com.neobank.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CurrentUserService currentUserService;
    private final TransactionRepository transactionRepository;

    // Configurable keyword map: description keywords → BudgetCategory
    private static final Map<String, BudgetCategory> KEYWORD_MAP = Map.ofEntries(
            Map.entry("grocery", BudgetCategory.GROCERIES),
            Map.entry("groceries", BudgetCategory.GROCERIES),
            Map.entry("supermarket", BudgetCategory.GROCERIES),
            Map.entry("food", BudgetCategory.GROCERIES),
            Map.entry("vegetables", BudgetCategory.GROCERIES),
            Map.entry("fruits", BudgetCategory.GROCERIES),
            Map.entry("milk", BudgetCategory.GROCERIES),
            Map.entry("bread", BudgetCategory.GROCERIES),
            Map.entry("shop", BudgetCategory.GROCERIES),
            Map.entry("mart", BudgetCategory.GROCERIES),
            Map.entry("store", BudgetCategory.GROCERIES),
            Map.entry("electricity", BudgetCategory.UTILITIES),
            Map.entry("water", BudgetCategory.UTILITIES),
            Map.entry("gas", BudgetCategory.UTILITIES),
            Map.entry("internet", BudgetCategory.UTILITIES),
            Map.entry("phone", BudgetCategory.UTILITIES),
            Map.entry("mobile", BudgetCategory.UTILITIES),
            Map.entry("recharge", BudgetCategory.UTILITIES),
            Map.entry("bill", BudgetCategory.UTILITIES),
            Map.entry("utility", BudgetCategory.UTILITIES),
            Map.entry("wifi", BudgetCategory.UTILITIES),
            Map.entry("broadband", BudgetCategory.UTILITIES),
            Map.entry("rent", BudgetCategory.RENT),
            Map.entry("lease", BudgetCategory.RENT),
            Map.entry("mortgage", BudgetCategory.RENT),
            Map.entry("housing", BudgetCategory.RENT),
            Map.entry("apartment", BudgetCategory.RENT),
            Map.entry("movie", BudgetCategory.ENTERTAINMENT),
            Map.entry("netflix", BudgetCategory.ENTERTAINMENT),
            Map.entry("spotify", BudgetCategory.ENTERTAINMENT),
            Map.entry("game", BudgetCategory.ENTERTAINMENT),
            Map.entry("gaming", BudgetCategory.ENTERTAINMENT),
            Map.entry("entertainment", BudgetCategory.ENTERTAINMENT),
            Map.entry("cinema", BudgetCategory.ENTERTAINMENT),
            Map.entry("concert", BudgetCategory.ENTERTAINMENT),
            Map.entry("party", BudgetCategory.ENTERTAINMENT),
            Map.entry("fun", BudgetCategory.ENTERTAINMENT),
            Map.entry("transfer", BudgetCategory.TRANSFER),
            Map.entry("sent", BudgetCategory.TRANSFER),
            Map.entry("upi", BudgetCategory.TRANSFER),
            Map.entry("neft", BudgetCategory.TRANSFER),
            Map.entry("imps", BudgetCategory.TRANSFER),
            Map.entry("payment", BudgetCategory.TRANSFER)
    );

    public BudgetService(BudgetRepository budgetRepository,
                         CurrentUserService currentUserService,
                         TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.currentUserService = currentUserService;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public BudgetResponse create(BudgetRequest request) {
        var user = currentUserService.getCurrentUser();
        YearMonth ym = parseMonth(request.month());

        if (request.limitAmount() == null || request.limitAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budget limit must be greater than zero");
        }

        boolean exists = budgetRepository.existsByUser_IdAndCategoryAndBudgetMonth(
                user.getId(), request.category(), ym.atDay(1));
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Budget already exists for this category and month");
        }

        Budget b = new Budget();
        b.setUser(user);
        b.setCategory(request.category());
        b.setBudgetMonth(ym.atDay(1));
        b.setLimitAmount(request.limitAmount());

        b = budgetRepository.save(b);
        return new BudgetResponse(b.getId(), b.getCategory(), b.getBudgetMonth(), b.getLimitAmount(), b.getSpentAmount());
    }

    @Transactional(readOnly = true)
    public BudgetSummaryResponse getSummary(Long userId, String month) {
        currentUserService.assertOwner(userId);
        return buildSummary(userId, month);
    }

    @Transactional(readOnly = true)
    public BudgetSummaryResponse getSummaryForCurrentUser(String month) {
        var user = currentUserService.getCurrentUser();
        return buildSummary(user.getId(), month);
    }

    /** Simple list of budget records for the authenticated user, optionally filtered by month. */
    @Transactional(readOnly = true)
    public List<BudgetResponse> listForCurrentUser(String month) {
        var user = currentUserService.getCurrentUser();
        List<Budget> budgets;
        if (month != null && !month.isBlank()) {
            YearMonth ym = parseMonth(month);
            budgets = budgetRepository.findByUser_IdAndBudgetMonth(user.getId(), ym.atDay(1));
        } else {
            budgets = budgetRepository.findByUser_Id(user.getId());
        }
        return budgets.stream()
                .map(b -> new BudgetResponse(b.getId(), b.getCategory(), b.getBudgetMonth(), b.getLimitAmount(), b.getSpentAmount()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteForCurrentUser(Long budgetId) {
        var user = currentUserService.getCurrentUser();
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));

        if (budget.getUser() == null || !user.getId().equals(budget.getUser().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden");
        }

        budgetRepository.delete(budget);
    }

    private BudgetSummaryResponse buildSummary(Long userId, String month) {
        YearMonth ym = parseMonth(month);
        LocalDate monthStart = ym.atDay(1);
        LocalDateTime start = monthStart.atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);

        // Fetch all DEBIT transactions for this user in the month
        List<Transaction> txns = transactionRepository
                .findByAccount_User_IdAndTransactionDateBetween(userId, start, end);

        // Classify each transaction into a BudgetCategory based on description keywords
        Map<BudgetCategory, BigDecimal> spentByCategory = txns.stream()
                .filter(t -> t.getType() == Transaction.TransactionType.DEBIT)
                .collect(Collectors.groupingBy(
                        t -> classifyTransaction(t.getDescription()),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        // Build summary items for each budget
        List<Budget> budgets = budgetRepository.findByUser_IdAndBudgetMonth(userId, monthStart);

        List<BudgetSummaryResponse.Item> items = budgets
                .stream()
                .map(b -> {
                    BigDecimal spent = spentByCategory.getOrDefault(b.getCategory(), BigDecimal.ZERO);
                    BigDecimal limit = b.getLimitAmount() == null ? BigDecimal.ZERO : b.getLimitAmount();
                    BigDecimal remaining = limit.subtract(spent);
                    BigDecimal util = limit.compareTo(BigDecimal.ZERO) == 0
                            ? BigDecimal.ZERO
                            : spent.multiply(BigDecimal.valueOf(100))
                                   .divide(limit, 2, RoundingMode.HALF_UP);
                    return new BudgetSummaryResponse.Item(b.getCategory(), limit, spent, remaining, util);
                })
                .collect(Collectors.toList());

        return new BudgetSummaryResponse(userId, ym.toString(), items);
    }

    /**
     * Match transaction description to a BudgetCategory via keyword map.
     * Unmatched transactions → OTHER.
     */
    private BudgetCategory classifyTransaction(String description) {
        if (description == null || description.isBlank()) return BudgetCategory.OTHER;
        String lower = description.toLowerCase();
        for (var entry : KEYWORD_MAP.entrySet()) {
            if (lower.contains(entry.getKey())) return entry.getValue();
        }
        return BudgetCategory.OTHER;
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Month must be in YYYY-MM format");
        }
    }

    // ── Public helpers for real-time budget tracking ──────────────────────

    /**
     * Called by TransactionService after a DEBIT transaction.
     * Classifies the description → category, finds the matching budget for
     * the current month, and increments its spentAmount.
     */
    @Transactional
    public void addSpending(Long userId, String description, BigDecimal amount) {
        BudgetCategory category = classifyTransaction(description);
        LocalDate monthStart = YearMonth.now().atDay(1);

        var optBudget = budgetRepository.findByUser_IdAndCategoryAndBudgetMonth(userId, category, monthStart);

        if (optBudget.isPresent()) {
            Budget budget = optBudget.get();
            BigDecimal current = budget.getSpentAmount() == null ? BigDecimal.ZERO : budget.getSpentAmount();
            budget.setSpentAmount(current.add(amount));
            budgetRepository.save(budget);
        }
    }

    public BudgetCategory classifyDescription(String description) {
        return classifyTransaction(description);
    }
    }
