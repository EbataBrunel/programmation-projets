
package com.group.save.mapper;

import com.group.save.dto.LoanPaymentHistoryResponseDto;
import com.group.save.entity.LoanPaymentHistory;
import org.springframework.stereotype.Component;

@Component
public class LoanPaymentHistoryMapper {

    public LoanPaymentHistoryResponseDto toDto(
            LoanPaymentHistory history,
            String changedByAdminName
            ) {

        if (history == null) {
            return null;
        }

        return new LoanPaymentHistoryResponseDto(
                history.getId(),
                history.getLoanPaymentPublicId(),
                history.getOperation(),
                history.getLoanRequestIdBefore(),
                history.getLoanRequestIdAfter(),
                history.getAmountBefore(),
                history.getAmountAfter(),
                history.getMonthBefore(),
                history.getMonthAfter(),
                history.getCommentBefore(),
                history.getCommentAfter(),
                history.getPaymentDateBefore(),
                history.getPaymentDateAfter(),
                history.getAdminIdBefore(),
                history.getAdminIdAfter(),
                history.getChangedByAdminId(),
                changedByAdminName,
                history.getChangedAt()
        );
    }
}
