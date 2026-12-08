package com.group.save.services;

import com.group.save.dto.ContractRequestDto;
import com.group.save.dto.ContractResponseDto;
import com.group.save.dto.UserContractCountDto;
import com.group.save.dto.UserResponseDto;
import com.group.save.enums.ContractStatus;
import com.group.save.enums.ContractType;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface ContractService {

    // POST
    ContractResponseDto createContract(
            ContractRequestDto dto,
            Long adminId
    );

    // GET
    ContractResponseDto getByPublicId(UUID publicId);

    // GET
    List<ContractResponseDto> getAll();

    // GET
    List<ContractResponseDto> getByUser(UUID userPublicId);

    // GET
    List<ContractResponseDto> getByContractType(ContractType contractType);

    // PUT
    ContractResponseDto updateContract(
            ContractRequestDto dto,
            Long adminId,
            UUID publicId
    );

    // GET
    void deleteContract(UUID publicId);

    // GET
    List<YearMonth> getContractMonths(UUID contractPublicId);

    // GET
    List<UserContractCountDto> countContractsByUser();

    // GET
    ContractStatus getContractStatus(LocalDate endDate);

    // GET
    List<ContractResponseDto> getContractsByTypeWithStatus(
            ContractType contractType
    );

    // GET
    ContractResponseDto getContractByUserAndMonth(
            Long userId,
            YearMonth month
    );

    // GET
    boolean hasActiveContract(Long userId);

    // GET
    List<UserResponseDto> findUsersWithActiveContract();

    byte[] exportPdf(UUID contractPublicId) throws Exception;
}