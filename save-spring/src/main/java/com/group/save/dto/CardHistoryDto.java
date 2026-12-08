package com.group.save.dto;

import java.time.Instant;
import java.util.Map;

public record CardHistoryDto(
        Number revision,
        Instant date,
        String action,
        Map<String, Object> card) {
}
