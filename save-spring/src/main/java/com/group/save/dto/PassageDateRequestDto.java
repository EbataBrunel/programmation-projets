package com.group.save.dto;

import java.util.List;

public class PassageDateRequestDto {

    private List<Long> cardIds;
    private Long scheduleId;

    public PassageDateRequestDto(List<Long> cardIds, Long scheduleId) {
        this.cardIds = cardIds;
        this.scheduleId = scheduleId;
    }

    public List<Long> getCardIds() {
        return cardIds;
    }

    public void setCardIds(List<Long> cardIds) {
        this.cardIds = cardIds;
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }
}
