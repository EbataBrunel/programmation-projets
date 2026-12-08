package com.group.save.mapper;

import com.group.save.dto.LoanRequestCreateDto;
import com.group.save.dto.LoanRequestResponseDto;
import com.group.save.entity.Customer;
import com.group.save.entity.LoanRequest;
import org.springframework.stereotype.Component;

@Component
public class LoanRequestMapper {

    public LoanRequest toEntity(LoanRequestCreateDto dto, Customer customer){

        LoanRequest request = new LoanRequest();

        request.setCustomer(customer);
        request.setAmount(dto.getAmount());
        request.setDurationMonths(dto.getDurationMonths());
        request.setReason(dto.getReason());

        return request;
    }

    public LoanRequestResponseDto toDto(LoanRequest loanRequest) {

        LoanRequestResponseDto dto = new LoanRequestResponseDto();

        dto.setId(loanRequest.getId());
        dto.setPublicId(loanRequest.getPublicId());

        if (loanRequest.getCustomer() != null) {
            dto.setCustomerPublicId(
                    loanRequest.getCustomer().getPublicId()
            );

            if (loanRequest.getCustomer() != null) {
                dto.setCustomerLastName(
                        loanRequest.getCustomer().getLastName()
                );

                dto.setCustomerFirstName(
                        loanRequest.getCustomer().getFirstName()
                );
            }
        }

        dto.setAmount(loanRequest.getAmount());
        dto.setDurationMonths(loanRequest.getDurationMonths());
        dto.setReason(loanRequest.getReason());

        dto.setStartDate(loanRequest.getStartDate());
        dto.setEndDate(loanRequest.getEndDate());
        dto.setMonthlyPayment(loanRequest.getMonthlyPayment());

        dto.setStatus(loanRequest.getStatus());

        dto.setCreatedAt(loanRequest.getCreatedAt());
        dto.setProcessedAt(loanRequest.getProcessedAt());

        if (loanRequest.getAdmin() != null) {

            dto.setAdminPublicId(
                    loanRequest.getAdmin().getPublicId()
            );

            if (loanRequest.getAdmin().getProfile() != null) {
                dto.setAdminLastName(
                        loanRequest.getAdmin().getProfile().getLastName()
                );

                dto.setAdminFirstName(
                        loanRequest.getAdmin().getProfile().getFirstName()
                );
            }
        }

        dto.setAdminComment(loanRequest.getAdminComment());
        dto.setInterestRate(loanRequest.getInterestRate());
        dto.setTotalAmount(loanRequest.getTotalAmount());
        dto.setTotalPayment(loanRequest.getTotalPayment());
        dto.setFinished(loanRequest.getFinished());

        return dto;
    }
}