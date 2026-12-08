package com.group.save.dto;

import com.group.save.enums.MessageStatus;
import com.group.save.enums.ReceiverType;

import java.time.LocalDateTime;
import java.util.UUID;

public class ChatResponseDto {

    private Long id;

    private UUID publicId;

    private Long userId;

    private String userLastName;

    private String userFirstName;

    private Long customerId;

    private String customerLastName;

    private String customerFirstName;

    private Long receiverId;

    private ReceiverType receiverType;

    private String content;

    private MessageStatus status;

    private LocalDateTime sentAt;

    public ChatResponseDto(){}

    public ChatResponseDto(Long id, UUID publicId, Long userId, String userLastName, String userFirstName, Long customerId, String customerLastName, String customerFirstName, Long receiverId, ReceiverType receiverType, String content, MessageStatus status, LocalDateTime sentAt) {
        this.id = id;
        this.publicId = publicId;
        this.userId = userId;
        this.userLastName = userLastName;
        this.userFirstName = userFirstName;
        this.customerId = customerId;
        this.customerLastName = customerLastName;
        this.customerFirstName = customerFirstName;
        this.receiverId = receiverId;
        this.receiverType = receiverType;
        this.content = content;
        this.status = status;
        this.sentAt = sentAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserLastName() {
        return userLastName;
    }

    public void setUserLastName(String userLastName) {
        this.userLastName = userLastName;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getUserFirstName() {
        return userFirstName;
    }

    public void setUserFirstName(String userFirstName) {
        this.userFirstName = userFirstName;
    }

    public String getCustomerLastName() {
        return customerLastName;
    }

    public void setCustomerLastName(String customerLastName) {
        this.customerLastName = customerLastName;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getCustomerFirstName() {
        return customerFirstName;
    }

    public void setCustomerFirstName(String customerFirstName) {
        this.customerFirstName = customerFirstName;
    }

    public ReceiverType getReceiverType() {
        return receiverType;
    }

    public void setReceiverType(ReceiverType receiverType) {
        this.receiverType = receiverType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
