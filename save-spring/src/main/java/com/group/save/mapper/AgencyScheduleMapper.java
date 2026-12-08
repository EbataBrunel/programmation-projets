package com.group.save.mapper;

import com.group.save.dto.AgencyScheduleRequestDto;
import com.group.save.dto.AgencyScheduleResponseDto;
import com.group.save.entity.AgencySchedule;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AgencyScheduleMapper {

    public AgencySchedule toEntity(AgencyScheduleRequestDto dto, User user){

        AgencySchedule agencySchedule = new AgencySchedule();

        agencySchedule.setDate(dto.getDate());
        agencySchedule.setStartTime(dto.getStartTime());
        agencySchedule.setEndTime(dto.getEndTime());
        agencySchedule.setUser(user);

        return  agencySchedule;

    }

    public AgencyScheduleResponseDto toDto(AgencySchedule agencySchedule){

        AgencyScheduleResponseDto dto = new AgencyScheduleResponseDto();

        dto.setId(agencySchedule.getId());
        dto.setPublicId(agencySchedule.getPublicId());
        dto.setDate(agencySchedule.getDate());
        dto.setStartTime(agencySchedule.getStartTime());
        dto.setEndTime(agencySchedule.getEndTime());
        dto.setUserId(agencySchedule.getUser().getId());
        dto.setUserLastName(agencySchedule.getUser().getProfile().getLastName());
        dto.setUserFirstName(agencySchedule.getUser().getProfile().getFirstName());

        return  dto;

    }
}
