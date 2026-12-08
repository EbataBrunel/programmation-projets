package com.group.save.repository;

import com.group.save.dto.CashBoxNatureCountDto;
import com.group.save.dto.CashBoxTypeCountDto;
import com.group.save.entity.Card;
import com.group.save.entity.CashBox;
import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CashBoxRepository extends JpaRepository<CashBox, Long> {

    Optional<CashBox> findByPublicId(UUID publicId);

    List<CashBox> findByCashBoxNature(CashBoxNature cashBoxNature);

    // Calculer la somme de la caisse pour un type
    @Query("""
        SELECT COALESCE(SUM(c.amount), 0)
        FROM CashBox c
        WHERE  c.cashBoxType= :cashBoxType
        AND c.cashBoxNature NOT IN(CashBoxNature.DEPOT, CashBoxNature.RETRAIT) 
    """)
    BigDecimal sumCashBoxByType(@Param("cashBoxType") CashBoxType cashBoxType);

    // Calculer la somme de la caisse pour un type
    @Query("""
        SELECT COALESCE(SUM(c.amount), 0)
        FROM CashBox c
        WHERE  c.cashBoxType= :cashBoxType
        AND c.cashBoxNature = CashBoxNature.AUTRE
    """)
    BigDecimal sumCashBoxByTypeAutre(@Param("cashBoxType") CashBoxType cashBoxType);

    // Calculer la somme de la caisse pour un type et une naoture
    @Query("""
        SELECT COALESCE(SUM(c.amount), 0)
        FROM CashBox c
        WHERE  c.cashBoxNature= :cashBoxNature
    """)
    BigDecimal sumCashBoxByNature(@Param("cashBoxNature") CashBoxNature cashBoxNature);

    @Query("""
        SELECT new com.group.save.dto.CashBoxTypeCountDto(
            cb.cashBoxType,
            COUNT(cb.id)
        )
        FROM CashBox cb
        GROUP BY cb.cashBoxType
    """)
    List<CashBoxTypeCountDto> countCashBoxByType();

    @Query("""
        SELECT new com.group.save.dto.CashBoxNatureCountDto(
            cb.cashBoxNature,
            COUNT(cb.id)
        )
        FROM CashBox cb
        WHERE cb.cashBoxType = :cashBoxType
        GROUP BY cb.cashBoxNature
    """)
    List<CashBoxNatureCountDto> countCashBoxByNature(
            @Param("cashBoxType") CashBoxType cashBoxType
    );

}
