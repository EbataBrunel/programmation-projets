package com.group.save.repository;

import com.group.save.dto.UserPaymentCountDto;
import com.group.save.entity.SalaryPayment;
import com.group.save.entity.User;
import com.group.save.enums.SalaryPaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {

    Optional<SalaryPayment> findByPublicId(UUID publicId);

    Optional<SalaryPayment> findByReference(String reference);

    List<SalaryPayment> findByUserId(Long userId);

    List<SalaryPayment> findByAdminId(Long adminId);

    List<SalaryPayment> findByStatus(SalaryPaymentStatus status);

    List<SalaryPayment> findBySalaryMonth(YearMonth salaryMonth);

    boolean existsByUserIdAndSalaryMonth(Long userId, YearMonth salaryMonth);

    boolean existsByUserIdAndSalaryMonthAndPublicIdNot(Long userId, YearMonth salaryMonth, UUID publicId);

    @Query("""
        SELECT new com.group.save.dto.UserPaymentCountDto(
            sp.user.id,
            sp.user.publicId,
            sp.user.profile.lastName,
            sp.user.profile.firstName,
            COUNT(sp.id)
        )
        FROM SalaryPayment sp
        GROUP BY sp.user.id, sp.user.publicId, sp.user.profile.lastName, sp.user.profile.firstName
        ORDER BY COUNT(sp.id) DESC
    """)
    List<UserPaymentCountDto> countPaymentsByUser();

    @Query("""
            SELECT YEAR(sp.paymentDate), COUNT(sp)
            FROM SalaryPayment sp
            GROUP BY YEAR(sp.paymentDate)
            ORDER BY YEAR(sp.paymentDate)
        """)
    List<Object[]> countPaymentsByYear();

    @Query("""
        SELECT sp
        FROM SalaryPayment sp
        WHERE sp.salaryMonth >= :startMonth
          AND sp.salaryMonth <= :endMonth
        ORDER BY sp.salaryMonth ASC, sp.paymentDate ASC
    """)
    List<SalaryPayment> findAllByYear(
                @Param("startMonth") YearMonth startMonth,
                @Param("endMonth") YearMonth endMonth
    );

    // Somme de tous les paiements
    @Query("""
        SELECT COALESCE(SUM(sp.netAmount), 0)
        FROM SalaryPayment sp
        WHERE sp.status = com.group.save.enums.SalaryPaymentStatus.PAID
    """)
    BigDecimal sumAllNetAmount();


    // Somme pour une année
    @Query("""
        SELECT COALESCE(SUM(sp.netAmount), 0)
        FROM SalaryPayment sp
        WHERE sp.salaryMonth >= :startMonth
          AND sp.salaryMonth <= :endMonth
    """)
    BigDecimal sumNetAmountByYear(
            @Param("startMonth") YearMonth startMonth,
            @Param("endMonth") YearMonth endMonth
    );


    // Somme pour un mois précis
    @Query("""
        SELECT COALESCE(SUM(sp.netAmount), 0)
        FROM SalaryPayment sp
        WHERE sp.salaryMonth = :salaryMonth
    """)
    BigDecimal sumNetAmountByMonth(
            @Param("salaryMonth") YearMonth salaryMonth
    );

    /*
    * Compter le nombre de paiements d'un en attente de validation
     */
    long countByUser_IdAndStatus(
            Long userId,
            SalaryPaymentStatus status
    );

    /*
     * Compter le nombre de paiements en attente de validation
     */
    long countByStatus(
            SalaryPaymentStatus status
    );

}
