package com.group.save.mapper;

import com.group.save.dto.LoanPaymentRequestDto;
import com.group.save.dto.LoanPaymentResponseDto;
import com.group.save.entity.LoanPayment;
import com.group.save.entity.LoanRequest;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class LoanPaymentMapper {

    public LoanPayment toEntity(LoanPaymentRequestDto dto, LoanRequest loanRequest, User admin){

        LoanPayment loanPayment = new LoanPayment();

        loanPayment.setLoanRequest(loanRequest);
        loanPayment.setAmount(dto.getAmount());
        loanPayment.setPaymentDate(dto.getPaymentDate());
        loanPayment.setMonth(dto.getMonth());
        loanPayment.setComment(dto.getComment());
        loanPayment.setAdmin(admin);

        return  loanPayment;
    }

    public LoanPaymentResponseDto toDto(LoanPayment loanPayment){

        LoanPaymentResponseDto dto = new LoanPaymentResponseDto();

        dto.setId(loanPayment.getId());
        dto.setPublicId(loanPayment.getPublicId());
        dto.setLoanRequestId(loanPayment.getLoanRequest().getId());
        dto.setLoanCustomerLastName(loanPayment.getLoanRequest().getCustomer().getLastName());
        dto.setLoanCustomerFirstName(loanPayment.getLoanRequest().getCustomer().getFirstName());
        dto.setAmount(loanPayment.getAmount());
        dto.setMonth(loanPayment.getMonth());
        dto.setComment(loanPayment.getComment());
        dto.setAdminId(loanPayment.getAdmin().getId());
        dto.setAdminLastName(loanPayment.getAdmin().getProfile().getLastName());
        dto.setAdminFirstName(loanPayment.getAdmin().getProfile().getFirstName());
        dto.setCreatedAt(loanPayment.getCreatedAt());
        dto.setPaymentDate(loanPayment.getPaymentDate());

        return  dto;
    }
}
