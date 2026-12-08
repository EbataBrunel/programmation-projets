package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.Customer;
import com.group.save.entity.LoanRequest;
import com.group.save.entity.User;
import com.group.save.enums.LoanRequestStatus;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.LoanRequestMapper;
import com.group.save.repository.CustomerRepository;
import com.group.save.repository.LoanRequestRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LoanRequestServiceImpl implements LoanRequestService {

    private final LoanRequestRepository loanRequestRepository;
    private final UserRepository userRepository;
    private final  CustomerRepository customerRepository;
    private final LoanRequestMapper loanRequestMapper;
    private final LoanRequestPdfService loanRequestPdfService;

    public LoanRequestServiceImpl(
            LoanRequestRepository loanRequestRepository,
            UserRepository userRepository, CustomerRepository customerRepository,
            LoanRequestMapper loanRequestMapper, LoanRequestPdfService loanRequestPdfService
    ) {
        this.loanRequestRepository = loanRequestRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.loanRequestMapper = loanRequestMapper;
        this.loanRequestPdfService = loanRequestPdfService;
    }

    @Override
    @Transactional
    public LoanRequestResponseDto createLoanRequest(
            LoanRequestCreateDto dto
    ) {

        validateLoanRequest(dto);

        normalizeLoadData(dto);

        Customer customer = findCustomerById(dto.getCustomerId());

        LoanRequest loanRequest = loanRequestMapper.toEntity(dto, customer);

        LoanRequest saved = loanRequestRepository.save(loanRequest);

        return loanRequestMapper.toDto(saved);
    }

    @Override
    public LoanRequestResponseDto getById(Long id) {
        LoanRequest request =
                loanRequestRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Demande de prêt introuvable."
                                )
                        );
        return loanRequestMapper.toDto(request);

    }

    @Override
    public LoanRequestResponseDto getByPublicId(
            UUID publicId
    ) {

        LoanRequest request =
                loanRequestRepository.findByPublicId(publicId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Demande de prêt introuvable."
                                )
                        );

        return loanRequestMapper.toDto(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanRequestResponseDto> getAll() {

        return loanRequestRepository.findAll()
                .stream()
                .map(loanRequestMapper::toDto)
                .toList();
    }

    @Override
    public List<LoanRequestResponseDto> getByCustomer(
            Long customerId
    ) {

        return loanRequestRepository.findByCustomerId(customerId)
                .stream()
                .map(loanRequestMapper::toDto)
                .toList();
    }

    @Override
    public List<LoanRequestResponseDto> getByStatus(
            LoanRequestStatus status
    ) {

        return loanRequestRepository.findByStatus(status)
                .stream()
                .map(loanRequestMapper::toDto)
                .toList();
    }

    @Override
    public Long countByCustomerAndStatus(Long customerId) {
        return loanRequestRepository.countByCustomerIdAndStatus(customerId);
    }

    @Override
    public boolean canCustomerRequestLoan(Long customerId) {

        Customer customer = findCustomerById(customerId);

        if (customer == null || customer.getRegistrationDate() == null) {
            return false;
        }

        LocalDate oneYearAgo = LocalDate.now().minusYears(1);

        // Le customer doit être enregistré depuis moins d'un an
        if (oneYearAgo.isBefore(customer.getRegistrationDate())) {
            return false;
        }

        // Récupérer le dernier LoanRequest du customer
        Optional<LoanRequest> lastLoanRequest =
                loanRequestRepository.findTopByCustomerIdOrderByCreatedAtDesc(
                        customer.getId()
                );

        // Aucun prêt précédent : il peut demander un prêt
        if (lastLoanRequest.isEmpty()) {
            return true;
        }

        LoanRequest loanRequest = lastLoanRequest.get();

        if (loanRequest.getCreatedAt() == null) {
            return true;
        }

        // Le dernier prêt doit également dater de moins d'un an
        return loanRequest.getCreatedAt()
                .toLocalDate()
                .isBefore(oneYearAgo);
    }

    @Override
    public List<CustomerLoanRequestCountDto> countLoanRequestsByCustomer() {
        return loanRequestRepository.countLoanRequestsByCustomer();
    }

    @Override
    @Transactional
    public void cancelLoanRequestStatus(UUID publicId) {

        LoanRequest loanRequest = findLoanRequestByPublicId(publicId);

        loanRequest.setStatus(LoanRequestStatus.ANNULEE);

        loanRequestRepository.save(loanRequest);
    }

    @Override
    @Transactional
    public void processLoanRequestStatus(LoanRequestStatus status, Long adminId, UUID publicId) {

        LoanRequest loanRequest = findLoanRequestByPublicId(publicId);

        User admin = findUserById(adminId);

        if (loanRequest.getStatus().equals(LoanRequestStatus.EN_ATTENTE)
        && status.equals(LoanRequestStatus.EN_ETUDE)) {

            loanRequest.setAdmin(admin);
            loanRequest.setStatus(status);
        }

        loanRequestRepository.save(loanRequest);
    }

    @Override
    @Transactional
    public LoanRequestResponseDto processLoanRequest(
            LoanRequestProcessDto dto,
            Long adminId,
            UUID publicId
    ) {

        validateProcessLoanRequest(dto);

        normalizeProcessLoadData(dto);

        LoanRequest request = findLoanRequestByPublicId(publicId);

        User admin = findUserById(adminId);

        if (dto.getStatus() == null) {
            throw new BadRequestException(
                    "Le statut est obligatoire."
            );
        }

        /*
         * Une demande refusée n'a pas besoin
         * des informations du prêt.
         */
        if (dto.getStatus().equals(LoanRequestStatus.REFUSEE)) {

            request.setStatus(dto.getStatus());
            request.setAdmin(admin);
            request.setAdminComment(dto.getAdminComment());
            request.setProcessedAt(
                    LocalDateTime.now()
            );

            request.setStartDate(null);
            request.setEndDate(null);
            request.setMonthlyPayment(null);
        }

        /*
         * Une demande acceptée doit avoir
         * les informations du prêt.
         */
        else if (dto.getStatus().equals(LoanRequestStatus.ACCEPTEE)) {


            request.setStatus(dto.getStatus());
            request.setAdmin(admin);
            request.setAdminComment(dto.getAdminComment());

            request.setStartDate(dto.getStartDate());
            request.setEndDate(dto.getEndDate());
            request.setMonthlyPayment(dto.getMonthlyPayment());
            request.setInterestRate(dto.getInterestRate());
            request.setTotalAmount(calculateAmountTotal(dto, request.getAmount()));

            request.setProcessedAt(
                    LocalDateTime.now()
            );
        }

        else {
            throw new BadRequestException(
                    "Statut de demande invalide."
            );
        }

        LoanRequest saved = loanRequestRepository.save(request);

        return loanRequestMapper.toDto(saved);
    }

    @Override
    public List<LoanRequestResponseDto> getByStatusAndYear(
            LoanRequestStatus status,
            int year
    ) {

        LocalDateTime startDate =
                LocalDateTime.of(year, 1, 1, 0, 0);

        LocalDateTime endDate =
                LocalDateTime.of(year + 1, 1, 1, 0, 0);

        return loanRequestRepository
                .findByStatusAndCreatedAtBetween(
                        status,
                        startDate,
                        endDate
                )
                .stream()
                .map(loanRequestMapper::toDto)
                .toList();
    }

    @Override
    public List<YearMonth> getLoanRequestMonths(Long id){

        LoanRequest loanRequest = findLoanRequestById(id);

        if (loanRequest.getStartDate() == null) {
            throw new BadRequestException(
                    "La date de début du prêt est obligatoire."
            );
        }

        if (loanRequest.getEndDate() == null) {
            throw new BadRequestException(
                    "La date de fin du prêt est obligatoire."
            );
        }

        YearMonth startMonth =
                YearMonth.from(loanRequest.getStartDate());

        YearMonth endMonth =
                YearMonth.from(loanRequest.getEndDate());

        if (endMonth.isBefore(startMonth)) {
            throw new BadRequestException(
                    "La date de fin ne peut pas être avant la date de début."
            );
        }

        List<YearMonth> months = new ArrayList<>();

        for (
                YearMonth month = startMonth;
                !month.isAfter(endMonth);
                month = month.plusMonths(1)
        ) {
            months.add(month);
        }

        return months;
    }

    @Override
    public List<LoanRequestResponseDto> getAcceptedLoanRequests() {
        return loanRequestRepository
                .findByStatus(LoanRequestStatus.ACCEPTEE)
                .stream()
                .map(loanRequestMapper::toDto)
                .toList();
    }

    @Override
    public List<LoanRequestYearCountDto> countLoanRequestByYear() {
        return loanRequestRepository.countLoanRequestByYear();
    }

    @Override
    public BigDecimal sumAmount() {
        return loanRequestRepository.sumAnountLoanRequest();
    }

    @Override
    public BigDecimal sumTotalAmount() {
        return loanRequestRepository.sumTotalAnountLoanRequest();
    }

    @Override
    public BigDecimal sumTotalPayment() {
        return loanRequestRepository.sumTotalPaymentLoanRequest();
    }

    @Override
    public LoanRequestStatisticsDto getStatistics() {

        BigDecimal sumAmount = sumAmount();
        BigDecimal sumTotalAmount = sumTotalAmount();
        BigDecimal sumTotalPayment = sumTotalPayment();

        BigDecimal sumRemaining =
                sumTotalAmount.subtract(sumTotalPayment);

        BigDecimal totalLoanRequest =
                sumTotalPayment.subtract(sumAmount);

        return new LoanRequestStatisticsDto(
                sumAmount,
                sumTotalAmount,
                sumTotalPayment,
                sumRemaining,
                totalLoanRequest
        );
    }

    @Override
    public Long countLoanRequestByCustomerAndStatus(Long customerId) {
        return loanRequestRepository.countByCustomerIdAndStatus(customerId, LoanRequestStatus.EN_ETUDE);
    }

    @Override
    public void updateFinished(UUID publicId, boolean finished) {
        LoanRequest loanRequest = findLoanRequestByPublicId(publicId);
        loanRequest.setFinished(finished);
    }

    @Override
    public void deleteLoanRequest(UUID publicId) {

        LoanRequest loanRequest = findLoanRequestByPublicId(publicId);
        loanRequestRepository.delete(loanRequest);
    }

    /**
     * Génère le PDF du payment
     */
    @Override
    public byte[] exportPdf(UUID loanRequestPublicId) throws Exception {
        LoanRequest loanRequest = findLoanRequestByPublicId(loanRequestPublicId);

        return loanRequestPdfService.generate(loanRequestMapper.toDto(loanRequest));
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateLoanRequest(LoanRequestCreateDto dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données du prêt sont obligatoires."
            );
        }

        if (isBlank(dto.getReason())) {
            throw new BadRequestException(
                    "La raison est obligatoire."
            );
        }

        if (dto.getAmount() == null) {
            throw new BadRequestException(
                    "Le montant est obligatoire."
            );
        }


        if (dto.getDurationMonths() == null) {
            throw new BadRequestException(
                    "La durée des mois est obligatoire."
            );
        }

        if (dto.getCustomerId() == null) {
            throw new BadRequestException(
                    "Le client est obligatoire."
            );
        }
    }

    private void validateProcessLoanRequest(LoanRequestProcessDto dto){

        if (dto.getStatus().equals(LoanRequestStatus.ACCEPTEE)){
            if (dto.getStartDate() == null) {
                throw new BadRequestException(
                        "La date de début est obligatoire."
                );
            }

            if (dto.getEndDate() == null) {
                throw new BadRequestException(
                        "La date de fin est obligatoire."
                );
            }

            if (dto
                    .getEndDate().isBefore(dto.getStartDate())) {
                throw new BadRequestException(
                        "La date de fin doit être après la date de début."
                );
            }

            if (dto.getInterestRate() == null) {
                throw new BadRequestException(
                        "Le taux d'interêt est obligatoire."
                );
            }

            if (dto.getMonthlyPayment() == null
                    || dto.getMonthlyPayment().compareTo(BigDecimal.ZERO) <= 0) {

                throw new BadRequestException(
                        "La mensualité doit être supérieure à zéro."
                );
            }
        }

        if (isBlank(dto.getAdminComment())){
            throw new BadRequestException(
                    "Le commentaire est obligatoire."
            );
        }
    }

    private void normalizeLoadData(LoanRequestCreateDto dto) {
        dto.setReason(dto.getReason().trim());
    }

    private void normalizeProcessLoadData(LoanRequestProcessDto dto) {
        dto.setAdminComment(dto.getAdminComment().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }


    // ============================================================
    // Recherche des entités
    // ============================================================


    private LoanRequest findLoanRequestByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "La demande prêt public est obligatoire."
            );
        }

        return loanRequestRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demande de prêt introuvable/"
                        )
                );
    }

    private LoanRequest findLoanRequestById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "La demande de prêt public est obligatoire."
            );
        }

        return loanRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demande de prêt introuvable"
                        )
                );
    }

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

    private Customer findCustomerByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du client est obligatoire."
            );
        }

        return customerRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Client introuvable."
                        )
                );
    }

    public BigDecimal calculateAmountTotal(
            LoanRequestProcessDto dto,
            BigDecimal amount
    ) {

        BigDecimal interestAmount = amount
                .multiply(dto.getInterestRate())
                .divide(BigDecimal.valueOf(100));

        return amount.add(interestAmount);
    }

}