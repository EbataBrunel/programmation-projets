package com.group.save.services;

import com.group.save.dto.CardHistoryDto;
import com.group.save.entity.Card;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CardHistoryServiceImpl implements  CardHistoryService{

    private final EntityManager entityManager;

    public CardHistoryServiceImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Number> getRevisions(Long cardId) {
        AuditReader reader =
                AuditReaderFactory.get(entityManager);

        return reader.getRevisions(Card.class, cardId);
    }

    @Transactional(readOnly = true)
    @Override
    public Card getCardAtRevision(Long cardId, Number revision) {
        AuditReader reader =
                AuditReaderFactory.get(entityManager);

        return reader.find(Card.class, cardId, revision);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CardHistoryDto> getHistory(Long cardId) {

        AuditReader reader = AuditReaderFactory.get(entityManager);

        List<Number> revisions = reader.getRevisions(Card.class, cardId);

        List<CardHistoryDto> history = new ArrayList<>();

        for (Number revision : revisions) {

            Card card = reader.find(
                    Card.class, cardId, revision
            );

            if (card == null) {
                continue;
            }

            Map<String, Object> values =
                    new LinkedHashMap<>();

            values.put("amount", card.getAmount());
            values.put("authorizedTotal", card.getAuthorizedTotal());
            values.put("amountTotal", card.getAmountTotal());
            values.put("withdrawnTotal", card.getWithdrawnTotal());
            values.put("startDate", card.getStartDate());
            values.put("endDate", card.getEndDate());
            values.put("isClosed", card.getClosed());
            values.put("isFinished", card.getFinished());
            values.put("isWithdrawn", card.getWithdrawn());

            values.put(
                    "customerId",
                    card.getCustomer() != null
                            ? card.getCustomer().getId()
                            : null
            );

            values.put(
                    "userId",
                    card.getUser() != null
                            ? card.getUser().getId()
                            : null
            );

            long timestamp =
                    reader.getRevisionDate(revision).getTime();

            // Déterminer le type de révision.
            List<?> results = reader.createQuery()
                    .forRevisionsOfEntity(
                            Card.class, false, true
                    )
                    .add(org.hibernate.envers.query
                            .AuditEntity.id().eq(cardId))
                    .add(org.hibernate.envers.query
                            .AuditEntity.revisionNumber()
                            .eq(revision))
                    .getResultList();

            String action = "UNKNOWN";

            if (!results.isEmpty()) {
                Object[] row = (Object[]) results.get(0);
                RevisionType type = (RevisionType) row[2];

                action = switch (type) {
                    case ADD -> "CREATE";
                    case MOD -> "UPDATE";
                    case DEL -> "DELETE";
                };
            }

            history.add(new CardHistoryDto(
                    revision,
                    Instant.ofEpochMilli(timestamp),
                    action,
                    values
            ));
        }

        // Plus récent en premier.
        java.util.Collections.reverse(history);

        return history;
    }

    @Transactional(readOnly = true)
    @Override
    public List<CardHistoryDto> getAllHistory() {

        AuditReader reader = AuditReaderFactory.get(entityManager);

        List<?> results = reader.createQuery()
                .forRevisionsOfEntity(Card.class, false, true)
                .addOrder(
                        org.hibernate.envers.query.AuditEntity
                                .revisionNumber().desc()
                )
                .getResultList();

        List<CardHistoryDto> history = new ArrayList<>();

        for (Object result : results) {

            Object[] row = (Object[]) result;

            Card card = (Card) row[0];
            org.hibernate.envers.DefaultRevisionEntity revisionEntity =
                    (org.hibernate.envers.DefaultRevisionEntity) row[1];

            RevisionType revisionType = (RevisionType) row[2];

            Number revision = revisionEntity.getId();

            String action = switch (revisionType) {
                case ADD -> "CREATE";
                case MOD -> "UPDATE";
                case DEL -> "DELETE";
            };

            Map<String, Object> values = new LinkedHashMap<>();

            // L'identifiant de la carte reste utile pour l'historique global.
            values.put("cardId", card != null ? card.getId() : null);

            if (card != null) {
                values.put("amount", card.getAmount());
                values.put("authorizedTotal", card.getAuthorizedTotal());
                values.put("amountTotal", card.getAmountTotal());
                values.put("withdrawnTotal", card.getWithdrawnTotal());
                values.put("startDate", card.getStartDate());
                values.put("endDate", card.getEndDate());
                values.put("isClosed", card.getClosed());
                values.put("isFinished", card.getFinished());
                values.put("isWithdrawn", card.getWithdrawn());

                values.put(
                        "customerId",
                        card.getCustomer() != null
                                ? card.getCustomer().getId()
                                : null
                );

                values.put(
                        "userId",
                        card.getUser() != null
                                ? card.getUser().getId()
                                : null
                );
            }

            long timestamp = reader.getRevisionDate(revision).getTime();

            history.add(new CardHistoryDto(
                    revision,
                    Instant.ofEpochMilli(timestamp),
                    action,
                    values
            ));
        }

        return history;
    }
}
