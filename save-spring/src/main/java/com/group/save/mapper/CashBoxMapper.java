package com.group.save.mapper;

import com.group.save.dto.CashBoxRequestDto;
import com.group.save.dto.CashBoxResponseDto;
import com.group.save.entity.CashBox;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class CashBoxMapper {

    public CashBox toEntity(CashBoxRequestDto dto, User user) {

        CashBox expense = new CashBox();

        expense.setCashBoxType(dto.getCashBoxType());
        expense.setAmount(dto.getAmount());
        expense.setCashBoxNature(dto.getCashBoxNature());
        expense.setComment(dto.getComment());
        expense.setUser(user);

        return  expense;

    }

    public CashBoxResponseDto toDto(CashBox expense){

        CashBoxResponseDto dto = new CashBoxResponseDto();

        dto.setId(expense.getId());
        dto.setPublicId(expense.getPublicId());
        dto.setCashBoxType(expense.getCashBoxType().name());
        dto.setAmount(expense.getAmount());
        dto.setCashBoxNature(expense.getCashBoxNature().name());
        dto.setComment(expense.getComment());
        dto.setCreatedAt(expense.getCreatedAt());
        dto.setUserId(expense.getUser().getId());
        dto.setUserName(expense.getUser().getProfile().getLastName()
                +" "+expense.getUser().getProfile().getFirstName());

        return dto;
    }
}
