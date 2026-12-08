package com.group.save.services;

import com.group.save.dto.LoanRequestResponseDto;

public interface LoanRequestPdfService {

    byte[] generate(
            LoanRequestResponseDto dto
    ) throws Exception;
}