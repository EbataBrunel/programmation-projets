package com.group.save.services;

import com.group.save.entity.Deposit;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public record DepositSnapshot(
        Long id,
        UUID publicId,
        BigDecimal amount,
        Long cardId,
        Long ownerUserId
) {
    public static DepositSnapshot from(Deposit deposit) {
        return new DepositSnapshot(
                deposit.getId(),
                deposit.getPublicId(),
                deposit.getAmount(),
                deposit.getCard().getId(),
                deposit.getUser().getId()
        );
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("amount", amount);
        data.put("cardId", cardId);
        data.put("ownerUserId", ownerUserId);
        return data;
    }
}