package com.group.save.mapper;


import com.group.save.dto.SalaryPaymentRequestDto;
import com.group.save.dto.SalaryPaymentResponseDto;
import com.group.save.entity.SalaryPayment;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class SalaryPaymentMapper {

    public SalaryPayment toEntity(SalaryPaymentRequestDto dto, User user, User admin){
        SalaryPayment salaryPayment = new SalaryPayment();

        salaryPayment.setGrossAmount(dto.getGrossAmount());
        salaryPayment.setDeduction(dto.getDeduction());
        salaryPayment.setIndemnity(dto.getIndemnity());
        salaryPayment.setDescription(dto.getDescription());
        salaryPayment.setNotes(dto.getNotes());
        salaryPayment.setSalaryMonth(dto.getSalaryMonth());
        salaryPayment.setPaymentMethod(dto.getPaymentMethod());
        salaryPayment.setUser(user);
        salaryPayment.setAdmin(admin);

        return  salaryPayment;
    }

    public SalaryPaymentResponseDto toDto(SalaryPayment payment) {

        SalaryPaymentResponseDto response = new SalaryPaymentResponseDto();

        response.setId(payment.getId());
        response.setPublicId(payment.getPublicId());
        response.setReference(payment.getReference());

        if (payment.getUser() != null) {
            response.setUserId(payment.getUser().getId());

            // Adapte selon ton entité User
            response.setUserName(
                    payment.getUser().getProfile().getFirstName()
                            + " "
                            + payment.getUser().getProfile().getLastName()
            );
        }

        if (payment.getAdmin() != null) {
            response.setAdminId(payment.getAdmin().getId());

            response.setAdminName(
                    payment.getAdmin().getProfile().getFirstName()
                            + " "
                            + payment.getAdmin().getProfile().getLastName()
            );
        }

        response.setSalaryMonth(payment.getSalaryMonth());
        response.setGrossAmount(payment.getGrossAmount());
        response.setDeduction(payment.getDeduction());
        response.setIndemnity(payment.getIndemnity());
        response.setNetAmount(payment.getNetAmount());
        response.setPaymentDate(payment.getPaymentDate());
        response.setStatus(payment.getStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setDescription(payment.getDescription());
        response.setNotes(payment.getNotes());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());

        return response;
    }
}