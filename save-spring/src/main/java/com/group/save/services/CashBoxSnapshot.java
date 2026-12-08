
package com.group.save.services;

import com.group.save.entity.CashBox;
import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;

import java.math.BigDecimal;
import java.util.UUID;

public record CashBoxSnapshot(
        Long id,
        UUID publicId,
        CashBoxType cashBoxType,
        BigDecimal amount,
        CashBoxNature cashBoxNature,
        String comment,
        Long userId
) {
    public static CashBoxSnapshot from(CashBox cashBox) {
        return new CashBoxSnapshot(
                cashBox.getId(),
                cashBox.getPublicId(),
                cashBox.getCashBoxType(),
                cashBox.getAmount(),
                cashBox.getCashBoxNature(),
                cashBox.getComment(),
                cashBox.getUser() != null
                        ? cashBox.getUser().getId()
                        : null
        );
    }
}
