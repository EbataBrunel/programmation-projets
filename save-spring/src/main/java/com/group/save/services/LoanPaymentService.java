package com.group.save.services;

import com.group.save.dto.LoanPaymentCountDto;
import com.group.save.dto.LoanPaymentHistoryResponseDto;
import com.group.save.dto.LoanPaymentRequestDto;
import com.group.save.dto.LoanPaymentResponseDto;
import com.group.save.entity.LoanPayment;
import com.group.save.entity.User;

import java.util.List;
import java.util.UUID;

public interface LoanPaymentService {

    LoanPaymentResponseDto createLoanPayment(LoanPaymentRequestDto dto, Long admin);

    List<LoanPaymentResponseDto> getAll();

    LoanPaymentResponseDto findByPublicId(UUID publicId);

    List<LoanPaymentResponseDto> findByLoanRequest(Long loanRequestId);

    LoanPaymentResponseDto process(UUID publicId, Long adminId);

    List<LoanPaymentCountDto> getCountLoanPaymentByLoanRequest();

    LoanPaymentResponseDto updateLoanPayment(LoanPaymentRequestDto dto, UUID publicId, Long adminId);

    void deleteLoanPayment(UUID publicId, Long adminId);

    void saveHistory(
            LoanPayment payment,
            String operation,
            LoanPaymentSnapshot before,
            LoanPaymentSnapshot after,
            Long actorAdminId);

    List<LoanPaymentHistoryResponseDto> getHistory(UUID publicId);
    List<LoanPaymentHistoryResponseDto> getAllHistory();
}
