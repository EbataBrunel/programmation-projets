
package com.group.save.services;

import com.group.save.entity.LoanPayment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LoanPaymentSnapshot(
        UUID publicId,
        Long loanRequestId,
        BigDecimal amount,
        String month,
        String comment,
        LocalDate paymentDate,
        Long adminId,
        LocalDateTime createdAt
) {
    public static LoanPaymentSnapshot from(LoanPayment payment) {
        if (payment == null) {
            return null;
        }

        return new LoanPaymentSnapshot(
                payment.getPublicId(),
                payment.getLoanRequest() != null
                        ? payment.getLoanRequest().getId()
                        : null,
                payment.getAmount(),
                payment.getMonth() != null
                        ? payment.getMonth().toString()
                        : null,
                payment.getComment(),
                payment.getPaymentDate(),
                payment.getAdmin() != null
                        ? payment.getAdmin().getId()
                        : null,
                payment.getCreatedAt()
        );
    }
}
