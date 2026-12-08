package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.*;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.CardMapper;
import com.group.save.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CardServiceImpl implements CardService {

    private static final int MAX_DEPOSIT = 32;
    private static  final int MAX_SPACE_REMOVE = 2;
    private static final int MIN_CARD_NUMBER = 10_000_000;
    private static final int MAX_CARD_NUMBER = 100_000_000;


    private final CardRepository cardRepository;
    private final CardMapper cardMapper;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AgencyScheduleRepository agencyScheduleRepository;
    private final DepositRepository depositRepository;
    private final SettingRepository settingRepository;


    private final SecureRandom secureRandom = new SecureRandom();

    public CardServiceImpl(
            CardRepository cardRepository,
            CardMapper cardMapper,
            UserRepository userRepository,
            CustomerRepository customerRepository, AgencyScheduleRepository agencyScheduleRepository, DepositRepository depositRepository, SettingRepository settingRepository
    ) {
        this.cardRepository = cardRepository;
        this.cardMapper = cardMapper;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.agencyScheduleRepository = agencyScheduleRepository;
        this.depositRepository = depositRepository;
        this.settingRepository = settingRepository;
    }

    // ============================================================
    // Création
    // ============================================================

    @Override
    @Transactional
    public CardResponseDto createCard(CardRequestDto dto, Long userId) {

        validateCardRequest(dto, userId);
        /*
         * Verifier si le premier depot est divisible par le montant unitaire
         * et s'il est supérieur ou égal à 2*montant unitaire
         */
        validateFirstDepositRequest(dto);

        User user = findUserById(userId);

        Customer customer = findCustomerById(dto.getCustomerId());

        Card card = cardMapper.toEntity(dto, customer, user);

        /*
         * Génération d'un numéro unique.
         */
        String number = generateUniqueNumber();
        card.setNumber(number);

        /*
         * Récuperer le derrnier setting
         */

        Setting setting = findLastSetting();

        /*
         * Mise à jour de la valeur de maxDeposit
         */
        if (setting == null) {
            card.setMaxDeposit(MAX_DEPOSIT);
        }else{
            card.setMaxDeposit(setting.getMaxDeposit());
        }

        /*
         * Mise à jour de la valeur de maxSpaceRemove
         */
        if (setting == null) {
            card.setMaxSpaceRemove(MAX_SPACE_REMOVE);
        }else{
            card.setMaxSpaceRemove(setting.getMaxSpaceRemove());
        }

        /*
         * Montant total
         */
        card.setAmountTotal(dto.getFirstDeposit());

        /*
         * Calcul du montant total autorisé au retrait.
         */
        card.setAuthorizedTotal(
                calculateAuthorizedTotal(dto.getAmount(), MAX_DEPOSIT, MAX_SPACE_REMOVE)
        );

        Card savedCard = cardRepository.save(card);

        /*
         * Ajout du premier dépôt
         */
        Deposit deposit = new Deposit(
                savedCard,
                savedCard.getFirstDeposit(),
                LocalDateTime.now(),
                user
        );

        depositRepository.save(deposit);

        return cardMapper.toDto(savedCard);
    }

    // ============================================================
    // Lecture
    // ============================================================

    @Override
    public List<CardResponseDto> getAllCards() {
        return cardRepository.findAll()
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override
    public CardResponseDto getCardByPublicId(UUID publicId) {
        Card card = findCardByPublicId(publicId);
        return cardMapper.toDto(card);
    }

    @Override
    public CardResponseDto getCardById(Long id) {
        Card card = findCardById(id);
        return cardMapper.toDto(card);
    }

    @Override
    public List<CardResponseDto> findByCustomerId(Long customerId) {
        if (customerId == null) {
            throw new BadRequestException(
                    "L'identifiant du client est obligatoire."
            );
        }

        /*
         * On vérifie que le client existe avant de rechercher
         * ses cartes.
         */
        findCustomerById(customerId);

        return cardRepository.findByCustomerId(customerId)
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override
    public List<CardResponseDto> findByCustomerIdAndIsClosed(Long customerId, Boolean isClosed) {
        return cardRepository.findByCustomerIdAndIsClosed( customerId, isClosed )
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override
    public List<CardResponseDto> getClosedNonWithdrawnCardsByCustomer(Long customerId) {
        return cardRepository.findByCustomerIdAndIsClosedTrueAndIsWithdrawnFalse(customerId)
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal getTotalAmountCustomerClosedCards(Long customerId) {
        return cardRepository.sumAmountTotalByCustomerAndClosed(customerId);
    }

    // ============================================================
    // Statistiques
    // ============================================================

    @Override
    public List<CustomerCountDto> countCardsByCustomer() {
        return cardRepository.countCardsByCustomer()
                .stream()
                .map(this::mapToCustomerCountDto)
                .toList();
    }

    @Override
    public List<CardCountByYearDto> countCardsByYear() {
        return cardRepository.countCardsByYear()
                .stream()
                .map(this::mapToCardCountByYearDto)
                .toList();
    }

    // ============================================================
    // Recherche par période
    // ============================================================

    @Override
    public List<CardResponseDto> getCardsByMonth(
            int year,
            int month
    ) {
        validateYear(year);
        validateMonth(month);

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        return cardRepository.findByStartDateBetween(
                        startDate,
                        endDate
                )
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override
    public List<CardResponseDto> getCardsByYear(int year) {
        validateYear(year);

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        return cardRepository.findByStartDateBetween(
                        startDate,
                        endDate
                )
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal calculateWithdrawnTotal(UUID cardPublicId) {

        Card card = findCardByPublicId(cardPublicId);

        BigDecimal amountTotal = card.getAmountTotal();

        if (amountTotal == null) {
            amountTotal = BigDecimal.ZERO;
        }

        if (card.getAmount() == null) {
            throw new BadRequestException(
                    "Le montant de la carte est obligatoire."
            );
        }

        if (Boolean.TRUE.equals(card.getFinished())) {

            BigDecimal maximumAmount = card.getAmount().multiply(BigDecimal.valueOf(card.getMaxSpaceRemove()));

            return amountTotal.subtract(maximumAmount);
        }else{
            BigDecimal maximumAmount = card.getAmount().multiply(BigDecimal.valueOf((card.getMaxSpaceRemove() + 1)));

            return amountTotal.subtract(maximumAmount);
        }
    }

    // ============================================================
    // Statistiques
    // ============================================================

    @Override
    public BigDecimal calculateTotalAmount() {
        return cardRepository.sumAmountTotal();
    }

    @Override
    public BigDecimal calculateTotalWithdrawn() {
        return cardRepository.sumWithdrawnTotal();
    }

    @Override
    public BigDecimal cardTotal() {
        return calculateTotalAmount().subtract(calculateTotalWithdrawn());
    }

    @Override
    public BigDecimal calculateAmountCardClosed() {
        List<Card> cards = cardRepository.findAll();
        BigDecimal total = BigDecimal.ZERO;

        for (Card card : cards) {
            if (Boolean.FALSE.equals(card.getClosed())) {
                BigDecimal amount = card.getAmountTotal()
                        .subtract(
                                BigDecimal.valueOf(card.getMaxSpaceRemove()).multiply(card.getAmount())
                        );

                total = total.add(amount);
            }
        }

        return total;
    }

    @Override
    public List<ClosedCountDto> countCardByClosed() {
        return cardRepository.countCardsByClosed()
                .stream()
                .map(obj -> new ClosedCountDto(
                        (Boolean) obj[0],
                        (Long) obj[1]
                ))
                .toList();
    }

    @Override
    public List<ClosedCountDto> countCardByFinished() {
        return cardRepository.countCardsByFinished()
                .stream()
                .map(obj -> new ClosedCountDto(
                        (Boolean) obj[0],
                        (Long) obj[1]
                ))
                .toList();
    }

    @Override
    public BigDecimal calculateTotalWithdrawnPassageDateCustomer(Long customerId) {

        List<Card> cards =
                cardRepository.findByCustomerIdAndIsClosedFalseAndPassageDateNotNull(customerId);

        BigDecimal totalWithdrawn = BigDecimal.ZERO;

        for (Card card : cards) {
            BigDecimal totalAmount = card.getAmountTotal();
            BigDecimal amount = card.getAmount();
            Integer maxSpaceRemove = card.getMaxSpaceRemove();

            if (totalAmount == null) {
                totalAmount = BigDecimal.ZERO;
            }

            if (amount == null || maxSpaceRemove == null) {
                continue;
            }

            int multiplier = Boolean.TRUE.equals(card.getFinished())
                    ? maxSpaceRemove
                    : maxSpaceRemove + 1;

            BigDecimal total = totalAmount.add(
                    amount.multiply(BigDecimal.valueOf(multiplier))
            );

            totalWithdrawn = totalWithdrawn.add(total);
        }

        return totalWithdrawn;
    }

    @Override
    public List<CustomerWithdrawalDto> getWithdrawalsByDate(
            LocalDate date
    ) {

        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.plusDays(1).atStartOfDay();

        List<Card> cards =
                cardRepository.findWithdrawalsByDate(
                        startDate,
                        endDate
                );

        Map<Long, List<Card>> cardsByCustomer =
                cards.stream()
                        .collect(Collectors.groupingBy(
                                card -> card.getCustomer().getId(),
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        return cardsByCustomer.values()
                .stream()
                .map(customerCards -> {

                    Card firstCard = customerCards.get(0);

                    Customer customer = firstCard.getCustomer();

                    BigDecimal totalAmount =
                            customerCards.stream()
                                    .map(this::calculateAmountToWithdraw)
                                    .reduce(
                                            BigDecimal.ZERO,
                                            BigDecimal::add
                                    );

                    List<WithdrawalCardDto> cardDtos =
                            customerCards.stream()
                                    .map(card -> new WithdrawalCardDto(
                                            card.getId(),
                                            card.getNumber(),
                                            card.getAmount(),
                                            card.getAmountTotal(),
                                            card.getMaxSpaceRemove(),
                                            card.getPassageDate()
                                    ))
                                    .toList();

                    return new CustomerWithdrawalDto(
                            customer.getId(),
                            customer.getLastName()+" "+customer.getFirstName(),
                            totalAmount,
                            cardDtos
                    );
                })
                .toList();
    }

    @Override
    public RecipeDto calculateRecipeCardClosed() {

        List<Card> cards = cardRepository.findAll();

        BigDecimal totalCardClosed = BigDecimal.ZERO;
        BigDecimal totalCardCloseRetrieved = BigDecimal.ZERO;
        BigDecimal totalCardCloseRetrievedCustomer = BigDecimal.ZERO;

        BigDecimal totalCardInProgress = BigDecimal.ZERO;
        BigDecimal totalCardInProgressRetrieved = BigDecimal.ZERO;
        BigDecimal totalCardInProgressRetrievedCustomer = BigDecimal.ZERO;

        BigDecimal totalCardClosedPending = BigDecimal.ZERO;
        BigDecimal totalCardClosedPendingRetrieved = BigDecimal.ZERO;
        BigDecimal totalCardClosedPendingRetrievedCustomer = BigDecimal.ZERO;

        for (Card card : cards) {

            BigDecimal amount = card.getAmount() != null
                    ? card.getAmount()
                    : BigDecimal.ZERO;

            BigDecimal amountTotal = card.getAmountTotal() != null
                    ? card.getAmountTotal()
                    : BigDecimal.ZERO;

            int maxSpaceRemove = card.getMaxSpaceRemove() != null
                    ? card.getMaxSpaceRemove()
                    : 0;

            /*
             * Carte fermée
             */
            if (Boolean.TRUE.equals(card.getClosed())) {

                /*
                 * Client a terminé de remplir la carte
                 */
                if (Boolean.TRUE.equals(card.getFinished())) {

                    BigDecimal amountToRetrieve =
                            amount.multiply(
                                    BigDecimal.valueOf(maxSpaceRemove)
                            );

                    BigDecimal amountCustomer =
                            amountTotal.subtract(amountToRetrieve);

                    /*
                     * Le retrait a été effectué
                     */
                    if (Boolean.TRUE.equals(card.getWithdrawn())) {

                        totalCardClosed = totalCardClosed.add(amountTotal);

                        totalCardCloseRetrieved =
                                totalCardCloseRetrieved.add(amountToRetrieve);

                        totalCardCloseRetrievedCustomer =
                                totalCardCloseRetrievedCustomer.add(amountCustomer);

                    }
                    /*
                     * Carte fermée mais retrait pas encore effectué
                     */
                    else {

                        totalCardClosedPending =
                                totalCardClosedPending.add(amountTotal);

                        totalCardClosedPendingRetrieved =
                                totalCardClosedPendingRetrieved.add(amountToRetrieve);

                        totalCardClosedPendingRetrievedCustomer =
                                totalCardClosedPendingRetrievedCustomer.add(
                                        amountCustomer
                                );
                    }

                }
                /*
                 * Client n'a pas terminé de remplir la carte
                 */
                else {

                    BigDecimal amountToRetrieve =
                            amount.multiply(
                                    BigDecimal.valueOf(maxSpaceRemove + 1)
                            );

                    BigDecimal amountCustomer =
                            amountTotal.subtract(amountToRetrieve);

                    /*
                     * Le retrait a été effectué
                     */
                    if (Boolean.TRUE.equals(card.getWithdrawn())) {

                        totalCardClosed = totalCardClosed.add(amountTotal);

                        totalCardCloseRetrieved =
                                totalCardCloseRetrieved.add(amountToRetrieve);

                        totalCardCloseRetrievedCustomer =
                                totalCardCloseRetrievedCustomer.add(amountCustomer);

                    }
                    /*
                     * Carte fermée mais retrait pas encore effectué
                     */
                    else {

                        totalCardClosedPending =
                                totalCardClosedPending.add(amountTotal);

                        totalCardClosedPendingRetrieved =
                                totalCardClosedPendingRetrieved.add(
                                        amountToRetrieve
                                );

                        totalCardClosedPendingRetrievedCustomer =
                                totalCardClosedPendingRetrievedCustomer.add(
                                        amountCustomer
                                );
                    }
                }

            }
            /*
             * Carte encore en cours
             */
            else {

                totalCardInProgress =
                        totalCardInProgress.add(amountTotal);

                BigDecimal amountToRetrieve =
                        amount.multiply(
                                BigDecimal.valueOf(maxSpaceRemove)
                        );

                BigDecimal amountCustomer =
                        amountTotal.subtract(amountToRetrieve);

                totalCardInProgressRetrieved =
                        totalCardInProgressRetrieved.add(amountToRetrieve);

                totalCardInProgressRetrievedCustomer =
                        totalCardInProgressRetrievedCustomer.add(amountCustomer);
            }
        }

        return new RecipeDto(
                totalCardClosed,
                totalCardCloseRetrieved,
                totalCardCloseRetrievedCustomer,
                totalCardInProgress,
                totalCardInProgressRetrieved,
                totalCardInProgressRetrievedCustomer,
                totalCardClosedPending,
                totalCardClosedPendingRetrieved,
                totalCardClosedPendingRetrievedCustomer
        );
    }

    @Override
    public List<DailyWithdrawalDto> getDailyWithdrawals() {
        return cardRepository.findDailyWithdrawals();
    }

    @Override
    @Transactional
    public int resetExpiredPassageDates() {
        LocalDateTime today = LocalDate.now().atStartOfDay();

        return cardRepository.resetExpiredPassageDates(today);
    }

    @Override
    public List<CardResponseDto> getCardsByAgencySchedule(UUID schedulePublicId) {

        AgencySchedule schedule = findAgencyScheduleByPublicId(schedulePublicId);

        LocalDateTime startDateTime = LocalDateTime.of(
                schedule.getDate(), schedule.getStartTime()
        );
        LocalDateTime endDateTime = LocalDateTime.of(
                schedule.getDate(), schedule.getEndTime()
        );
        return cardRepository.findCardsByPassageDateBetween( startDateTime, endDateTime )
                .stream()
                .map(cardMapper::toDto)
                .toList();
    }

    @Override public BigDecimal totalPassageDate(UUID schedulePublicId) {

        List<CardResponseDto> cards = getCardsByAgencySchedule(schedulePublicId);

        BigDecimal total = BigDecimal.ZERO;
        for (CardResponseDto card : cards) {
            BigDecimal newAmount;
            if (Boolean.TRUE.equals(card.getFinished())) {
                newAmount = card.getAmount().multiply(BigDecimal.valueOf(card.getMaxSpaceRemove()));
            } else {
                newAmount = card.getAmount().multiply(BigDecimal.valueOf(card.getMaxSpaceRemove() + 1));
            }
            total = total.add( card.getAmountTotal().subtract(newAmount) );
        } return total;
    }

    @Override
    public List<MonthlyCardStatisticsDto> getMonthlyStatistics(int year) {
        List<Card> cards = cardRepository.findAll();

        Map<Integer, List<Card>> groupedCards = cards.stream()
                .filter(card -> card.getStartDate() != null)
                .filter(card -> card.getStartDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        card -> card.getStartDate().getMonthValue(),
                        TreeMap::new,
                        Collectors.toList()
                ));

        return groupedCards.entrySet().stream()
                .map(entry -> {
                    int month = entry.getKey();

                    BigDecimal amountTotal = entry.getValue().stream()
                            .map(Card::getAmountTotal)
                            .filter(value -> value != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal withdrawnTotal = entry.getValue().stream()
                            .map(Card::getWithdrawnTotal)
                            .filter(value -> value != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new MonthlyCardStatisticsDto(
                            month,
                            amountTotal,
                            withdrawnTotal
                    );
                })
                .toList();
    }

    @Override
    @Transactional
    public List<CardResponseDto> updatePassageDate(PassageDateRequestDto dto) {

        AgencySchedule agencySchedule =
                findAgencySchedule(dto.getScheduleId());

        LocalDateTime datePassage = LocalDateTime.of(
                agencySchedule.getDate(),
                agencySchedule.getStartTime()
        );

        List<Card> cards =
                cardRepository.findAllById(dto.getCardIds());

        if (cards.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucune carte trouvée."
            );
        }

        cards.forEach(card -> {
            card.setPassageDate(datePassage);
        });

        List<Card> savedCards = cardRepository.saveAll(cards);

        return savedCards.stream()
                .map(cardMapper::toDto)
                .toList();
    }

    // ============================================================
    // Gestion des états
    // ============================================================

    @Override
    @Transactional
    public CardResponseDto updateCloseCard(UUID publicId) {

        Card card = findCardByPublicId(publicId);

        //validateCardNotClosed(card);

        if (Boolean.TRUE.equals(card.getClosed())) {
            card.setClosed(false);
            return cardMapper.toDto(card);
        }

        card.setClosed(true);
        card.setEndDate(LocalDateTime.now());

        Card savedCard = cardRepository.save(card);

        return cardMapper.toDto(savedCard);
    }

    @Override
    @Transactional
    public CardResponseDto updateFinishedCard(UUID publicId) {
        Card card = findCardByPublicId(publicId);

        if (Boolean.TRUE.equals(card.getFinished())) {
            return cardMapper.toDto(card);
        }

        card.setFinished(true);

        return cardMapper.toDto(
                cardRepository.save(card)
        );
    }

    @Override
    @Transactional
    public CardResponseDto updateWithdrawnCard(UUID publicId) {
        Card card = findCardByPublicId(publicId);

        if (Boolean.TRUE.equals(card.getWithdrawn())) {
            return cardMapper.toDto(card);
        }

        BigDecimal total = calculateWithdrawnTotal(card.getPublicId());

        card.setWithdrawn(true);
        card.setWithdrawnTotal(total);
        card.setWithdrawnDate(LocalDateTime.now());

        return cardMapper.toDto(
                cardRepository.save(card)
        );
    }

    // ============================================================
    // Modification
    // ============================================================

    @Override
    @Transactional
    public CardResponseDto updateCard(
            UUID publicId,
            CardRequestDto dto,
            Long userId
    ) {
        validateCardRequest(dto, userId);

        Card card = findCardByPublicId(publicId);

        /*
         * Une carte clôturée ne devrait normalement plus pouvoir
         * être modifiée.
         */
        if (Boolean.TRUE.equals(card.getClosed())) {
            throw new BadRequestException(
                    "Une carte clôturée ne peut pas être modifiée."
            );
        }

        /*
        * Verification de l'existance des dépots
         */
        existenceDeposit(card);

        User user = findUserById(userId);
        Customer customer = findCustomerById(dto.getCustomerId());

        /*
         * Mise à jour des informations métier.
         */
        card.setAmount(dto.getAmount());
        card.setCustomer(customer);
        card.setUser(user);

        /*
         * Recalcul du montant autorisé.
         */
        card.setAuthorizedTotal(
                calculateAuthorizedTotal(dto.getAmount(), card.getMaxDeposit(), card.getMaxSpaceRemove())
        );

        Card savedCard = cardRepository.save(card);

        return cardMapper.toDto(savedCard);
    }

    // ============================================================
    // Suppression
    // ============================================================

    @Override
    @Transactional
    public void deleteCard(UUID publicId) {
        Card card = findCardByPublicId(publicId);

        if (Boolean.TRUE.equals(card.getClosed())) {
            throw new BadRequestException(
                    "Une carte clôturée ne peut pas être supprimée."
            );
        }

        cardRepository.delete(card);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateCardRequest(CardRequestDto dto, Long userId) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données de la carte sont obligatoires."
            );
        }

        if (dto.getAmount() == null) {
            throw new BadRequestException(
                    "Le montant est obligatoire."
            );
        }

        if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Le montant doit être supérieur à zéro."
            );
        }

        if (userId == null) {
            throw new BadRequestException(
                    "L'utilisateur est obligatoire."
            );
        }

        if (dto.getCustomerId() == null) {
            throw new BadRequestException(
                    "Le client est obligatoire."
            );
        }
    }

    private void validateYear(int year) {
        if (year < 1900 || year > 9999) {
            throw new BadRequestException(
                    "L'année doit être comprise entre 1900 et 9999."
            );
        }
    }

    private void validateMonth(int month) {
        if (month < 1 || month > 12) {
            throw new BadRequestException(
                    "Le mois doit être compris entre 1 et 12."
            );
        }
    }

    private void validateFirstDepositRequest(CardRequestDto dto){
        if (!isFirstDepositDivisibleByAmount(dto.getAmount(), dto.getFirstDeposit())) {
            throw new BadRequestException(
                    "Le premier dépôt doit être divisible par le montant de la carte."
            );
        }
        /*
        * Le premier dépôt doit être supérieur ou égal 2 * amount
         */
        BigDecimal minimumFirstDeposit = dto.getAmount().multiply(BigDecimal.valueOf(MAX_SPACE_REMOVE));

        if (dto.getFirstDeposit().compareTo(minimumFirstDeposit) < 0) {
            throw new BadRequestException(
                    "Le premier dépôt doit être supérieur ou égal à " + minimumFirstDeposit
            );
        }
    }

    /**
     * Vérifie si le premier dépôt est divisible par le montant unitaire de la carte.
     */
    private boolean isFirstDepositDivisibleByAmount(BigDecimal amountUnit, BigDecimal firstDeposit) {

        if (firstDeposit == null) {
            return true;
        }

        if (amountUnit == null || amountUnit.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        return firstDeposit.remainder(amountUnit).compareTo(BigDecimal.ZERO) == 0;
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
                                "Utilisateur introuvable."
                        )
                );
    }

    private Customer findCustomerById(Long customerId) {
        if (customerId == null) {
            throw new BadRequestException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable."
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
                                "Carte introuvable."
                        )
                );
    }

    private Card findCardByPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public de la carte est obligatoire."
            );
        }

        return cardRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Carte introuvable."
                        )
                );
    }

    private AgencySchedule findAgencySchedule(Long scheduleId){
        AgencySchedule schedule = agencyScheduleRepository
                .findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Horaire introuvable"));

        return schedule;
    }

    private AgencySchedule findAgencyScheduleByPublicId(UUID publicId){
        AgencySchedule schedule = agencyScheduleRepository
                .findByPublicId(publicId)
                .orElseThrow(() -> new RuntimeException("Horaire introuvable"));

        return schedule;
    }


    private Setting findLastSetting() {

        return settingRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paramètre introuvable."
                        )
                );
    }

    // ============================================================
    // Calcul du total autorisé
    // ============================================================

    private BigDecimal calculateAuthorizedTotal(BigDecimal amount, int maxDeposit, int maxSpaceRemove) {
        return (amount.multiply(
                BigDecimal.valueOf((maxDeposit - maxSpaceRemove)))
        );
    }

    // ============================================================
    // Génération du numéro de carte
    // ============================================================

    private String generateUniqueNumber() {
        String number;

        do {
            number = generateRandomNumber();
        } while (cardRepository.existsByNumber(number));

        return number;
    }

    private String generateRandomNumber() {
        int number = ThreadLocalRandom.current()
                .nextInt(MIN_CARD_NUMBER, MAX_CARD_NUMBER);

        return String.valueOf(number);
    }



    // ============================================================
    // Mapping des résultats de requêtes
    // ============================================================

    private CustomerCountDto mapToCustomerCountDto(Object[] obj) {
        return new CustomerCountDto(
                (Long) obj[0],
                (UUID) obj[1],
                (String) obj[2],
                (String) obj[3],
                (Long) obj[4]
        );
    }

    private CardCountByYearDto mapToCardCountByYearDto(Object[] obj) {
        return new CardCountByYearDto(
                (Integer) obj[0],
                (Long) obj[1]
        );
    }

    private void validateCardNotClosed(Card card) {

        if (Boolean.TRUE.equals(card.getClosed())) {
            throw new BadRequestException(
                    "Cette carte est déjà clôturée."
            );
        }
    }

    /*
    * Verification de l'existance de depôts pour cette carte
     */
    public void existenceDeposit(Card card) {

        if (!card.getDeposits().isEmpty()) {
            throw new BadRequestException(
                    "Des dépôts ont déjà été effectués sur cette carte. " +
                            "Impossible de faire une modification."
            );
        }
    }

    /*
     * Montant à retirer de la carte en cours
     */
    private BigDecimal calculateAmountToWithdraw(Card card) {

        BigDecimal amount = card.getAmount() != null
                ? card.getAmount()
                : BigDecimal.ZERO;

        BigDecimal amountTotal = card.getAmountTotal() != null
                ? card.getAmountTotal()
                : BigDecimal.ZERO;

        int maxSpaceRemove = card.getMaxSpaceRemove() != null
                ? card.getMaxSpaceRemove()
                : 0;

        BigDecimal total = BigDecimal.ZERO;
        if (Boolean.TRUE.equals(card.getFinished())){
            total = amountTotal.subtract(
                    amount.multiply(
                            BigDecimal.valueOf(maxSpaceRemove)
                    )
            );
        }else {
            total = amountTotal.subtract(
                    amount.multiply(
                            BigDecimal.valueOf(maxSpaceRemove + 1)
                    )
            );
        }

        return total;
    }

}
