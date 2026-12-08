package com.group.save.services;


import com.group.save.dto.*;
import com.group.save.entity.SalaryPayment;
import com.group.save.entity.User;
import com.group.save.enums.SalaryPaymentStatus;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.SalaryPaymentMapper;
import com.group.save.repository.SalaryPaymentRepository;
import com.group.save.repository.UnpaidMonthRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SalaryPaymentServiceImpl implements SalaryPaymentService {

    private final SalaryPaymentRepository salaryPaymentRepository;
    private final UserRepository userRepository;
    private final SalaryPaymentMapper mapper;
    private final SalaryPaymentPdfService pdfService;
    private final UnpaidMonthRepository unpaidMonthRepository;

    public SalaryPaymentServiceImpl(
            SalaryPaymentRepository salaryPaymentRepository,
            UserRepository userRepository,
            SalaryPaymentMapper mapper, SalaryPaymentPdfService pdfService, UnpaidMonthRepository unpaidMonthRepository
    ) {
        this.salaryPaymentRepository = salaryPaymentRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.pdfService = pdfService;
        this.unpaidMonthRepository = unpaidMonthRepository;
    }

    @Override
    public SalaryPaymentResponseDto create(
            SalaryPaymentRequestDto request,
            Long adminId
    ) {
        validateSalaryPayment(request);
        
        User user = findUserById(request.getUserId());

        User admin = findAdminById(adminId);

        if (unpaidMonthRepository.existsByUserIdAndMonth(
                user.getId(),
                request.getSalaryMonth()
        )) {
            throw new BadRequestException(
                    "Cet utilisateur est déjà marqué comme non-payé pour ce mois."
            );
        }

        if (salaryPaymentRepository
                .existsByUserIdAndSalaryMonth(
                        request.getUserId(),
                        request.getSalaryMonth()
                )) {

            throw new BadRequestException(
                    "Le salaire de cet utilisateur pour ce mois existe déjà"
            );
        }

        BigDecimal deduction = request.getDeduction() == null
                ? BigDecimal.ZERO
                : request.getDeduction();

        BigDecimal indemnity = request.getIndemnity() == null
                ? BigDecimal.ZERO
                : request.getIndemnity();

        /*
         * net = brut - retenues + indemnités
         */
        BigDecimal netAmount = request.getGrossAmount()
                .subtract(deduction)
                .add(indemnity);

        if (netAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException(
                    "Le montant net ne peut pas être négatif"
            );
        }


        SalaryPayment payment = new SalaryPayment();

        payment.setReference(generateReference());
        payment.setUser(user);
        payment.setAdmin(admin);
        payment.setSalaryMonth(request.getSalaryMonth());
        payment.setGrossAmount(request.getGrossAmount());
        payment.setDeduction(deduction);
        payment.setIndemnity(indemnity);
        payment.setNetAmount(netAmount);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setDescription(request.getDescription());
        payment.setNotes(request.getNotes());
        payment.setPaymentDate(request.getPaymentDate());

        payment.setStatus(SalaryPaymentStatus.PENDING);

        SalaryPayment saved =
                salaryPaymentRepository.save(payment);

        return mapper.toDto(saved);
    }

    @Override
    public SalaryPaymentResponseDto update(
            UUID publicId,
            SalaryPaymentRequestDto request
    ) {

        validateSalaryPayment(request);

        SalaryPayment payment = findSalaryPaymentByPublicId(publicId);

        User user = findUserById(request.getUserId());

        BigDecimal deduction = request.getDeduction() == null
                ? BigDecimal.ZERO
                : request.getDeduction();

        BigDecimal indemnity = request.getIndemnity() == null
                ? BigDecimal.ZERO
                : request.getIndemnity();

        BigDecimal netAmount = request.getGrossAmount()
                .subtract(deduction)
                .add(indemnity);

        if (unpaidMonthRepository.existsByUserIdAndMonth(
                user.getId(),
                request.getSalaryMonth()
        )) {
            throw new BadRequestException(
                    "Cet utilisateur est déjà marqué comme non payé pour ce mois."
            );
        }

        if (salaryPaymentRepository
                .existsByUserIdAndSalaryMonthAndPublicIdNot(
                        request.getUserId(),
                        request.getSalaryMonth(),
                        publicId
                )) {

            throw new BadRequestException(
                    "Le salaire de cet utilisateur pour ce mois existe déjà"
            );
        }

        if (netAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException(
                    "Le montant net ne peut pas être négatif"
            );
        }

        payment.setUser(user);
        payment.setSalaryMonth(request.getSalaryMonth());
        payment.setGrossAmount(request.getGrossAmount());
        payment.setDeduction(deduction);
        payment.setIndemnity(indemnity);
        payment.setNetAmount(netAmount);
        payment.setPaymentDate(request.getPaymentDate());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setDescription(request.getDescription());
        payment.setNotes(request.getNotes());

        payment.setUpdatedAt(
                LocalDateTime.now()
        );

        SalaryPayment updated =
                salaryPaymentRepository.save(payment);

        return mapper.toDto(updated);
    }

    @Override
    public SalaryPaymentResponseDto updateStatus(UUID publicId, SalaryPaymentStatus status) {
        SalaryPayment payment = findSalaryPaymentByPublicId(publicId);

        payment.setStatus(status);

        return mapper.toDto(salaryPaymentRepository.save(payment));
    }

    @Override
    @Transactional
    public SalaryPaymentResponseDto findByPublicId(UUID publicId) {

        SalaryPayment payment =
                salaryPaymentRepository.findByPublicId(publicId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Paiement introuvable"
                                )
                        );

        return mapper.toDto(payment);
    }

    @Override
    public List<SalaryPaymentResponseDto> findAll() {

        return salaryPaymentRepository.findAll()
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<SalaryPaymentResponseDto> findByUser(Long userId) {

        return salaryPaymentRepository.findByUserId(userId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<SalaryPaymentResponseDto> findByMonth(
            YearMonth month
    ) {

        return salaryPaymentRepository.findBySalaryMonth(month)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<SalaryPaymentResponseDto> getPaymentsByStatus(SalaryPaymentStatus status) {
        return salaryPaymentRepository.findByStatus(status)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<UserPaymentCountDto> countPaymentsByUser() {
        return salaryPaymentRepository.countPaymentsByUser();
    }

    @Override
    public List<PaymentCountByYearDto> countPaymentsByYear() {
        return salaryPaymentRepository.countPaymentsByYear()
                .stream()
                .map(this::mapToPaymentCountByYearDto)
                .toList();
    }

    @Override
    public List<SalaryPaymentResponseDto> findAllByYear(int year) {
        YearMonth startMonth = YearMonth.of(year, 1);
        YearMonth endMonth = YearMonth.of(year, 12);

        return salaryPaymentRepository
                .findAllByYear(startMonth, endMonth)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal sumAllNetAmount() {
        return salaryPaymentRepository.sumAllNetAmount();
    }

    @Override
    public BigDecimal sumNetAmountByYear(int year) {
        YearMonth startMonth = YearMonth.of(year, 1);
        YearMonth endMonth = YearMonth.of(year, 12);

        return salaryPaymentRepository.sumNetAmountByYear(
                startMonth,
                endMonth
        );
    }

    @Override
    public BigDecimal sumNetAmountByMonth(int year, int month) {
        YearMonth salaryMonth = YearMonth.of(year, month);

        return salaryPaymentRepository.sumNetAmountByMonth(
                salaryMonth
        );
    }

    @Override
    public long countPendingPaymentsUser(Long userId) {
        return salaryPaymentRepository.countByUser_IdAndStatus(userId, SalaryPaymentStatus.PENDING);
    }

    @Override
    public long countPendingPayments() {
        return salaryPaymentRepository.countByStatus(SalaryPaymentStatus.PENDING);
    }

    /**
     * Génère le PDF du payment
     */
    @Override
    public byte[] exportPdf(UUID paymentPublicId) throws Exception {
        SalaryPayment salaryPayment = findSalaryPaymentByPublicId(paymentPublicId);

        return pdfService.generate(mapper.toDto(salaryPayment));
    }

    @Override
    public void delete(UUID publicId) {

        SalaryPayment payment =
                salaryPaymentRepository.findByPublicId(publicId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Paiement introuvable"
                                )
                        );

        salaryPaymentRepository.delete(payment);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateSalaryPayment(SalaryPaymentRequestDto dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données du prêt sont obligatoires."
            );
        }

        if (dto.getGrossAmount() == null) {
            throw new BadRequestException(
                    "Le salaire brut est obligatoire."
            );
        }

        if (dto.getSalaryMonth() == null) {
            throw new BadRequestException(
                    "Le mois est obligatoire."
            );
        }


        if (dto.getPaymentDate() == null) {
            throw new BadRequestException(
                    "La date est obligatoire."
            );
        }

        if (dto.getPaymentMethod() == null) {
            throw new BadRequestException(
                    "Le type de paiement est obligatoire."
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String generateReference() {

        return "SAL-" +
                YearMonth.now().toString().replace("-", "") +
                "-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }


    private PaymentCountByYearDto mapToPaymentCountByYearDto(Object[] obj) {
        return new PaymentCountByYearDto(
                (Integer) obj[0],
                (Long) obj[1]
        );
    }


    private SalaryPayment findSalaryPaymentById(Long paymentId) {
        if (paymentId == null) {
            throw new BadRequestException(
                    "L'identifiant du paiement est obligatoire."
            );
        }

        return salaryPaymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paiement introuvable."
                        )
                );
    }

    private SalaryPayment findSalaryPaymentByPublicId(UUID publicId) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du paiement est obligatoire."
            );
        }

        return salaryPaymentRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paiement introuvable."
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

    private User findAdminById(Long adminId) {
        if (adminId == null) {
            throw new BadRequestException(
                    "L'identifiant de l'administrateur est obligatoire."
            );
        }

        return userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Administrateur introuvable."
                        )
                );
    }

}
