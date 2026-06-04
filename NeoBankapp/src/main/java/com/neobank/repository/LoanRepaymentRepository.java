package com.neobank.repository;

import com.neobank.entity.LoanRepayment;
import com.neobank.entity.LoanRepaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepaymentRepository extends JpaRepository<LoanRepayment, Long> {
    List<LoanRepayment> findByLoanAccount_IdOrderByInstallmentNumberAsc(Long loanAccountId);

    Page<LoanRepayment> findByLoanAccount_IdOrderByInstallmentNumberAsc(Long loanAccountId, Pageable pageable);

    Page<LoanRepayment> findByLoanAccount_IdAndPaymentStatusOrderByInstallmentNumberAsc(Long loanAccountId,
                                                                                         LoanRepaymentStatus paymentStatus,
                                                                                         Pageable pageable);

    Optional<LoanRepayment> findByIdAndLoanAccount_Id(Long id, Long loanAccountId);
}
