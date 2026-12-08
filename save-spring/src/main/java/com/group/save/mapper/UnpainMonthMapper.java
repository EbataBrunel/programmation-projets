package com.group.save.mapper;

import com.group.save.dto.UnPaidMonthRequestDto;
import com.group.save.dto.UnpaidMonthResponseDto;
import com.group.save.entity.UnpaidMonth;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UnpainMonthMapper {

    public UnpaidMonth toEntity(UnPaidMonthRequestDto dto, User user, User admin){

        UnpaidMonth unpaidMonth = new UnpaidMonth();

        unpaidMonth.setUser(user);
        unpaidMonth.setMonth(dto.getMonth());
        unpaidMonth.setReason(dto.getReason());
        unpaidMonth.setAdmin(admin);

        return  unpaidMonth;
    }

    public UnpaidMonthResponseDto toDto(UnpaidMonth unpaidMonth){

        UnpaidMonthResponseDto dto = new UnpaidMonthResponseDto();

        dto.setId(unpaidMonth.getId());
        dto.setPublicId(unpaidMonth.getPublicId());
        dto.setUserId(unpaidMonth.getUser().getId());
        dto.setUserFirstName(unpaidMonth.getUser().getProfile().getFirstName());
        dto.setUserLastName(unpaidMonth.getUser().getProfile().getLastName());
        dto.setMonth(unpaidMonth.getMonth());
        dto.setReason(unpaidMonth.getReason());
        dto.setCreatedAt(unpaidMonth.getCreatedAt());
        dto.setAdminId(unpaidMonth.getAdmin().getProfile().getId());
        dto.setAdminFirstName(unpaidMonth.getAdmin().getProfile().getFirstName());
        dto.setAdminLastName(unpaidMonth.getAdmin().getProfile().getLastName());

        return  dto;
    }
}
