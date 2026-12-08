package com.group.save.dto;

public class ClosedCountDto {
    private Boolean closed;
    private Long count;

    public ClosedCountDto(Boolean closed, Long count) {
        this.closed = closed;
        this.count = count;
    }

    public Boolean getClosed() {
        return closed;
    }

    public void setClosed(Boolean closed) {
        this.closed = closed;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
