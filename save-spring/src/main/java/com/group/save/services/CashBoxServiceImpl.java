package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.CashBox;
import com.group.save.entity.CashBoxHistory;
import com.group.save.entity.User;
import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.CashBoxHistoryMapper;
import com.group.save.mapper.CashBoxMapper;
import com.group.save.repository.CashBoxHistoryRepository;
import com.group.save.repository.CashBoxRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CashBoxServiceImpl implements CashBoxService {

    private final CashBoxRepository cashBoxRepository;
    private final UserRepository userRepository;
    private final CashBoxMapper cashBoxMapper;
    private final CardService cardService;
    private final CashBoxHistoryRepository cashBoxHistoryRepository;
    private final CashBoxHistoryMapper cashBoxHistoryMapper;

    public CashBoxServiceImpl(CashBoxRepository cashBoxRepository, UserRepository userRepository, CashBoxMapper cashBoxMapper, CardService cardService, CashBoxHistoryRepository cashBoxHistoryRepository, CashBoxHistoryMapper cashBoxHistoryMapper) {
        this.cashBoxRepository = cashBoxRepository;
        this.userRepository = userRepository;
        this.cashBoxMapper = cashBoxMapper;
        this.cardService = cardService;
        this.cashBoxHistoryRepository = cashBoxHistoryRepository;
        this.cashBoxHistoryMapper = cashBoxHistoryMapper;
    }

    @Override
    @Transactional
    public CashBoxResponseDto createCashBox(CashBoxRequestDto dto, Long userId) {

        validateCashBoxRequest(dto, userId);

        User user = findUserById(userId);

        CashBox expense = cashBoxMapper.toEntity(dto, user);
        CashBox savedExpense = cashBoxRepository.save(expense);

        // Capturer le nouvel état
        CashBoxSnapshot after = CashBoxSnapshot.from(savedExpense);

        // Enregistrer l'événement
        saveHistory(
                savedExpense,
                "CREATE",
                null,
                after,
                user.getId()
        );

        return cashBoxMapper.toDto(savedExpense);
    }

    @Override
    public List<CashBoxResponseDto> getAllCashBox() {
        return cashBoxRepository.findAll()
                .stream()
                .map(cashBoxMapper::toDto)
                .toList();
    }

    @Override
    public CashBoxResponseDto getCashBoxByPublicId(UUID publicId) {
        CashBox expense = findCashBoxByPublicId(publicId);
        return cashBoxMapper.toDto(expense);
    }

    @Override
    public List<CashBoxResponseDto> getCashBoxesByNature(CashBoxNature cashBoxNature) {
        return cashBoxRepository.findByCashBoxNature(cashBoxNature)
                .stream()
                .map(cashBoxMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CashBoxResponseDto updateCashBox(UUID publicId, CashBoxRequestDto dto, Long userId) {
        validateCashBoxRequest(dto, userId);

        User user = findUserById(userId);
        CashBox expense = findCashBoxByPublicId(publicId);

        // Capturer l'état précédent
        CashBoxSnapshot before = CashBoxSnapshot.from(expense);

        /*
         * Mise à jour de la dépense.
         */
        expense.setCashBoxType(dto.getCashBoxType());
        expense.setAmount(dto.getAmount());
        expense.setCashBoxNature(dto.getCashBoxNature());
        expense.setComment(dto.getComment().trim());
        expense.setUser(user);

        CashBox savedExpense = cashBoxRepository.save(expense);

        // Capturer le nouvel état
        CashBoxSnapshot after = CashBoxSnapshot.from(savedExpense);

        // Enregistrer l'événement
        saveHistory(
                savedExpense,
                "UPDATE",
                before,
                after,
                user.getId()
        );

        return cashBoxMapper.toDto(savedExpense);
    }

    @Override
    public BigDecimal cashBoxTotalByType(CashBoxType cashBoxType) {
        return cashBoxRepository.sumCashBoxByType(cashBoxType);
    }

    @Override
    public BigDecimal cashBoxTotalByTypeAutre(CashBoxType cashBoxType) {
        return cashBoxRepository.sumCashBoxByTypeAutre(cashBoxType);
    }

    @Override
    public BigDecimal cashBoxTotal() {
        // Total des entrées
        BigDecimal totalGetIn = cashBoxTotalByType(CashBoxType.ENTREE);
        // Total des sorties
        BigDecimal totalGetOut = cashBoxTotalByType(CashBoxType.SORTIE);
        return totalGetIn.subtract(totalGetOut);
    }

    @Override
    public BigDecimal cashBoxTotalByNature(CashBoxNature cashBoxNature) {
        return cashBoxRepository.sumCashBoxByNature(cashBoxNature);
    }

    @Override
    public BigDecimal registerNetTotal() {
        // Total des cartes
        BigDecimal cardTotal = cardService.cardTotal();
        // Total de la caisse
        BigDecimal cashBoxTotal = cashBoxTotal();
        return cardTotal.add(cashBoxTotal);
    }

    @Override
    public BigDecimal totalBank() {
        // Total des dépots
        BigDecimal totalDeposit = cashBoxTotalByNature(CashBoxNature.DEPOT);
        // Total des  retraits
        BigDecimal totalWithdrawal = cashBoxTotalByNature(CashBoxNature.RETRAIT);
        return totalDeposit.subtract(totalWithdrawal);
    }

    @Override
    public List<CashBoxTypeCountDto> getCountCashBoxType() {
        return cashBoxRepository.countCashBoxByType();
    }

    @Override
    public List<CashBoxNatureCountDto> getCountCashBoxNature(CashBoxType cashBoxType) {
        return cashBoxRepository.countCashBoxByNature(cashBoxType);
    }

    @Override
    public RecipeCashBoxDto calculateRecipeCashBox() {

        BigDecimal cashBoxTotalByLoyer = cashBoxTotalByNature(CashBoxNature.LOYER);
        BigDecimal cashBoxTotalByElectricity = cashBoxTotalByNature(CashBoxNature.ELECTRICITE);
        BigDecimal cashBoxTotalByNetwork = cashBoxTotalByNature(CashBoxNature.INTERNET);
        BigDecimal cashBoxTotalByPhone = cashBoxTotalByNature(CashBoxNature.TELEPHONE);
        BigDecimal cashBoxTotalByTypeAutreEntree = cashBoxTotalByTypeAutre(CashBoxType.ENTREE);
        BigDecimal cashBoxTotalByTypeAutreSortie = cashBoxTotalByTypeAutre(CashBoxType.SORTIE);
        BigDecimal cashBoxTotalByTypeEntree = cashBoxTotalByType(CashBoxType.ENTREE);
        BigDecimal cashBoxTotalByTypeSortie = cashBoxTotalByType(CashBoxType.SORTIE);

        BigDecimal cashBoxTotal = cashBoxTotalByTypeEntree.subtract(cashBoxTotalByTypeSortie);

        // Total des dépots
        BigDecimal totalDeposit = cashBoxTotalByNature(CashBoxNature.DEPOT);
        // Total des  retraits
        BigDecimal totalWithdrawal = cashBoxTotalByNature(CashBoxNature.RETRAIT);
       BigDecimal totalBank = totalDeposit.subtract(totalWithdrawal);

        return new RecipeCashBoxDto(
                cashBoxTotalByLoyer,
                cashBoxTotalByElectricity,
                cashBoxTotalByPhone,
                cashBoxTotalByNetwork,
                cashBoxTotalByTypeAutreEntree,
                cashBoxTotalByTypeAutreSortie,
                cashBoxTotalByTypeEntree,
                cashBoxTotalByTypeSortie,
                cashBoxTotal,
                totalDeposit,
                totalWithdrawal,
                totalBank
        );
    }

    @Override
    public void deleteCashBox(UUID publicId) {
        CashBox expense = findCashBoxByPublicId(publicId);

        CashBoxSnapshot before = CashBoxSnapshot.from(expense);

        saveHistory(
                expense,
                "DELETE",
                before,
                null,
                expense.getId()
        );

        cashBoxRepository.delete(expense);
    }


    @Override
    public void saveHistory(
            CashBox cashBox,
            String operation,
            CashBoxSnapshot before,
            CashBoxSnapshot after,
            Long actorUserId
    ) {
        CashBoxHistory history = new CashBoxHistory();

        history.setCashBoxId(cashBox.getId());
        history.setCashBoxPublicId(cashBox.getPublicId());
        history.setOperation(operation);

        if (before != null) {
            history.setCashBoxTypeBefore(before.cashBoxType());
            history.setAmountBefore(before.amount());
            history.setCashBoxNatureBefore(before.cashBoxNature());
            history.setCommentBefore(before.comment());
            history.setUserIdBefore(before.userId());
        }

        if (after != null) {
            history.setCashBoxTypeAfter(after.cashBoxType());
            history.setAmountAfter(after.amount());
            history.setCashBoxNatureAfter(after.cashBoxNature());
            history.setCommentAfter(after.comment());
            history.setUserIdAfter(after.userId());
        }

        history.setChangedAt(LocalDateTime.now());

        cashBoxHistoryRepository.save(history);
    }

    @Override
    public List<CashBoxHistoryResponseDto> getHistory(UUID publicId) {

        return cashBoxHistoryRepository
                .findByCashBoxPublicIdOrderByChangedAtDesc(publicId)
                .stream()
                .map(cashbox -> cashBoxHistoryMapper.toDto(
                        cashbox,
                        getUserName(cashbox.getUserIdBefore()),
                        getUserName(cashbox.getUserIdAfter())
                ))
                .toList();
    }

    @Override
    public List<CashBoxHistoryResponseDto> getAllHistory() {
        return cashBoxHistoryRepository
                .findAll()
                .stream()
                .map(cashbox -> cashBoxHistoryMapper.toDto(
                        cashbox,
                        getUserName(cashbox.getUserIdBefore()),
                        getUserName(cashbox.getUserIdAfter())
                ))
                .toList();
    }


    // ============================================================
    // Validation
    // ============================================================

    private void validateCashBoxRequest(CashBoxRequestDto dto, Long userId) {
        if (dto == null) {
            throw new BadRequestException(
                    "Les données du dépôt sont obligatoires."
            );
        }

        if(dto.getCashBoxType().equals(CashBoxType.ENTREE)){
            if(!dto.getCashBoxNature().equals(CashBoxNature.DEPOT) && !dto.getCashBoxNature().equals(CashBoxNature.AUTRE)){
                throw new BadRequestException(
                        "Incompatibilité entre le type et la nature de la caisse."
                );
            }
        }

        if(dto.getCashBoxType().equals(CashBoxType.SORTIE)){
            if(!dto.getCashBoxNature().equals(CashBoxNature.LOYER)
                    && !dto.getCashBoxNature().equals(CashBoxNature.AUTRE)
                    && !dto.getCashBoxNature().equals(CashBoxNature.ELECTRICITE)
                    && !dto.getCashBoxNature().equals(CashBoxNature.INTERNET)
                    && !dto.getCashBoxNature().equals(CashBoxNature.TELEPHONE)
                    && !dto.getCashBoxNature().equals(CashBoxNature.RETRAIT)){
                throw new BadRequestException(
                        "Incompatibilité entre le type et la nature de la caisse."
                );
            }
        }

        if (dto.getCashBoxType() == null){
            throw new BadRequestException(
                    "Le type de caisse est obligatoire."
            );
        }

        if (dto.getCashBoxNature().equals(CashBoxNature.AUTRE)
            || dto.getCashBoxNature().equals(CashBoxNature.DEPOT)
                || dto.getCashBoxNature().equals(CashBoxNature.RETRAIT)
        ){
            if (dto.getComment() == null || dto.getComment().isEmpty()){
                throw new BadRequestException(
                        "Le commentaire est obligatoire pour la caisse de nature Dépot, Retrait ou Autre."
                );
            }
        }


        if (dto.getAmount() == null) {
            throw new BadRequestException(
                    "Le montant du dépôt est obligatoire."
            );
        }

        if (dto.getCashBoxNature() == null){
            throw new BadRequestException(
                    "La nature de caisse est obligatoire."
            );
        }

        if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Le montant du dépôt doit être supérieur à zéro."
            );
        }

        if (userId == null) {
            throw new BadRequestException(
                    "L'utilisateur est obligatoire."
            );
        }
    }

    // ============================================================
    // Recherche des entités
    // ============================================================

    private User findUserById(Long userId) {
        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant de l'utilisateur est obligatoire."
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable"
                        )
                );
    }

    private CashBox findCashBoxByPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant de la dépense est obligatoire."
            );
        }

        return cashBoxRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Dépense introuvable"
                        )
                );
    }


    private String getUserName(Long userId) {

        if (userId == null
                || findUserById(userId).getProfile() == null) {
            return "";
        }

        return findUserById(userId).getProfile().getLastName()
                + " "
                + findUserById(userId).getProfile().getFirstName();
    }
}
