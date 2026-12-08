package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.LoanPayment;
import com.group.save.entity.LoanPaymentHistory;
import com.group.save.entity.LoanRequest;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.LoanPaymentHistoryMapper;
import com.group.save.mapper.LoanPaymentMapper;
import com.group.save.repository.LoanPaymentHistoryRepository;
import com.group.save.repository.LoanPaymentRepository;
import com.group.save.repository.LoanRequestRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LoanPaymentServiceImpl implements LoanPaymentService{

    private final LoanPaymentRepository loanPaymentRepository;
    private final LoanRequestRepository loanRequestRepository;
    private final LoanPaymentHistoryRepository loanPaymentHistoryRepository;
    private final UserRepository userRepository;
    private final LoanPaymentMapper loanPaymentMapper;
    private final LoanPaymentHistoryMapper loanPaymentHistoryMapper;
    private final LoanRequestService loanRequestService;

    public LoanPaymentServiceImpl(
            LoanPaymentRepository loanPaymentRepository,
            LoanRequestRepository loanRequestRepository, LoanPaymentHistoryRepository loanPaymentHistoryRepository,
            UserRepository userRepository,
            LoanPaymentMapper loanPaymentMapper, LoanPaymentHistoryMapper loanPaymentHistoryMapper, LoanRequestService loanRequestService
    ) {
        this.loanPaymentRepository = loanPaymentRepository;
        this.loanRequestRepository = loanRequestRepository;
        this.loanPaymentHistoryRepository = loanPaymentHistoryRepository;
        this.userRepository = userRepository;
        this.loanPaymentMapper = loanPaymentMapper;
        this.loanPaymentHistoryMapper = loanPaymentHistoryMapper;
        this.loanRequestService = loanRequestService;
    }

    @Override
    @Transactional
    public LoanPaymentResponseDto createLoanPayment(LoanPaymentRequestDto dto, Long adminId) {

        validateLoanPayment(dto);

        LoanRequest loanRequest = findLoanRequestById(dto.getLoanRequestId());

        User admin = findUserById(adminId);

        boolean alreadyExists =
                loanPaymentRepository.existsByLoanRequestIdAndMonth(
                        dto.getLoanRequestId(),
                        dto.getMonth()
                );

        if (alreadyExists) {
            throw new BadRequestException(
                    "Un paiment existe déjà pour ce prêt et mois."
            );
        }

        validateLoanRequestForLoanPayment(
                loanRequest,
                dto.getAmount()
        );

        LoanPayment payment = loanPaymentMapper.toEntity(dto, loanRequest, admin);

        LoanPayment savedPayment = loanPaymentRepository.save(payment);

        refreshLoanRequestTotalAndStatus(loanRequest);

        LoanPaymentSnapshot after = LoanPaymentSnapshot.from(savedPayment);

        saveHistory(
                savedPayment,
                "CREATE",
                null,
                after,
                adminId
        );


        return loanPaymentMapper.toDto(savedPayment);
    }

    @Override
    public List<LoanPaymentResponseDto> getAll() {
        return loanPaymentRepository.findAll()
                .stream()
                .map(loanPaymentMapper::toDto)
                .toList();
    }

    @Override
    public LoanPaymentResponseDto findByPublicId(UUID publicId) {

        LoanPayment payment = findLoanPaymentByPublicId(publicId);
        return loanPaymentMapper.toDto(payment);
    }

    @Override
    public List<LoanPaymentResponseDto> findByLoanRequest(Long loanRequestId) {

        return loanPaymentRepository
                .findByLoanRequestIdOrderByMonthAsc(loanRequestId)
                .stream()
                .map(loanPaymentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public LoanPaymentResponseDto process(UUID publicId, Long adminId) {

        LoanPayment payment = findLoanPaymentByPublicId(publicId);

        User admin = findUserById(adminId);

        payment.setAdmin(admin);
        payment.setPaymentDate(LocalDate.now());

        LoanPayment savedPayment = loanPaymentRepository.save(payment);

        return loanPaymentMapper.toDto(savedPayment);
    }

    @Override
    public List<LoanPaymentCountDto> getCountLoanPaymentByLoanRequest() {
        return loanPaymentRepository.countLoanPaymentByLoanRequest();
    }


    @Override
    @Transactional
    public LoanPaymentResponseDto updateLoanPayment(LoanPaymentRequestDto dto, UUID publicId, Long adminId) {

        User admin = findUserById(adminId);

        LoanPayment loanPayment = findLoanPaymentByPublicId(publicId);

        LoanRequest newLoanRequest = findLoanRequestById(dto.getLoanRequestId());

        boolean alreadyExists =
                loanPaymentRepository.existsByLoanRequestIdAndMonthAndPublicIdNot(
                        dto.getLoanRequestId(),
                        dto.getMonth(),
                        publicId
                );

        if (alreadyExists) {
            throw new BadRequestException(
                    "Un paiment existe déjà pour ce prêt et mois"
            );
        }

        validateLoanRequestForLoanPaymentUpadte(
                newLoanRequest,
                loanPayment,
                dto.getAmount()
        );

        LoanRequest oldLoanRequest = loanPayment.getLoanRequest();

        LoanPaymentSnapshot before = LoanPaymentSnapshot.from(loanPayment);

        loanPayment.setLoanRequest(newLoanRequest);
        loanPayment.setAmount(dto.getAmount());
        loanPayment.setMonth(dto.getMonth());
        loanPayment.setPaymentDate(dto.getPaymentDate());
        loanPayment.setComment(dto.getComment());
        loanPayment.setAdmin(admin);

        LoanPayment savedPayment = loanPaymentRepository.save(loanPayment);
        /*
         * Recalcul de la nouvelle demmande.
         */
        refreshLoanRequestTotalAndStatus(newLoanRequest);
        /*
         * Si le paiement a changé de demande,
         * il faut également recalculer l'ancienne demande.
         */
        if(!oldLoanRequest.getId().equals(newLoanRequest.getId())){
            refreshLoanRequestTotalAndStatus(oldLoanRequest);
        }

        LoanPaymentSnapshot after = LoanPaymentSnapshot.from(savedPayment);

        saveHistory(
                savedPayment,
                "UPDATE",
                before,
                after,
                adminId
        );


        return loanPaymentMapper.toDto(savedPayment);
    }

    @Override
    @Transactional
    public void deleteLoanPayment(UUID publicId, Long adminId) {

        User admin = findUserById(adminId);

        LoanPayment loanPayment = findLoanPaymentByPublicId(publicId);

        UUID loanRequestPublicId = loanPayment.getLoanRequest().getPublicId();

        LoanPaymentSnapshot before = LoanPaymentSnapshot.from(loanPayment);

        saveHistory(
                loanPayment,
                "DELETE",
                before,
                before,
                admin.getId()
        );

        updateLoanRequestAfterDeleteLoanPayment(loanPayment);

        loanPaymentRepository.delete(loanPayment);

        loanRequestService.updateFinished(loanRequestPublicId, false);
    }

    @Override
    public void saveHistory(
            LoanPayment payment,
            String operation,
            LoanPaymentSnapshot before,
            LoanPaymentSnapshot after,
            Long actorAdminId) {

        LoanPaymentHistory history = new LoanPaymentHistory();

        history.setLoanPaymentPublicId(payment.getPublicId());
        history.setOperation(operation);

        if (before != null) {
            history.setLoanRequestIdBefore(before.loanRequestId());
            history.setAmountBefore(before.amount());
            history.setMonthBefore(before.month());
            history.setCommentBefore(before.comment());
            history.setPaymentDateBefore(before.paymentDate());
            history.setAdminIdBefore(before.adminId());
        }

        if (after != null) {
            history.setLoanRequestIdAfter(after.loanRequestId());
            history.setAmountAfter(after.amount());
            history.setMonthAfter(after.month());
            history.setCommentAfter(after.comment());
            history.setPaymentDateAfter(after.paymentDate());
            history.setAdminIdAfter(after.adminId());
        }

        history.setChangedByAdminId(actorAdminId);
        history.setChangedAt(LocalDateTime.now());

        loanPaymentHistoryRepository.save(history);
    }

    @Override
    public List<LoanPaymentHistoryResponseDto> getHistory(UUID publicId) {

        return loanPaymentHistoryRepository
                .findByLoanPaymentPublicIdOrderByChangedAtDesc(publicId)
                .stream()
                .map(history -> loanPaymentHistoryMapper.toDto(
                        history,
                        getAdminName(history.getChangedByAdminId())
                ))
                .toList();
    }

    @Override
    public List<LoanPaymentHistoryResponseDto> getAllHistory() {
        return loanPaymentHistoryRepository
                .findAll()
                .stream()
                .map(history -> loanPaymentHistoryMapper.toDto(
                        history,
                        getAdminName(history.getChangedByAdminId())
                ))
                .toList();
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateLoanPayment(LoanPaymentRequestDto dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données du prêt sont obligatoires."
            );
        }

        if (isBlank(dto.getComment())) {
            throw new BadRequestException(
                    "Le commentaire est obligatoire."
            );
        }

        if (dto.getAmount() == null) {
            throw new BadRequestException(
                    "Le montant est obligatoire."
            );
        }


        if (dto.getPaymentDate() == null) {
            throw new BadRequestException(
                    "La date est obligatoire."
            );
        }

        if (dto.getLoanRequestId() == null) {
            throw new BadRequestException(
                    "La requête de prêt est obligatoire."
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

    private LoanRequest findLoanRequestById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "L'identifiant de la demande de prêt est obligatoire."
            );
        }

        return loanRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "La commande de prêt introuvable."
                        )
                );
    }

    private LoanRequest findLoanRequestByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public de la demande du prêt est obligatoire."
            );
        }

        return loanRequestRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "La demande de prêt introuvable."
                        )
                );
    }


    private LoanPayment findLoanPaymentById(Long id) {

        if (id == null) {
            throw new BadRequestException(
                    "L'identifiant de la demande de prêt est obligatoire."
            );
        }

        return loanPaymentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Le paiement de prêt introuvable."
                        )
                );
    }

    private LoanPayment findLoanPaymentByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public de paiement du prêt est obligatoire."
            );
        }

        return loanPaymentRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Le paiement de prêt introuvable."
                        )
                );
    }

    private BigDecimal getLoanPaymentTotalLoanRequest(Long loanRequestId) {
        BigDecimal total = loanPaymentRepository.sumLoanPaymentByLoanRequest(loanRequestId);

        return total != null
                ? total
                : BigDecimal.ZERO;
    }

    // ============================================================
    // Gestion des loanRequest
    // ============================================================

    private void refreshLoanRequestTotalAndStatus(LoanRequest loanRequest) {
        BigDecimal total = getLoanPaymentTotalLoanRequest(loanRequest.getId());

        if (total == null) {
            total = BigDecimal.ZERO;
        }

        loanRequest.setTotalPayment(total);
        loanRequestRepository.save(loanRequest);
        if (isLoanRequestFinished(loanRequest)) {
            loanRequestService.updateFinished(loanRequest.getPublicId(), true);
        }
    }

    private void validateLoanRequestForLoanPayment(
            LoanRequest loanRequest,
            BigDecimal amountPayment
    ){

        if (Boolean.TRUE.equals(loanRequest.getFinished())) {
            throw new BadRequestException(
                    "Le remboursement est déjà terminé. " +
                            "Impossible d'éffectuer ce paiement"
            );
        }

        if (amountPayment == null) {
            return;
        }

        BigDecimal amountTotal = loanRequest.getTotalAmount();

        BigDecimal paymentTotalInitial = loanRequest.getTotalPayment();

        BigDecimal paymentTotalCurrent = paymentTotalInitial.add(amountPayment);

        if (amountTotal.compareTo(paymentTotalCurrent) < 0){
            throw new BadRequestException(
                    "Le montant du paiement dépasse la limite "
                            + "autorisée pour ce prêt."
            );
        }
    }

    private void updateLoanRequestAfterDeleteLoanPayment(LoanPayment loanPayment){
        LoanRequest loanRequest = findLoanRequestById(loanPayment.getLoanRequest().getId());
        BigDecimal totalPaymentInitial = loanRequest.getTotalPayment();
        BigDecimal newTotalPayment = totalPaymentInitial.subtract(loanPayment.getAmount());
        loanRequest.setTotalPayment(newTotalPayment);

        loanRequestRepository.save(loanRequest);
    }

    private void validateLoanRequestForLoanPaymentUpadte(
            LoanRequest loanRequest,
            LoanPayment loanPayment,
            BigDecimal amountPayment
    ){

        if (Boolean.TRUE.equals(loanRequest.getFinished())) {
            throw new BadRequestException(
                    "Le remboursement est déjà terminé. " +
                            "Impossible d'éffectuer ce paiement"
            );
        }

        if (amountPayment == null) {
            return;
        }

        /*
         * Si le paiement sur le même prêt, son ancien montant
         * doit être retiré du calcul avant de vérifier la limite.
         */
        BigDecimal currentPaymentTotal = getLoanPaymentTotalLoanRequest(loanRequest.getId());

        if(loanPayment.getLoanRequest().getId().equals(loanRequest.getId())){
            currentPaymentTotal = currentPaymentTotal.subtract(
                    loanRequest.getTotalPayment()
            );
        }


        BigDecimal newPaymentTotal= currentPaymentTotal.add(amountPayment);

        BigDecimal maximumTotal = loanRequest.getTotalAmount();

        if (maximumTotal.compareTo(newPaymentTotal) < 0){
            throw new BadRequestException(
                    "Le montant du paiement dépasse la limite "
                            + "autorisée pour ce prêt."
            );
        }
    }

    private Boolean isLoanRequestFinished(LoanRequest loanRequest){

        BigDecimal amountTotal = loanRequest.getTotalAmount();

        BigDecimal paymentTotalCurrent = loanRequest.getTotalPayment();

        return amountTotal.compareTo(paymentTotalCurrent) == 0;
    }

    private String getAdminName(Long adminId) {

        if (adminId == null) {
            return "";
        }

        return userRepository.findById(adminId)
                .map(user -> {
                    if (user.getProfile() == null) {
                        return "";
                    }

                    return user.getProfile().getLastName()
                            + " "
                            + user.getProfile().getFirstName();
                })
                .orElse("");
    }

}
