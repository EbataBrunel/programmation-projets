package com.group.save.services;

import com.group.save.dto.ChatRequestDto;
import com.group.save.dto.ChatResponseDto;
import com.group.save.dto.ConversationDto;
import com.group.save.enums.ReceiverType;

import java.util.List;
import java.util.UUID;

public interface ChatService {

    ChatResponseDto sendAsCustomer(ChatRequestDto dto);

    public ChatResponseDto sendAsAdvisor(ChatRequestDto dto, Long advisorId);

    List<ChatResponseDto> getCustomerConversation(
            Long customerId
    );

    List<ConversationDto> getAllAdvisorConversation(
            Long advisorId
    );

    public List<ChatResponseDto> getAdvisorConversation(
            Long advisorId,
            Long customerId
    );

    void markConversationAsRead(
            Long receiverId,
            ReceiverType receiverType
    );

    // GET
    public long countUnreadChats(Long receiverId, ReceiverType receiverType);

    // DELETE
    void deleteChat(UUID publicId);
}
