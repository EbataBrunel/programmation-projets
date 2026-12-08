package com.group.save.controller;

import com.group.save.dto.ChatResponseDto;
import com.group.save.dto.ChatRequestDto;
import com.group.save.dto.ConversationDto;
import com.group.save.enums.ReceiverType;
import com.group.save.services.ChatService;
import com.group.save.services.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chats")
public class ChatRestController {

    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * CLIENT
     *
     * Envoyer un message à son conseiller.
     */
    @PostMapping("/public/customer")
    public ResponseEntity<ChatResponseDto> sendAsCustomer(
            @RequestBody ChatRequestDto dto
    ) {

        ChatResponseDto response = chatService.sendAsCustomer(dto);

        return ResponseEntity.ok(response);
    }

    /**
     * CONSEILLER
     *
     * Envoyer un message à un de ses clients.
     */
    @PostMapping("/advisor")
    public ResponseEntity<ChatResponseDto> sendAsAdvisor(
            @RequestBody ChatRequestDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        ChatResponseDto response = chatService.sendAsAdvisor(dto, user.getUser().getId());

        return ResponseEntity.ok(response);
    }

    /**
     * CLIENT
     */
    @GetMapping("/public/customer/{customerId}")
    public ResponseEntity<List<ChatResponseDto>> customerConversation(
            @PathVariable Long customerId
    ) {

        return ResponseEntity.ok(
                chatService.getCustomerConversation(
                        customerId
                )
        );
    }

    /**
     * CONSEILLER
     */
    @GetMapping("/advisor/{customerId}")
    public ResponseEntity<List<ChatResponseDto>> getAdvisorConversation(
            @PathVariable Long customerId,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(
                chatService.getAdvisorConversation(
                        user.getUser().getId(),
                        customerId
                )
        );
    }
    /**
     * CONSEILLER
     */
    @GetMapping("/advisor/all-conversation")
    public ResponseEntity<List<ConversationDto>> getAllAdvisorConversation(
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(
                chatService.getAllAdvisorConversation(
                        user.getUser().getId()
                )
        );
    }

    /**
     * Marquer comme lus.
     */
    @PatchMapping("/public/customer/read/{receiverId}")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long receiverId
    ) {

        chatService.markConversationAsRead(
                receiverId,
                ReceiverType.CUSTOMER
        );

        return ResponseEntity.noContent().build();
    }

    /**
     * Marquer comme lus.
     */
    @PatchMapping("/advisor/read"
    )
    public ResponseEntity<Void> markChatAsRead(
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();


        chatService.markConversationAsRead(
                user.getUser().getId(),
                ReceiverType.USER
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/public/customer/unread/{receiverId}")
    public ResponseEntity<Long> unread(
            @PathVariable Long receiverId) {

        return ResponseEntity.ok(
                chatService.countUnreadChats(receiverId, ReceiverType.CUSTOMER)
        );
    }

    @GetMapping("/advisor/unread")
    public ResponseEntity<Long> unreadAdvisor(
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(
                chatService.countUnreadChats(
                        user.getUser().getId(),
                        ReceiverType.USER
                )
        );
    }
}