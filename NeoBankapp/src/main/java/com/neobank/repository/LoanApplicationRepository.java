package com.neobank.repository;

import com.neobank.entity.LoanApplication;
import com.neobank.entity.LoanApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    boolean existsByUser_IdAndLoanProduct_IdAndStatus(Long userId, Long loanProductId, LoanApplicationStatus status);

    List<LoanApplication> findByStatusOrderByCreatedAtAsc(LoanApplicationStatus status);

    List<LoanApplication> findByStatusOrderByCreatedAtDesc(LoanApplicationStatus status);

    List<LoanApplication> findAllByOrderByCreatedAtDesc();

    List<LoanApplication> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
