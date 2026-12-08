package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.Card;
import com.group.save.entity.Deposit;
import com.group.save.entity.DepositHistory;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.CardMapper;
import com.group.save.mapper.DepositHistoryMapper;
import com.group.save.mapper.DepositMapper;
import com.group.save.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DepositServiceImpl implements DepositService {

    private final DepositRepository depositRepository;
    private final DepositMapper depositMapper;
    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private final CardService cardService;
    private final CardMapper cardMapper;
    private final DepositPdfService pdfService;
    private final DepositHistoryRepository depositHistoryRepository;
    private final DepositHistoryMapper depositHistoryMapper;
    private final CustomerRepository customerRepository;

    public DepositServiceImpl(
            DepositRepository depositRepository,
            DepositMapper depositMapper,
            UserRepository userRepository,
            CardRepository cardRepository,
            CardService cardService, CardMapper cardMapper,
            DepositPdfService pdfService, DepositHistoryRepository depositHistoryRepository, DepositHistoryMapper depositHistoryMapper, CustomerRepository customerRepository
    ) {
        this.depositRepository = depositRepository;
        this.depositMapper = depositMapper;
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
        this.cardService = cardService;
        this.cardMapper = cardMapper;
        this.pdfService = pdfService;
        this.depositHistoryRepository = depositHistoryRepository;
        this.depositHistoryMapper = depositHistoryMapper;
        this.customerRepository = customerRepository;
    }

    /**
     * Crée un nouveau dépôt.
     */
    @Override
    @Transactional
    public DepositResponseDto createDeposit(
            DepositRequestDto dto,
            Long userId
    ) {
        validateDepositRequest(dto);

        User user = findUserById(userId);
        Card card = findCardById(dto.getCardId());

        validateCardRequest(card, dto.getAmount());

        validateCardForDeposit(card, dto.getAmount());

        Deposit deposit = depositMapper.toEntity(dto, card, user);
        Deposit savedDeposit = depositRepository.save(deposit);

        refreshCardTotalAndStatus(card);

        // L'identifiant public est maintenant généré par @PrePersist.
        DepositSnapshot after = DepositSnapshot.from(savedDeposit);

        saveHistory(savedDeposit, "CREATE", null, after, user.getId());

        return depositMapper.toDto(savedDeposit);
    }

    /**
     * Retourne tous les dépôts.
     */
    @Override
    public List<DepositResponseDto> getAllDeposits() {
        return depositRepository.findAll()
                .stream()
                .map(depositMapper::toDto)
                .toList();
    }

    /**
     * Recherche un dépôt par son identifiant public.
     */
    @Override
    public DepositResponseDto getDepositByPublicId(UUID publicId) {
        Deposit deposit = findDepositByPublicId(publicId);
        return depositMapper.toDto(deposit);
    }

    /**
     * Compte les dépôts par carte et client.
     */
    @Override
    public List<DepositsByCardCountDto> countDepositsByCardAndCustomer(
            UUID customerPublicId
    ) {
        return depositRepository.countDepositsByCardAndCustomer(customerPublicId)
                .stream()
                .map(this::mapToDepositsByCardCountDto)
                .toList();
    }

    /**
     * Calcule le montant total des dépôts d'une carte.
     */
    @Override
    public BigDecimal calculateCardTotal(Long cardId) {
        return getCardDepositTotal(cardId);
    }

    /**
     * Recalcule le montant total d'une carte.
     */
    @Override
    @Transactional
    public void updateCardAmountTotal(Card card) {
        refreshCardTotalAndStatus(card);
    }

    /**
     * Met à jour un dépôt.
     */
    @Override
    @Transactional
    public DepositResponseDto updateDeposit(
            UUID publicId,
            DepositRequestDto dto,
            Long userId
    ) {
        validateDepositRequest(dto);

        User user = findUserById(userId);
        Card newCard = findCardById(dto.getCardId());
        Deposit deposit = findDepositByPublicId(publicId);

        if (isFirstDeposit(deposit)){
            throw new BadRequestException(
                "Le premier dépot ne peut pas être modifié."
            );
        }

        validateCardRequest(newCard, dto.getAmount());

        Card oldCard = deposit.getCard();

        validateCardForDepositUpdate(
                newCard,
                deposit,
                dto.getAmount()
        );

        /*
         * Mise à jour du dépôt.
         */
        deposit.setAmount(dto.getAmount());
        deposit.setCard(newCard);
        deposit.setUser(user);

        DepositSnapshot before = DepositSnapshot.from(deposit);

        Deposit savedDeposit = depositRepository.save(deposit);

        /*
         * Recalcul de la nouvelle carte.
         */
        refreshCardTotalAndStatus(newCard);

        /*
         * Si le dépôt a changé de carte,
         * il faut également recalculer l'ancienne carte.
         */
        if (!oldCard.getId().equals(newCard.getId())) {
            refreshCardTotalAndStatus(oldCard);
        }

        DepositSnapshot after = DepositSnapshot.from(savedDeposit);

        saveHistory(savedDeposit, "UPDATE", before, after, user.getId());

        return depositMapper.toDto(savedDeposit);
    }

    /**
     * Compte les cartes possédant des dépôts par client.
     */
    @Override
    public List<CustomerDepositsCountDto> countCardByCustomerWithDeposit() {
        return depositRepository.countCardByCustomerWithDeposit()
                .stream()
                .map(this::mapToCustomerDepositsCountDto)
                .toList();
    }

    /**
     * Retourne les dépôts d'une carte.
     */
    @Override
    public List<DepositResponseDto> getDepositsByCard(UUID cardPublicId) {
        Card card = cardRepository.findByPublicId(cardPublicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Carte introuvable")
                );

        return depositRepository.findByCardId(card.getId())
                .stream()
                .map(depositMapper::toDto)
                .toList();
    }

    /**
     * Compte les dépôts par client.
     */
    @Override
    public List<DepositCountByCustomerDTO> countDepositsByCustomer() {
        return depositRepository.countDepositsByCustomer()
                .stream()
                .map(this::mapToDepositCountByCustomerDto)
                .toList();
    }

    @Override
    public List<TableDepositDto> getTableDeposit(UUID cardPublicId) {
        Card card = findCardById(cardPublicId);
        /*
        * Récuperer la liste des dépôts
         */
        List<Deposit> deposits = card.getDeposits();

        String signature = getUserName(card);

        return createTableDepositRows(
                card,
                deposits,
                signature
        );
    }

    @Override
    public void saveHistory(
            Deposit deposit,
            String operation,
            DepositSnapshot before,
            DepositSnapshot after,
            Long actorUserId
    ) {
        DepositHistory history = new DepositHistory();

        history.setDepositId(deposit.getId());
        history.setDepositPublicId(deposit.getPublicId());
        history.setOperation(operation);

        if (before != null) {
            history.setAmountBefore(before.amount());
            history.setCardIdBefore(before.cardId());
            history.setOwnerUserIdBefore(before.ownerUserId());
        }

        if (after != null) {
            history.setAmountAfter(after.amount());
            history.setCardIdAfter(after.cardId());
            history.setOwnerUserIdAfter(after.ownerUserId());
        }

        history.setChangedByUserId(actorUserId);
        history.setChangedAt(LocalDateTime.now());

        depositHistoryRepository.save(history);
    }

    @Override
    public List<DepositHistoryResponseDto> getHistory(UUID publicId) {

        List<DepositHistory> histories =
                depositHistoryRepository
                        .findByDepositPublicIdOrderByChangedAtDesc(publicId);

        return histories.stream()
                .map(history -> depositHistoryMapper.toDto(
                        history,
                        getCardNumber(history.getCardIdBefore()),
                        getCardNumber(history.getCardIdAfter()),
                        getUserNameById(history.getChangedByUserId())
                ))
                .toList();
    }

    @Override
    public List<DepositHistoryResponseDto> getAllHistory() {
        List<DepositHistory> histories =
                depositHistoryRepository.findAll();

        return histories.stream()
                .map(history -> depositHistoryMapper.toDto(
                        history,
                        getCardNumber(history.getCardIdBefore()),
                        getCardNumber(history.getCardIdAfter()),
                        getUserNameById(history.getChangedByUserId())
                ))
                .toList();
    }

    /**
     * Génère le PDF des dépôts.
     */
    @Override
    public byte[] exportPdf(UUID cardPublicId) throws Exception {

        Card card = findCardById(cardPublicId);
        List<TableDepositDto> deposits = getTableDeposit(cardPublicId);

        return pdfService.generate(deposits, cardMapper.toDto(card));
    }

    /**
     * Supprime un dépôt.
     */
    @Override
    @Transactional
    public void deleteDeposit(UUID publicId) {
        Deposit deposit = findDepositByPublicId(publicId);

        Card card = deposit.getCard();

        // Conserver l'état avant la suppression.
        DepositSnapshot before = DepositSnapshot.from(deposit);

        saveHistory(deposit, "DELETE", before, null, deposit.getUser().getId());

        depositRepository.delete(deposit);

        /*
         * Recalcul du total après suppression.
         */
        refreshCardTotalAndStatus(card);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateDepositRequest(DepositRequestDto dto) {
        if (dto == null) {
            throw new BadRequestException(
                    "Les données du dépôt sont obligatoires."
            );
        }

        if (dto.getAmount() == null) {
            throw new BadRequestException(
                    "Le montant du dépôt est obligatoire."
            );
        }

        if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Le montant du dépôt doit être supérieur à zéro."
            );
        }

        if (dto.getCardId() == null) {
            throw new BadRequestException(
                    "La carte est obligatoire."
            );
        }
    }

    private void validateCardForDeposit(
            Card card,
            BigDecimal depositAmount
    ) {
        if (Boolean.TRUE.equals(card.getClosed())) {
            throw new BadRequestException(
                    "Cette carte a déjà été clôturée."
            );
        }

        if (isCardFinished(card)) {
            throw new BadRequestException(
                    "Cette carte est déjà terminée. "
                            + "Impossible d'effectuer un dépôt supplémentaire."
            );
        }

        validateMaximumAmount(card, depositAmount);
    }

    private void validateCardForDepositUpdate(
            Card card,
            Deposit existingDeposit,
            BigDecimal newAmount
    ) {
        if (Boolean.TRUE.equals(card.getClosed())) {
            throw new BadRequestException(
                    "Cette carte a déjà été clôturée."
            );
        }

        /*
         * Si le dépôt reste sur la même carte, son ancien montant
         * doit être retiré du calcul avant de vérifier la limite.
         */
        BigDecimal currentTotal = getCardDepositTotal(card.getId());

        if (existingDeposit.getCard().getId().equals(card.getId())) {
            currentTotal = currentTotal.subtract(
                    existingDeposit.getAmount()
            );
        }

        BigDecimal newTotal = currentTotal.add(newAmount);

        /*validateMaximumAmount(card, newTotal.subtract(currentTotal));*/

        if (card.getAmount() != null
                && card.getMaxDeposit() != null) {

            BigDecimal maximumTotal = card.getAmount()
                    .multiply(
                            BigDecimal.valueOf(card.getMaxDeposit())
                    );

            if (newTotal.compareTo(maximumTotal) > 0) {
                throw new BadRequestException(
                        "Le montant total des dépôts dépasse "
                                + "la limite autorisée pour cette carte."
                );
            }
        }
    }

    private void validateMaximumAmount(
            Card card,
            BigDecimal amount
    ) {
        if (amount == null || card.getAmount() == null) {
            return;
        }

        if (card.getMaxDeposit() == null) {
            return;
        }

        BigDecimal maximumTotal = card.getAmount()
                .multiply(
                        BigDecimal.valueOf(card.getMaxDeposit())
                );

        BigDecimal currentTotal = getCardDepositTotal(card.getId());

        if (currentTotal.add(amount).compareTo(maximumTotal) > 0) {
            throw new BadRequestException(
                    "Le montant du dépôt dépasse la limite "
                            + "autorisée pour cette carte."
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

    private Card findCardById(Long cardId) {
        if (cardId == null) {
            throw new BadRequestException(
                    "L'identifiant de la carte est obligatoire."
            );
        }

        return cardRepository.findById(cardId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Carte introuvable"
                        )
                );
    }

    private Deposit findDepositByPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant du dépôt est obligatoire."
            );
        }

        return depositRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Dépôt introuvable"
                        )
                );
    }

    // ============================================================
    // Gestion des cartes
    // ============================================================

    private void refreshCardTotalAndStatus(Card card) {
        BigDecimal total = getCardDepositTotal(card.getId());

        if (total == null) {
            total = BigDecimal.ZERO;
        }

        card.setAmountTotal(total);
        cardRepository.save(card);
        if (isCardFinished(card)) {
            cardService.updateFinishedCard(card.getPublicId());
        }
    }

    private BigDecimal getCardDepositTotal(Long cardId) {
        BigDecimal total = depositRepository.sumDepistsBycard(cardId);

        return total != null
                ? total
                : BigDecimal.ZERO;
    }

    private boolean isCardFinished(Card card) {
        if (card.getAmount() == null
                || card.getMaxDeposit() == null
                || card.getMaxDeposit() <= 0) {
            return false;
        }

        BigDecimal maximumTotal = card.getAmount()
                .multiply(
                        BigDecimal.valueOf(card.getMaxDeposit())
                );

        BigDecimal currentTotal = card.getAmountTotal();

        if (currentTotal == null) {
            currentTotal = BigDecimal.ZERO;
        }

        return currentTotal.compareTo(maximumTotal) == 0;
    }

    // ============================================================
    // Mapping des résultats de requêtes
    // ============================================================

    private DepositsByCardCountDto mapToDepositsByCardCountDto(
            Object[] obj
    ) {
        return new DepositsByCardCountDto(
                (Long) obj[0],
                (UUID) obj[1],
                (String) obj[2],
                (Boolean) obj[3],
                (Boolean) obj[4],
                (Boolean) obj[5],
                (BigDecimal) obj[6],
                (BigDecimal) obj[7],
                (BigDecimal) obj[8],
                (BigDecimal) obj[9],
                (Long) obj[10]
        );
    }

    private CustomerDepositsCountDto mapToCustomerDepositsCountDto(
            Object[] obj
    ) {
        return new CustomerDepositsCountDto(
                (Long) obj[0],
                (UUID) obj[1],
                (String) obj[2],
                (String) obj[3],
                (Long) obj[4]
        );
    }

    private DepositCountByCustomerDTO mapToDepositCountByCustomerDto(
            Object[] obj
    ) {
        return new DepositCountByCustomerDTO(
                (Long) obj[0],
                (UUID) obj[1],
                (String) obj[2],
                (String) obj[3],
                (Long) obj[4]
        );
    }

    private void validateCardRequest(Card card, BigDecimal amountDeposit){
        if (!isAmountTotalDivisibleByAmount(card, amountDeposit)) {
            throw new BadRequestException(
                    "Le montant du dépôt doit être divisible par le montant de la carte."
            );
        }
    }

    /**
     * Vérifie si le montant du dépot est divisible par le montant unitaire de la carte.
     */
    private boolean isAmountTotalDivisibleByAmount(Card card, BigDecimal amountDeposit) {
        BigDecimal amountUnit = card.getAmount();

        if (amountDeposit == null) {
            return true;
        }

        if (amountUnit == null || amountUnit.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        return amountDeposit.remainder(amountUnit).compareTo(BigDecimal.ZERO) == 0;
    }

    /*
     * Création des lignes de la table des dépôts à partir des dépôts existants.
     *
     * - Chaque dépôt génère une ou plusieurs lignes selon son montant.
     * - Les lignes restantes jusqu'à maxDeposit sont complétées avec des
     *   valeurs vides.
     */
    private List<TableDepositDto> createTableDepositRows(
            Card card,
            List<Deposit> deposits,
            String signature
    ) {

        List<TableDepositDto> tableRows = new ArrayList<>();

        int rowNumber = 1;
        int filledRows = 0;
        int maxRows = card.getMaxDeposit();

        for (Deposit deposit : deposits) {

            int depositRowCount = calculateDepositedCount(deposit, card);

            for (int i = 0; i < depositRowCount && rowNumber <= maxRows; i++) {

                tableRows.add(new TableDepositDto(
                        rowNumber,
                        card.getAmount(),
                        signature,
                        deposit.getCreatedAt()
                ));

                rowNumber++;
                filledRows++;
            }
        }

        // Complète les lignes restantes.
        while (rowNumber <= maxRows) {

            tableRows.add(new TableDepositDto(
                    rowNumber,
                    BigDecimal.ZERO,
                    "",
                    null
            ));

            rowNumber++;
        }

        return tableRows;
    }

    private String getUserName(Card card) {

        if (card.getUser() == null
                || card.getUser().getProfile() == null) {
            return "";
        }

        return card.getUser().getProfile().getLastName()
                + " "
                + card.getUser().getProfile().getFirstName();
    }

    /**
     * Calcule le nombre de dépôts effectués.
     */
    private int calculateDepositedCount(Deposit deposit, Card card) {

        BigDecimal amountDeposit = deposit.getAmount();
        BigDecimal amountCard = card.getAmount();

        if (amountDeposit == null
                || amountCard == null
                || amountCard.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }

        return amountDeposit
                .divide(amountCard, 0, RoundingMode.UNNECESSARY)
                .intValue();
    }

    private Card findCardById(UUID cardPublicId) {
        if (cardPublicId == null) {
            throw new BadRequestException(
                    "L'identifiant de la carte est obligatoire."
            );
        }

        return cardRepository.findByPublicId(cardPublicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Carte introuvable."
                        )
                );
    }

    private boolean isFirstDeposit(Deposit deposit) {

        Optional<Deposit> firstDeposit =
                depositRepository.findFirstByCardOrderByCreatedAtAsc(
                        deposit.getCard()
                );

        return firstDeposit.isPresent()
                && firstDeposit.get().getId().equals(deposit.getId());
    }


    private String getCardNumber(Long cardId) {
        if (cardId == null) {
            return null;
        }

        return cardRepository.findById(cardId)
                .map(card -> card.getNumber()) // Adapter au getter réel de Card
                .orElse(null);
    }

    private String getUserNameById(Long userId) {
        if (userId == null) {
            return null;
        }

        return userRepository.findById(userId)
                .map(user -> {
                    if (user.getProfile() == null) {
                        return null;
                    }

                    return user.getProfile().getLastName()
                            + " "
                            + user.getProfile().getFirstName();
                })
                .orElse(null);
    }

}
