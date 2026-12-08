package com.group.save.repository;

import com.group.save.dto.UnpaidMonthCountDto;
import com.group.save.dto.UserUnpaidMonthCountDto;
import com.group.save.entity.UnpaidMonth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UnpaidMonthRepository extends JpaRepository<UnpaidMonth, Long> {

    Optional<UnpaidMonth> findByPublicId(UUID publicId);

    List<UnpaidMonth> findByUserId(Long userId);

    List<UnpaidMonth> findByMonth(YearMonth Month);

    boolean existsByUserIdAndMonth(
            Long userId,
            YearMonth yearMonth
    );

    boolean existsByUserIdAndMonthAndPublicIdNot(
            Long userId,
            YearMonth yearMonth,
            UUID publicId
    );

    @Query("""
        SELECT new com.group.save.dto.UserUnpaidMonthCountDto(
            up.user.id,
            up.user.publicId,
            up.user.profile.lastName,
            up.user.profile.firstName,
            COUNT(up.id)
        )
        FROM UnpaidMonth up
        GROUP BY up.user.id, up.user.publicId, up.user.profile.lastName, up.user.profile.firstName
        ORDER BY COUNT(up.id) DESC
    """)
    List<UserUnpaidMonthCountDto> countUnpaidMonthsByUser();

    @Query("""
        SELECT new com.group.save.dto.UnpaidMonthCountDto(
            u.month,
            COUNT(u.id)
        )
        FROM UnpaidMonth u
        GROUP BY u.month
        ORDER BY u.month DESC
    """)
    List<UnpaidMonthCountDto> countByMonth();

}
