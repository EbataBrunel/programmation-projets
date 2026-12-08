package com.group.save.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum CashBoxNature {
    LOYER,
    ELECTRICITE,
    INTERNET,
    TELEPHONE,
    DEPOT,
    RETRAIT,
    AUTRE;

    @JsonCreator
    public static CashBoxNature fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("La nature de la caisse est obligatoire.");
        }

        return CashBoxNature.valueOf(value.trim().toUpperCase());
    }
}
