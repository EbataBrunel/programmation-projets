package com.group.save.repository;

import com.group.save.entity.LoanPaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LoanPaymentHistoryRepository
        extends JpaRepository<LoanPaymentHistory, Long> {

    List<LoanPaymentHistory>
    findByLoanPaymentPublicIdOrderByChangedAtDesc(UUID loanPaymentPublicId);
}