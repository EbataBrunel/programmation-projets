package com.group.save.repository;

import com.group.save.entity.Chat;
import com.group.save.enums.MessageStatus;
import com.group.save.enums.ReceiverType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    List<Chat> findByCustomerIdOrderBySentAtAsc(Long customerId);

    Optional<Chat> findByPublicId(UUID publicId);

    List<Chat> findByReceiverIdAndReceiverTypeAndAndStatus(
            Long receiverId,
            ReceiverType receiverType,
            MessageStatus status
    );

    long countByReceiverIdAndReceiverTypeAndStatus(
            Long receiverId,
            ReceiverType receiverType,
            MessageStatus status
    );

    long countByCustomerIdAndReceiverIdAndReceiverTypeAndStatus(
            Long customerId,
            Long receiverId,
            ReceiverType receiverType,
            MessageStatus status
    );


    @Query("""
        SELECT c
        FROM Chat c
        WHERE c.customer.advise.id = :advisorId
        ORDER BY c.sentAt DESC
    """)
    List<Chat> findAdvisorMessages(
            @Param("advisorId") Long advisorId
    );

    @Query("""
        SELECT c
        FROM Chat c
        WHERE c.customer.id = :customerId
        ORDER BY c.sentAt ASC
    """)
    List<Chat> findConversation(
            @Param("customerId") Long customerId
    );


}
