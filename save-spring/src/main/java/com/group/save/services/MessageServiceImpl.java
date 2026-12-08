package com.group.save.services;

import com.group.save.dto.ConversationDto;
import com.group.save.dto.MessageRequestDto;
import com.group.save.dto.MessageResponseDto;
import com.group.save.entity.Message;
import com.group.save.entity.User;
import com.group.save.enums.MessageStatus;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.MessageMapper;
import com.group.save.repository.MessageRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MessageServiceImpl implements MessageService{
    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;
    private final UserRepository userRepository;

    public MessageServiceImpl(MessageRepository messageRepository, MessageMapper messageMapper, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.messageMapper = messageMapper;
        this.userRepository = userRepository;
    }


    @Override
    public MessageResponseDto createMessage(MessageRequestDto dto) {
        if (dto.getSenderId() == null)
            throw new BadRequestException("Expediteur introuvable.");

        if (dto.getReceiverId() == null)
            throw new BadRequestException("Bénéficiaire introuvable.");

        if (dto.getContent() == null || dto.getContent().isBlank())
            throw new BadRequestException("Le contenu est obligatoire.");

        User sender = userRepository.findById(dto.getSenderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expéditaire introuvable"));

        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Béneficiaire introuvable"));

        Message message = messageMapper.toEntity(dto, sender, receiver);

        message.setStatus(MessageStatus.SENT);

        return messageMapper.toDto(
                messageRepository.save(message)
        );
    }

    @Override
    public List<MessageResponseDto> getAllMessages() {
        return messageRepository.findAll()
                .stream()
                .map(messageMapper::toDto)
                .toList();
    }

    @Override
    public MessageResponseDto getMessageByPublicId(UUID publicId) {
        Message event = messageRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Message introvable"));
        return messageMapper.toDto(event);
    }


    @Override
    public List<ConversationDto> getConversations(Long currentUserId) {
        List<Message> messages = messageRepository.findAllConversations(currentUserId);

        Map<Long, Message> lastMessages = new LinkedHashMap<>();

        for (Message message : messages) {

            System.out.println(message +"\n");

            Long otherUserId = message.getSender().getId().equals(currentUserId)
                    ? message.getReceiver().getId()
                    : message.getSender().getId();

            lastMessages.putIfAbsent(otherUserId, message);
        }

        return lastMessages.values()
                .stream()
                .map(message -> {

                    User otherUser =
                            message.getSender().getId().equals(currentUserId)
                                    ? message.getReceiver()
                                    : message.getSender();

                    ConversationDto dto = new ConversationDto();

                    dto.setUserId(otherUser.getId());
                    dto.setUserName(otherUser.getProfile().getFirstName() + " " + otherUser.getProfile().getLastName());
                    dto.setLastMessage(message.getContent());
                    dto.setLastMessageDate(message.getSentAt());
                    dto.setUnreadCount(
                            messageRepository.countBySenderIdAndReceiverIdAndStatus(
                                    otherUser.getId(),
                                    currentUserId,
                                    MessageStatus.SENT
                            )
                    );
                    dto.setUserPhoto(otherUser.getProfile().getPhoto());

                    return dto;
                })
                .toList();
    }

    @Override
    public List<MessageResponseDto> getConversation(Long currentUserId, Long otherUserId) {
        return messageRepository
                .findConversation(currentUserId, otherUserId)
                .stream()
                .map(messageMapper::toDto)
                .toList();
    }

    @Override
    public void markConversationAsRead(Long currentUserId, Long otherUserId) {
        List<Message> messages =
                messageRepository.findConversation(currentUserId, otherUserId);

        messages.stream()
                .filter(m ->
                        m.getReceiver().getId().equals(currentUserId)
                                && m.getStatus()!=MessageStatus.READ
                )
                .forEach(m -> m.setStatus(MessageStatus.READ));

        messageRepository.saveAll(messages);
    }

    @Override
    public long countUnreadMessages(Long currentUserId) {
        return messageRepository.countByReceiverIdAndStatus(
                currentUserId,
                MessageStatus.SENT
        );
    }

    @Override
    public void deleteMessage(UUID publicId) {
        Message message = messageRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException("Message introuvable"));

        messageRepository.delete(message);
    }
}
