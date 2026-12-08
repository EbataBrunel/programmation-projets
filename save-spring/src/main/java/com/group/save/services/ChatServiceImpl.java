package com.group.save.services;

import com.group.save.dto.ChatRequestDto;
import com.group.save.dto.ChatResponseDto;
import com.group.save.dto.ConversationDto;
import com.group.save.entity.Chat;
import com.group.save.entity.Customer;
import com.group.save.entity.User;
import com.group.save.enums.MessageStatus;
import com.group.save.enums.ReceiverType;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.ChatMapper;
import com.group.save.repository.ChatRepository;
import com.group.save.repository.CustomerRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChatServiceImpl implements ChatService{
    private final ChatRepository chatRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final ChatMapper chatMapper;

    public ChatServiceImpl(
            ChatRepository chatRepository,
            CustomerRepository customerRepository,
            UserRepository userRepository, ChatMapper chatMapper
    ) {
        this.chatRepository = chatRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.chatMapper = chatMapper;
    }

    /**
     * Envoyer un message en tant que client.
     */
    @Override
    public ChatResponseDto sendAsCustomer(ChatRequestDto dto){

        Customer customer = findCustomerById(dto.getCustomerId());

        /*
         * Recuperer que le conseiller
         */

        User advisor = customer.getAdvise();

        if (advisor == null) {
            throw new IllegalStateException(
                    "Ce client n'a pas de conseiller"
            );
        }

        Chat chat = new Chat();

        // Le sender est le User du customer
        chat.setUser(customer.getUser());

        chat.setCustomer(customer);

        // Le destinataire est le conseiller
        chat.setReceiverId(advisor.getId());

        chat.setContent(dto.getContent().trim());

        // Important : nouveau message = SENT
        chat.setStatus(MessageStatus.SENT);
        // RecieverType du conseiller
        chat.setReceiverType(ReceiverType.USER);

        Chat saved = chatRepository.save(chat);

        return chatMapper.toDto(saved);
    }

    /**
     * Envoyer un message en tant que conseiller.
     */
    @Override
    public ChatResponseDto sendAsAdvisor(ChatRequestDto dto, Long advisorId) {

        User advisor = findUserById(advisorId);
        /*
         * Vérifie que le client appartient bien
         * au conseiller connecté.
         */
        Customer customer = customerRepository
                .findByIdAndAdviseId(dto.getCustomerId(), advisor.getId())
                .orElseThrow(() ->
                        new SecurityException(
                                "Ce client ne vous appartient pas"
                        )
                );

        Chat chat = new Chat();

        // Le conseiller est l'expéditeur
        chat.setUser(advisor);

        chat.setCustomer(customer);

        // Le client est le destinataire
        chat.setReceiverId(customer.getId());

        chat.setContent(dto.getContent());

        chat.setStatus(MessageStatus.SENT);
        // RecieverType du client
        chat.setReceiverType(ReceiverType.CUSTOMER);

        Chat saved = chatRepository.save(chat);

        return chatMapper.toDto(saved);
    }

    /**
     * Conversation du client avec son conseiller.
     */
    @Transactional(readOnly = true)
    @Override
    public List<ChatResponseDto> getCustomerConversation(
            Long customerId
    ) {

        Customer customer = findCustomerById(customerId);

        return chatRepository
                .findConversation(customer.getId())
                .stream()
                .map(chatMapper::toDto)
                .toList();
    }

    @Override
    public List<ConversationDto> getAllAdvisorConversation(Long advisorId) {

        List <Chat> chats = chatRepository.findAdvisorMessages(advisorId);

        Map<Long, Chat> lastChats = new LinkedHashMap<>();

        for (Chat chat : chats) {

            System.out.println(chat +"\n");

            lastChats.putIfAbsent(chat.getCustomer().getId(), chat);
        }

        return lastChats.values()
                .stream()
                .map(chat -> {

                    Customer customer = chat.getCustomer();

                    ConversationDto dto = new ConversationDto();

                    dto.setUserId(customer.getId());
                    dto.setUserName(customer.getFirstName() + " " + customer.getLastName());
                    dto.setLastMessage(chat.getContent());
                    dto.setLastMessageDate(chat.getSentAt());
                    dto.setUnreadCount(
                            chatRepository.countByCustomerIdAndReceiverIdAndReceiverTypeAndStatus(
                                    customer.getId(),
                                    advisorId,
                                    ReceiverType.USER,
                                    MessageStatus.SENT
                            )
                    );
                    dto.setUserPhoto(customer.getPhoto());

                    return dto;
                })
                .toList();
    }

    /**
     * Conversation conseiller/client.
     */
    @Transactional(readOnly = true)
    @Override
    public List<ChatResponseDto> getAdvisorConversation(
            Long advisorId,
            Long customerId
    ) {

        customerRepository
                .findByIdAndAdviseId(customerId, advisorId)
                .orElseThrow(() ->
                        new SecurityException(
                                "Ce client ne vous appartient pas"
                        )
                );

        return chatRepository
                .findConversation(customerId)
                .stream()
                .map(chatMapper::toDto)
                .toList();
    }

    /**
     * Marquer les messages reçus comme READ.
     */
    @Override
    public void markConversationAsRead(
            Long receiverId,
            ReceiverType receiverType
    ) {

        List<Chat> messages = chatRepository
                .
               findByReceiverIdAndReceiverTypeAndAndStatus(
                        receiverId,
                        receiverType,
                        MessageStatus.SENT
                );

        messages.forEach(message ->
                message.setStatus(MessageStatus.READ)
        );

        chatRepository.saveAll(messages);
    }

    @Override
    public long countUnreadChats(Long receiverId, ReceiverType receiverType) {
        return chatRepository.countByReceiverIdAndReceiverTypeAndStatus(
                receiverId,
                receiverType,
                MessageStatus.SENT
        );
    }

    @Override
    public void deleteChat(UUID publicId) {
        Chat chat = findChatByPublicId(publicId);
        chatRepository.delete(chat);
    }

    private Customer findCustomerById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable."
                        )
                );
    }

    private User findUserById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "L'identifiant du conseiller est obligatoire."
            );
        }

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Conseiller introuvable."
                        )
                );
    }

    private Chat findChatByPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du chat est obligatoire."
            );
        }

        return chatRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chat introuvable."
                        )
                );
    }
}
