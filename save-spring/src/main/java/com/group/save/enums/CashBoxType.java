package com.group.save.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum CashBoxType {
    ENTREE,
    SORTIE;

    @JsonCreator
    public static CashBoxType fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("La type de la caisse est obligatoire.");
        }

        return CashBoxType.valueOf(value.toUpperCase());
    }
}
