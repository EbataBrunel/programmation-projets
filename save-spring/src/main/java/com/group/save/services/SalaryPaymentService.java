package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.enums.SalaryPaymentStatus;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface SalaryPaymentService {

    // POST
    SalaryPaymentResponseDto create(
            SalaryPaymentRequestDto request,
            Long adminId
    );

    // UPDATE
    SalaryPaymentResponseDto update(
            UUID publicId,
            SalaryPaymentRequestDto request
    );

    // UPDATE
    SalaryPaymentResponseDto updateStatus(UUID publicId, SalaryPaymentStatus status);

    // GET
    SalaryPaymentResponseDto findByPublicId(UUID publicId);

    // GET
    List<SalaryPaymentResponseDto> findAll();

    // GET
    List<SalaryPaymentResponseDto> findByUser(Long userId);

    // GET
    List<SalaryPaymentResponseDto> findByMonth(YearMonth month);

    // GET
    List<SalaryPaymentResponseDto> getPaymentsByStatus(SalaryPaymentStatus status);

    // GET
    List<UserPaymentCountDto> countPaymentsByUser();

    // GET
    public List<PaymentCountByYearDto> countPaymentsByYear();

    // GET
    List<SalaryPaymentResponseDto> findAllByYear(int year);

    //GET
    BigDecimal sumAllNetAmount();

    //GET
    BigDecimal sumNetAmountByYear(int year);

    //GET
    BigDecimal sumNetAmountByMonth(int year, int month);

    // GET
    long countPendingPaymentsUser(Long userId);

    // GET
    long countPendingPayments();

    // GET
    byte[] exportPdf(UUID paymentPublicId) throws Exception;

    // GET
    void delete(UUID publicId);
}
