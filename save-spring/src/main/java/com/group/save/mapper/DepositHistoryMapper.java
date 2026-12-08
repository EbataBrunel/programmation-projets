
package com.group.save.mapper;

import com.group.save.dto.DepositHistoryResponseDto;
import com.group.save.entity.DepositHistory;
import org.springframework.stereotype.Component;

@Component
public class DepositHistoryMapper {

    public DepositHistoryResponseDto toDto(
            DepositHistory history,
            String cardNumBefore,
            String cardNumAfter,
            String changedByUserName) {

        DepositHistoryResponseDto dto = new DepositHistoryResponseDto();

        dto.setDepositId(history.getDepositId());
        dto.setDepositPublicId(history.getDepositPublicId());

        dto.setAmountBefore(history.getAmountBefore());
        dto.setAmountAfter(history.getAmountAfter());

        dto.setCardIdBefore(history.getCardIdBefore());
        dto.setCardIdAfter(history.getCardIdAfter());
        dto.setCardNumBefore(cardNumBefore);
        dto.setCardNumAfter(cardNumAfter);

        dto.setOperation(history.getOperation());

        dto.setOwnerUserIdBefore(history.getOwnerUserIdBefore());
        dto.setOwnerUserIdAfter(history.getOwnerUserIdAfter());

        dto.setChangedByUserId(history.getChangedByUserId());
        dto.setChangedAt(history.getChangedAt());

        dto.setChangedByUserName(changedByUserName);

        return dto;
    }
}
