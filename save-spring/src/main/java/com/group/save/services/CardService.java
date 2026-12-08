package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.AgencySchedule;
import com.group.save.entity.Card;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CardService {
    // CREATE
    CardResponseDto createCard(CardRequestDto dto, Long userId);

    // READ
    List<CardResponseDto> getAllCards();

    // GET
    CardResponseDto getCardByPublicId(UUID publicId);

    // GET
    CardResponseDto getCardById(Long id);

    // GET
    public List<CustomerCountDto> countCardsByCustomer();

    // GET
    List<CardResponseDto> findByCustomerId(Long customerId);

    // GET
    List<CardResponseDto> findByCustomerIdAndIsClosed(
            Long customerId,
            Boolean isClosed
    );

    List<CardResponseDto> getClosedNonWithdrawnCardsByCustomer(Long customerId);

    // GET
    BigDecimal getTotalAmountCustomerClosedCards(Long customerId);

    // GET
    List<CardCountByYearDto> countCardsByYear();

    // GET
    List<CardResponseDto> getCardsByMonth(int year, int month);

    // GET
    List<CardResponseDto> getCardsByYear(int year);

    // GET
    BigDecimal calculateWithdrawnTotal(UUID cardPublicId);

    // GET
    BigDecimal calculateTotalAmount();

    // GET
    BigDecimal calculateTotalWithdrawn();

    // GET
    BigDecimal cardTotal();

    // GET
    BigDecimal calculateAmountCardClosed();

    // GET
    List<ClosedCountDto> countCardByClosed();

    // GET
    List<ClosedCountDto> countCardByFinished();

    // GET
    BigDecimal calculateTotalWithdrawnPassageDateCustomer(Long customerId);

    // GET
    List<CustomerWithdrawalDto> getWithdrawalsByDate(
            LocalDate date
    );

    // GET
    RecipeDto calculateRecipeCardClosed();

    // GET
    List<DailyWithdrawalDto> getDailyWithdrawals();

    // Réinitialiser les dates de  passage
    int resetExpiredPassageDates();

    // GET
    List<CardResponseDto> getCardsByAgencySchedule(UUID schedulePublicId);

    // GET
    BigDecimal totalPassageDate(UUID schedulePublicId);

    // GET
    List<MonthlyCardStatisticsDto> getMonthlyStatistics(int year);

    // UPDATE
    List<CardResponseDto> updatePassageDate(PassageDateRequestDto dto);


    // UPDATE
    CardResponseDto updateCloseCard(UUID publicId);

    // UPDATE
    CardResponseDto updateFinishedCard(UUID publicId);

    // UPDATE
    CardResponseDto updateWithdrawnCard(UUID publicId);

    // UPDATE
    CardResponseDto updateCard(UUID publicId, CardRequestDto dto, Long userId);

    // DELETE
    void deleteCard(UUID publicId);
}
