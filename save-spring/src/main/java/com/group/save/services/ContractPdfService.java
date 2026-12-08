package com.group.save.services;

import com.group.save.dto.ContractResponseDto;

public interface ContractPdfService {

    byte[] generate( ContractResponseDto dto ) throws Exception;
}
