package com.group.save.mapper;

import com.group.save.dto.ChatRequestDto;
import com.group.save.dto.ChatResponseDto;
import com.group.save.entity.Chat;
import com.group.save.entity.Customer;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {

    public Chat toEntity(ChatRequestDto dto, User user, Customer customer) {
        Chat chat = new Chat();

        chat.setUser(user);
        chat.setCustomer(customer);
        chat.setContent(dto.getContent());

        return  chat;
    }

    public ChatResponseDto toDto(Chat chat){
        ChatResponseDto dto = new ChatResponseDto();

        dto.setId(chat.getId());
        dto.setPublicId(chat.getPublicId());
        dto.setUserId(chat.getUser().getId());
        dto.setUserLastName(chat.getUser().getProfile().getLastName());
        dto.setUserFirstName(chat.getUser().getProfile().getFirstName());
        dto.setCustomerId(chat.getCustomer().getId());
        dto.setCustomerLastName(chat.getCustomer().getLastName());
        dto.setCustomerFirstName(chat.getCustomer().getFirstName());
        dto.setContent(chat.getContent());
        dto.setReceiverId(chat.getReceiverId());
        dto.setReceiverType(dto.getReceiverType());
        dto.setStatus(chat.getStatus());
        dto.setSentAt(chat.getSentAt());

        return dto;

    }
}
