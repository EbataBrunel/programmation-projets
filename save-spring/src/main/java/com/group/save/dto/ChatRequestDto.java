package com.group.save.dto;

public class ChatRequestDto {

    private Long customerId;

    private String content;

    public ChatRequestDto(){}

    public ChatRequestDto(Long customerId, String content) {
        this.customerId = customerId;
        this.content = content;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
