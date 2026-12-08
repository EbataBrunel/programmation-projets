package com.group.save.repository;

import com.group.save.dto.CustomerLoanRequestCountDto;
import com.group.save.dto.LoanRequestYearCountDto;
import com.group.save.entity.LoanRequest;
import com.group.save.enums.LoanRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {

    Optional<LoanRequest> findByPublicId(UUID publicId);

    List<LoanRequest> findByCustomerId(Long userId);

    List<LoanRequest> findByStatus(
            LoanRequestStatus status
    );

    Optional<LoanRequest> findTopByCustomerIdOrderByCreatedAtDesc(Long customerId);

    long countByCustomerIdAndStatus(
            Long customerId,
            LoanRequestStatus loanRequestStatus
    );

    @Query("""
        SELECT new com.group.save.dto.CustomerLoanRequestCountDto(
            lr.customer.id,
            lr.customer.publicId,
            lr.customer.lastName,
            lr.customer.firstName,
            COUNT(lr.id)
        )
        FROM LoanRequest lr
        GROUP BY lr.customer.id, lr.customer.publicId, lr.customer.lastName, lr.customer.firstName
        ORDER BY COUNT(lr.id) DESC
    """)
    List<CustomerLoanRequestCountDto> countLoanRequestsByCustomer();
        @Query("""
        SELECT lr
        FROM LoanRequest lr
        WHERE lr.status = :status
          AND lr.createdAt >= :startDate
          AND lr.createdAt < :endDate
        ORDER BY lr.createdAt DESC
    """)
    List<LoanRequest> findByStatusAndCreatedAtBetween(
            @Param("status") LoanRequestStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Calucler la somme de prêt
    @Query("""
        SELECT COALESCE(SUM(lp.amount), 0)
        FROM LoanRequest lp
        WHERE lp.status = LoanRequestStatus.ACCEPTEE
    """)
    BigDecimal sumAnountLoanRequest();

    // Calucler la somme de prêt avec interêt
    @Query("""
        SELECT COALESCE(SUM(lp.totalPayment), 0)
        FROM LoanRequest lp
    """)
    BigDecimal sumTotalAnountLoanRequest();

    // Calucler la somme de prêt de remboursement
    @Query("""
        SELECT COALESCE(SUM(lp.totalPayment), 0)
        FROM LoanRequest lp
    """)
    BigDecimal sumTotalPaymentLoanRequest();

    @Query("""
    SELECT new com.group.save.dto.LoanRequestYearCountDto(
        YEAR(l.createdAt),
        COUNT(l)
    )
    FROM LoanRequest l
    GROUP BY YEAR(l.createdAt)
    ORDER BY YEAR(l.createdAt) DESC
""")
    List<LoanRequestYearCountDto> countLoanRequestByYear();


    @Query("""
        SELECT COUNT(lp.id)
        FROM LoanRequest lp
        WHERE lp.customer.id = :customerId
          AND lp.status IN (
              com.group.save.enums.LoanRequestStatus.EN_ATTENTE,
              com.group.save.enums.LoanRequestStatus.EN_ETUDE
          )
    """)
    long countByCustomerIdAndStatus(
            @Param("customerId") Long customerId
    );
}