package com.group.save.repository;

import com.group.save.dto.UserReportCountDto;
import com.group.save.entity.Report;
import com.group.save.enums.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByPublicId(UUID publicId);

    boolean existsByReportTypeAndDateAndUserId(
            ReportType reportType,
            LocalDate date,
            Long userId
    );

    boolean existsByReportTypeAndDateAndUserIdAndPublicIdNot(
            ReportType reportType,
            LocalDate date,
            Long userId,
            UUID publicId
    );

    List<Report> findByDate(LocalDate date);

    List<Report> findByDateAndUserId(LocalDate date, Long userId);

    List<Report> findByUserId(Long userId);

    @Query("""
        SELECT new com.group.save.dto.UserReportCountDto(
            r.user.id,
            r.user.publicId,
            r.user.profile.lastName,
            r.user.profile.firstName,
            COUNT(r)
        )
        FROM Report r
        GROUP BY
            r.user.id,
            r.user.publicId,
            r.user.profile.lastName,
            r.user.profile.firstName
        """)
    List<UserReportCountDto> findReportsGroupedByUser();
}