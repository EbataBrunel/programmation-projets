package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.AgencySchedule;

import java.util.List;
import java.util.UUID;

public interface AgencyScheduleService {

    // CREATE
    AgencyScheduleResponseDto createAgencySchedule(AgencyScheduleRequestDto dto, Long userId);

    // READ
    List<AgencyScheduleResponseDto> getAllAgencySchedules();

    // GET
    AgencyScheduleResponseDto getAgencyScheduleByPublicId(UUID publicId);

    // GET
    List<AgencyScheduleResponseDto> getSchedulesFromTomorrow();

    // UPDATE
    AgencyScheduleResponseDto updateAgencySchedule(UUID publicId, AgencyScheduleRequestDto dto, Long userId);

    // DELETE
    void deleteAgencySchedule(UUID publicId);
}
