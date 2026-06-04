package com.neobank.repository;

import com.neobank.entity.Budget;
import com.neobank.entity.BudgetCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    // All budgets for a user
    List<Budget> findByUser_Id(Long userId);

    // List budgets for a user in a specific month (budgetMonth stored as first day of that month)
    List<Budget> findByUser_IdAndBudgetMonth(Long userId, LocalDate budgetMonth);

    // Optional: Used for uniqueness check if you have it in create()
    Optional<Budget> findByUser_IdAndCategoryAndBudgetMonth(Long userId, BudgetCategory category, LocalDate budgetMonth);
    boolean existsByUser_IdAndCategoryAndBudgetMonth(Long userId, BudgetCategory category, LocalDate budgetMonth);
    // Optional: if you used different naming earlier, keep old ones too
}