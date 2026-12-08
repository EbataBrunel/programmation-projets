package com.group.save.repository;

import com.group.save.dto.LoanPaymentCountDto;
import com.group.save.entity.LoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanPaymentRepository  extends JpaRepository<LoanPayment, Long> {

    Optional<LoanPayment> findByPublicId(UUID publicId);

    List<LoanPayment> findByLoanRequestIdOrderByMonthAsc(Long loanRequestId);

    boolean existsByLoanRequestIdAndMonth(Long loanRequestId, YearMonth month);

    boolean existsByLoanRequestIdAndMonthAndPublicIdNot(Long loanRequestId, YearMonth month, UUID publicId);

    @Query("""
        SELECT new com.group.save.dto.LoanPaymentCountDto(
            lp.loanRequest.id,
            lp.loanRequest.publicId,
            lp.loanRequest.customer.lastName,
            lp.loanRequest.customer.firstName,
            lp.loanRequest.startDate,
            lp.loanRequest.endDate,
            lp.loanRequest.finished,
            COUNT(lp)
        )
        FROM LoanPayment lp
        GROUP BY lp.loanRequest.id, 
            lp.loanRequest.publicId,
            lp.loanRequest.customer.lastName,
            lp.loanRequest.customer.firstName,
            lp.loanRequest.startDate,
            lp.loanRequest.endDate,
            lp.loanRequest.finished
    """)
    List<LoanPaymentCountDto> countLoanPaymentByLoanRequest();

    // Calucler la ssomme de remboursement de prêt
    @Query("""
        SELECT COALESCE(SUM(lp.amount), 0)
        FROM LoanPayment lp
        WHERE lp.loanRequest.id = :loanRequestId
    """)
    BigDecimal sumLoanPaymentByLoanRequest(@Param("loanRequestId") Long loanRequestId);
}
