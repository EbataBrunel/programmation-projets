package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.enums.LoanRequestStatus;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface LoanRequestService {

    LoanRequestResponseDto createLoanRequest(
            LoanRequestCreateDto dto
    );

    LoanRequestResponseDto getById(
            Long id
    );

    LoanRequestResponseDto getByPublicId(
            UUID publicId
    );

    List<LoanRequestResponseDto> getAll();

    List<LoanRequestResponseDto> getByCustomer(
            Long customerId
    );

    List<LoanRequestResponseDto> getByStatus(
            LoanRequestStatus status
    );

    Long countByCustomerAndStatus(
            Long customerId
    );

    boolean canCustomerRequestLoan(Long customerId);

    // GET
    List<CustomerLoanRequestCountDto> countLoanRequestsByCustomer();

    void cancelLoanRequestStatus(
            UUID publicId
    );

    void processLoanRequestStatus(
            LoanRequestStatus status,
            Long adminId,
            UUID publicId
    );

    LoanRequestResponseDto processLoanRequest(
            LoanRequestProcessDto dto,
            Long adminId,
            UUID publicId
    );

    List<LoanRequestResponseDto> getByStatusAndYear(
            LoanRequestStatus status,
            int year
    );

    List<YearMonth> getLoanRequestMonths(Long id);

    List<LoanRequestResponseDto> getAcceptedLoanRequests();

    List<LoanRequestYearCountDto> countLoanRequestByYear();

    BigDecimal sumAmount();

    BigDecimal sumTotalAmount();

    BigDecimal sumTotalPayment();

    LoanRequestStatisticsDto getStatistics();

    Long countLoanRequestByCustomerAndStatus(
            Long customerId
    );

    void updateFinished(UUID publicId, boolean finished);

    // DELETE
    void deleteLoanRequest(UUID publicId);

    byte[] exportPdf(UUID paymentPublicId) throws Exception;
}