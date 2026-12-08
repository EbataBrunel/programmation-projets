package com.group.save.services;

import com.group.save.dto.CardHistoryDto;
import com.group.save.entity.Card;

import java.util.List;

public interface CardHistoryService {

    List<Number> getRevisions(Long cardId);

    Card getCardAtRevision(Long cardId, Number revision);

    List<CardHistoryDto> getHistory(Long cardId);

    List<CardHistoryDto> getAllHistory();
}
