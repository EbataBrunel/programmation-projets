package com.group.save.controller;


import com.group.save.dto.*;
import com.group.save.services.CardHistoryService;
import com.group.save.services.CardService;
import com.group.save.services.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cards")
public class CardRestController {

    private final CardService cardService;
    private final CardHistoryService cardHistoryService;

    public CardRestController(CardService cardService, CardHistoryService cardHistoryService) {
        this.cardService = cardService;
        this.cardHistoryService = cardHistoryService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<CardResponseDto> create(
            @RequestBody CardRequestDto dto,
            Authentication authentication
    ){
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(cardService.createCard(dto, user.getUser().getId()));
    }

    // Récupérer toutes les cartes
    @GetMapping
    public ResponseEntity<List<CardResponseDto>> getAll() {

        return ResponseEntity.ok(cardService.getAllCards());
    }

    // Récupérer une carte par publicId
    @GetMapping("/{publicId}")
    public ResponseEntity<CardResponseDto> getOne(
            @PathVariable UUID publicId
            ) {
        return ResponseEntity.ok(cardService.getCardByPublicId(publicId));
    }

    // Récupérer une carte par id
    @GetMapping("/id/{id}")
    public ResponseEntity<CardResponseDto> getCardById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cardService.getCardById(id));
    }

    @GetMapping("/public/customer/closed-no-withdrawn/{customerId}")
    public ResponseEntity<List<CardResponseDto>> getClosedNonWithdrawnCardsByCustomer(
            @PathVariable Long customerId
    ) {
        List<CardResponseDto> cards =
                cardService.getClosedNonWithdrawnCardsByCustomer(customerId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/count/card")
    public ResponseEntity<List<CustomerCountDto>> getCountCardsByCustomer() {
        return ResponseEntity.ok(cardService.countCardsByCustomer());
    }

    @GetMapping("/public/customer-closed/{customerId}")
    public ResponseEntity<List<CardResponseDto>> getCustomerCardsByIsClosed(
            @PathVariable Long customerId,
            @RequestParam Boolean isClosed
    ) {
        List<CardResponseDto> cards = cardService.findByCustomerIdAndIsClosed(customerId, isClosed);
        return ResponseEntity.ok(cards); }

    @GetMapping("/public/customer-cards/closed/total/{customerId}")
    public ResponseEntity<BigDecimal> getTotalAmountCustomerClosedCards(
            @PathVariable Long customerId
    ) {
        BigDecimal total =
                cardService.getTotalAmountCustomerClosedCards(customerId);

        return ResponseEntity.ok(total);
    }

    @GetMapping("/public/customer/{customerId}")
    public ResponseEntity<List<CardResponseDto>> findCardsByCustomerIdPublic(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                cardService.findByCustomerId(customerId)
        );
    }

    @GetMapping("customer/{customerId}")
    public ResponseEntity<List<CardResponseDto>> findCardsByCustomerId(
            @PathVariable Long customerId
    ) {

        return ResponseEntity.ok(cardService.findByCustomerId(customerId));
    }

    // Modifier une carte
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN', 'CUSTOMER')")
    @PatchMapping("/update-closed/{publicId}")
    public ResponseEntity<?> updateClosedCard(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(cardService.updateCloseCard(publicId));
    }

    // Modifier une carte
    @PatchMapping("/public/update-closed/{publicId}")
    public ResponseEntity<?> updateClosedCardCustomer(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(cardService.updateCloseCard(publicId));
    }

    // Modifier une carte
    @PatchMapping("/update-finished/{publicId}")
    public ResponseEntity<?> updateFinishedCard(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(cardService.updateFinishedCard(publicId));
    }

    // Modifier une carte
    @PatchMapping("/public/update-withdrawn/{publicId}")
    public ResponseEntity<?> updateWithdrawnCard(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(cardService.updateWithdrawnCard(publicId));
    }

    @PutMapping("/public/passage-date")
    public ResponseEntity<List<CardResponseDto>> updatePassageDate(
            @RequestBody PassageDateRequestDto dto
    ) {
        List<CardResponseDto> cards =
                cardService.updatePassageDate(dto);

        return ResponseEntity.ok(cards);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    // Modifier une carte
    @PatchMapping("/{publicId}")
    public ResponseEntity<CardResponseDto> update(
            @PathVariable UUID publicId,
            @RequestBody CardRequestDto dto,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(cardService.updateCard(publicId, dto, user.getUser().getId()));
    }

    @GetMapping("/withdrawn-total/{publicId}")
    public BigDecimal withdrawnTotal(
            @PathVariable UUID publicId
    ) {
        return cardService.calculateWithdrawnTotal(publicId);
    }

    @GetMapping("/statistics/by-year")
    public ResponseEntity<List<CardCountByYearDto>> countCardsByYear() {
        return ResponseEntity.ok(
                cardService.countCardsByYear()
        );
    }

    @GetMapping("/month")
    public ResponseEntity<List<CardResponseDto>> getCardsByMonth(
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(
                cardService.getCardsByMonth(year, month)
        );
    }

    @GetMapping("/year")
    public ResponseEntity<List<CardResponseDto>> getCardsByYear(
            @RequestParam int year
    ) {
        return ResponseEntity.ok(
                cardService.getCardsByYear(year)
        );
    }

    @GetMapping("/stat/amount-total")
    public ResponseEntity<BigDecimal> getTotalAmount() {
        return ResponseEntity.ok(
                cardService.calculateTotalAmount()
        );
    }

    @GetMapping("/stat/withdrawn-total")
    public ResponseEntity<BigDecimal> getTotalWithdrawn() {
        return ResponseEntity.ok(
                cardService.calculateTotalWithdrawn()
        );
    }

    @GetMapping("/stat/card-total")
    public ResponseEntity<BigDecimal> getCardTotal() {
        return ResponseEntity.ok(
                cardService.cardTotal()
        );
    }

    @GetMapping("/count-by-closed")
    public ResponseEntity<List<ClosedCountDto>> countCardsByClosed() {
        return ResponseEntity.ok(
                cardService.countCardByClosed()
        );
    }

    @GetMapping("/count-by-finished")
    public ResponseEntity<List<ClosedCountDto>> countCardsByFinished() {
        return ResponseEntity.ok(
                cardService.countCardByFinished()
        );
    }

    /*
    * Total des montant en cours
    */
    @GetMapping("/total-amount-closed")
    public ResponseEntity<BigDecimal> getAmountTotalCardClosed(){
        return ResponseEntity.ok(
                cardService.calculateAmountCardClosed());
    }

    @GetMapping("/recipe-by-closed")
    public ResponseEntity<RecipeDto> getRecipeByClosed() {
        return ResponseEntity.ok(
                cardService.calculateRecipeCardClosed()
        );
    }

    @GetMapping("/public/total-to-withdraw/{customerId}")
    public ResponseEntity<BigDecimal> getTotalAmountToWithdraw(
            @PathVariable Long customerId
    ) {
        BigDecimal total = cardService.calculateTotalWithdrawnPassageDateCustomer(customerId);

        return ResponseEntity.ok(total);
    }

    @GetMapping("/daily-withdrawals")
    public ResponseEntity<List<DailyWithdrawalDto>> getDailyWithdrawals() {
        return ResponseEntity.ok(
                cardService.getDailyWithdrawals()
        );
    }

    @GetMapping("/withdrawals-by-date")
    public ResponseEntity<List<CustomerWithdrawalDto>>
    getWithdrawalsByDate(
            @RequestParam LocalDate date
    ) {

        return ResponseEntity.ok(
                cardService.getWithdrawalsByDate(date)
        );
    }

    @GetMapping("/agency-schedule/{publicId}")
    public ResponseEntity<List<CardResponseDto>> getCardsByAgencySchedule(
            @PathVariable UUID publicId ) {
        return ResponseEntity.ok( cardService.getCardsByAgencySchedule(publicId) );
    }

    @GetMapping("/agency-schedule/total/{publicId}")
    public ResponseEntity<BigDecimal> getTotalPassageDate(
            @PathVariable UUID publicId ) {
        return ResponseEntity.ok( cardService.totalPassageDate(publicId) );
    }

    @GetMapping("/monthly-statistics/{year}")
    public List<MonthlyCardStatisticsDto> getMonthlyStatistics(
            @PathVariable int year) {
        return cardService.getMonthlyStatistics(year);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    // Supprimer une carte
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {
        cardService.deleteCard(publicId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/{cardId}/history")
    public List<CardHistoryDto> getCardHistory(
            @PathVariable Long cardId) {

        return cardHistoryService.getHistory(cardId);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/history")
    public ResponseEntity<List<CardHistoryDto>> getAllHistory() {
        return ResponseEntity.ok(cardHistoryService.getAllHistory());
    }
}
