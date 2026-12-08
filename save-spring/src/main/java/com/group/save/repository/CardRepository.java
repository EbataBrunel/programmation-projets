package com.group.save.repository;

import com.group.save.dto.DailyWithdrawalDto;
import com.group.save.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<Card> findByPublicId(UUID publicId);

    List<Card> findByCustomerId(Long customerId);

    List<Card> findByCustomerIdAndIsClosedTrueAndIsWithdrawnFalse(Long customerId);

    boolean existsByNumber(String number);

    List<Card> findByCustomerIdAndIsClosed(
            Long customerId,
            Boolean isClosed
    );

    List<Card> findByCustomerIdAndIsClosedFalseAndPassageDateNotNull(
            Long customerId
    );

    List<Card> findByStartDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<Card> findByIdInAndCustomerId(
            List<Long> cardIds,
            Long customerId
    );

    @Query("""
            SELECT YEAR(c.startDate), COUNT(c)
            FROM Card c
            GROUP BY YEAR(c.startDate)
            ORDER BY YEAR(c.startDate)
        """)
    List<Object[]> countCardsByYear();

    @Query("""
        SELECT 
            c.customer.id, 
            c.customer.publicId, 
            c.customer.lastName, 
            c.customer.firstName, 
            COUNT(c)
        FROM Card c
        GROUP BY 
        c.customer.id, 
        c.customer.publicId, 
        c.customer.lastName, 
        c.customer.firstName
    """)
    List<Object[]> countCardsByCustomer();

    @Query("""
        SELECT COALESCE(SUM(c.amountTotal), 0)
        FROM Card c
    """)
    BigDecimal sumAmountTotal();

    @Query("""
        SELECT COALESCE(SUM(c.withdrawnTotal), 0)
        FROM Card c
    """)
    BigDecimal sumWithdrawnTotal();

    @Query("""
        SELECT c.isClosed, COUNT(c)
        FROM Card c
        GROUP BY c.isClosed
    """)
    List<Object[]> countCardsByClosed();

    @Query("""
        SELECT c.isFinished, COUNT(c)
        FROM Card c
        WHERE c.isClosed = true
        GROUP BY c.isFinished
    """)
    List<Object[]> countCardsByFinished();

    @Query("""
        SELECT COALESCE(SUM(c.amountTotal), 0)
        FROM Card c
        WHERE c.customer.id = :customerId
        AND c.isClosed = false
    """)
    BigDecimal sumAmountTotalByCustomerAndClosed(
            @Param("customerId") Long clientId
    );

    /* Somme totale des cartes en cours d'un client
    @Query("""
        SELECT COALESCE(SUM(c.amountTotal - (c.amount * (c.maxSpaceRemove + 1))), 0)
        FROM Card c
        WHERE c.customer.id = :customerId
          AND c.isClosed = false
          AND c.passageDate IS NOT NULL
    """)
    BigDecimal sumAmountToWithdraw(
            @Param("customerId") Long customerId
    );*/
    /* Somme total des retrait par date */
    @Query("""
        SELECT new com.group.save.dto.DailyWithdrawalDto(
            CAST(c.passageDate AS LocalDate),
            SUM(
                c.amountTotal -
                (c.amount * (c.maxSpaceRemove + 1))
            )
        )
        FROM Card c
        WHERE c.isClosed = false
          AND c.passageDate IS NOT NULL
          AND c.passageDate >= CURRENT_DATE
        GROUP BY CAST(c.passageDate AS LocalDate)
        ORDER BY CAST(c.passageDate AS LocalDate)
    """)
        List<DailyWithdrawalDto> findDailyWithdrawals();

    /* récupèrer toutes les cartes correspondant à une date donnée. */
    @Query("""
        SELECT c
        FROM Card c
        WHERE c.isClosed = false
          AND c.passageDate >= :startDate
          AND c.passageDate < :endDate
        ORDER BY c.customer.id, c.passageDate
    """)
        List<Card> findWithdrawalsByDate(
                @Param("startDate") LocalDateTime startDate,
                @Param("endDate") LocalDateTime endDate
        );

    /* Réinitialiser les dates de passage */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Card c
        SET c.passageDate = null
        WHERE c.passageDate IS NOT NULL
          AND c.isClosed = false
          AND c.isWithdrawn = false
          AND c.passageDate < :today
    """)
    int resetExpiredPassageDates(@Param("today") LocalDateTime today);

    @Query(""" 
            SELECT c 
            FROM Card c 
            WHERE c.passageDate >= :startDateTime 
            AND c.passageDate <= :endDateTime 
            ORDER BY c.passageDate ASC 
    """)
    List<Card> findCardsByPassageDateBetween(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );
}
