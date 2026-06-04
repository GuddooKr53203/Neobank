package com.neobank.repository;

import com.neobank.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    boolean existsByUser_IdAndBillerNameIgnoreCaseAndDueDateBetween(
            Long userId, String billerName, LocalDate start, LocalDate end);

    Optional<Bill> findByIdAndUser_Id(Long id, Long userId);

    List<Bill> findByUser_IdOrderByDueDateAsc(Long userId);
}