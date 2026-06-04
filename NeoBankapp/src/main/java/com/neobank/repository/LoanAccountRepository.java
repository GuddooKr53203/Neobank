package com.neobank.repository;

import com.neobank.entity.LoanAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanAccountRepository extends JpaRepository<LoanAccount, Long> {
    List<LoanAccount> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
