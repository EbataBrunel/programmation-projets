package com.group.save.repository;

import com.group.save.entity.AgencySchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgencyScheduleRepository extends JpaRepository<AgencySchedule, Long> {

    Optional<AgencySchedule> findByPublicId(UUID publicId);

    boolean existsByDateAndStartTimeAndEndTime(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime
    );

    boolean existsByDateAndStartTimeAndEndTimeAndPublicIdNot(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            UUID publicId
    );

    /*
    * Liste des calendriers qui ont une date supérieure ou égale à demain
     */
    List<AgencySchedule> findByDateGreaterThanEqualOrderByDateAscStartTimeAscEndTimeAsc(
            LocalDate date
    );
}
