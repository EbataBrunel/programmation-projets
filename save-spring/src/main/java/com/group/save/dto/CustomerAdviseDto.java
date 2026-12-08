package com.group.save.dto;

public class CustomerAdviseDto {

    private Long adviseId;

    public CustomerAdviseDto(){}

    public CustomerAdviseDto(Long adviseId) {
        this.adviseId = adviseId;
    }

    public Long getAdviseId() {
        return adviseId;
    }

    public void setAdviseId(Long adviseId) {
        this.adviseId = adviseId;
    }
}
