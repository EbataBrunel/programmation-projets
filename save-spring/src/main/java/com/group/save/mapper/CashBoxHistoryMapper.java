
package com.group.save.mapper;

import com.group.save.dto.CashBoxHistoryResponseDto;
import com.group.save.entity.CashBoxHistory;
import org.springframework.stereotype.Component;

@Component
public class CashBoxHistoryMapper {

    public CashBoxHistoryResponseDto toDto(CashBoxHistory history, String userNameBefore, String userNameAfter) {
        CashBoxHistoryResponseDto dto =
                new CashBoxHistoryResponseDto();

        dto.setId(history.getId());
        dto.setCashBoxId(history.getCashBoxId());
        dto.setCashBoxPublicId(history.getCashBoxPublicId());
        dto.setOperation(history.getOperation());

        dto.setCashBoxTypeBefore(history.getCashBoxTypeBefore());
        dto.setCashBoxTypeAfter(history.getCashBoxTypeAfter());

        dto.setAmountBefore(history.getAmountBefore());
        dto.setAmountAfter(history.getAmountAfter());

        dto.setCashBoxNatureBefore(history.getCashBoxNatureBefore());
        dto.setCashBoxNatureAfter(history.getCashBoxNatureAfter());

        dto.setCommentBefore(history.getCommentBefore());
        dto.setCommentAfter(history.getCommentAfter());

        dto.setUserIdBefore(history.getUserIdBefore());
        dto.setUserIdAfter(history.getUserIdAfter());

        dto.setUserNameBefore(userNameBefore);
        dto.setUserNameAfter(userNameAfter);

        dto.setChangedAt(history.getChangedAt());

        return dto;
    }
}
