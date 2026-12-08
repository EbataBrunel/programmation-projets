package com.group.save.repository;

import com.group.save.entity.Card;
import com.group.save.entity.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepositRepository extends JpaRepository<Deposit, Long> {
    Optional<Deposit> findByPublicId(UUID publicId);

    List<Deposit> findByCardId(Long cardId);

    Optional<Deposit> findFirstByCardOrderByCreatedAtAsc(Card card);

    @Query("""
        SELECT 
            c.customer.id,
            c.customer.publicId,
            c.customer.lastName,
            c.customer.firstName,
            COUNT(DISTINCT c.id)
        FROM Card c
        JOIN c.deposits d
        GROUP BY 
            c.customer.id,
            c.customer.publicId,
            c.customer.lastName,
            c.customer.firstName
    """)
    List<Object[]> countCardByCustomerWithDeposit();

    @Query("""
        SELECT 
            d.card.id, 
            d.card.publicId, 
            d.card.number, 
            d.card.isClosed, 
            d.card.isFinished, 
            d.card.isWithdrawn, 
            d.card.amount, 
            d.card.amountTotal, 
            d.card.authorizedTotal, 
            d.card.withdrawnTotal,
            COUNT(d)
        FROM Deposit d
        WHERE d.card.customer.publicId = :publicId
        GROUP BY 
            d.card.id, 
            d.card.publicId, 
            d.card.number, 
            d.card.isClosed, 
            d.card.isFinished, 
            d.card.isWithdrawn, 
            d.card.amount, 
            d.card.amountTotal, 
            d.card.authorizedTotal, 
            d.card.withdrawnTotal
    """)
    List<Object[]> countDepositsByCardAndCustomer(
            @Param("publicId") UUID customerPublicId
    );

    // Calucler la ssomme des depôts d'une carte
    @Query("""
        SELECT COALESCE(SUM(d.amount), 0)
        FROM Deposit d
        WHERE d.card.id = :cardId
    """)
    BigDecimal sumDepistsBycard(@Param("cardId") Long cardId);

    @Query("""
        SELECT c.id, c.publicId, c.lastName, c.firstName, COUNT(c.id)
        FROM Customer c
        LEFT JOIN c.cards cd
        LEFT JOIN cd.deposits d
        GROUP BY c.id, c.publicId, c.lastName, c.firstName
        ORDER BY COUNT(c.id) DESC
    """)
    List<Object[]> countDepositsByCustomer();
}
