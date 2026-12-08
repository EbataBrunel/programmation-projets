package com.group.save.mapper;

import com.group.save.dto.ContractRequestDto;
import com.group.save.dto.ContractResponseDto;
import com.group.save.entity.Contract;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ContractMapper {

    public Contract toEntity(ContractRequestDto dto, User user, User admin){

        Contract contract = new Contract();

        contract.setStartDate(dto.getStartDate());
        contract.setEndDate(dto.getEndDate());
        contract.setContractType(dto.getContractType());
        contract.setMonthlySalary(dto.getMonthlySalary());
        contract.setUser(user);
        contract.setAdmin(admin);

        return  contract;

    }

    public ContractResponseDto toDto(Contract contract){
        ContractResponseDto dto = new ContractResponseDto();

        dto.setId(contract.getId());
        dto.setPublicId(contract.getPublicId());
        dto.setContractType(contract.getContractType());
        dto.setUserId(contract.getUser().getId());
        dto.setUserFirstName(contract.getUser().getProfile().getFirstName());
        dto.setUserLastName(contract.getUser().getProfile().getLastName());
        dto.setMonthlySalary(contract.getMonthlySalary());
        dto.setStartDate(contract.getStartDate());
        dto.setEndDate(contract.getEndDate());
        dto.setAdminId(contract.getAdmin().getId());
        dto.setAdminFirstName(contract.getAdmin().getProfile().getFirstName());
        dto.setAdminLastName(contract.getAdmin().getProfile().getLastName());
        dto.setCreatedAt(contract.getCreatedAt());

        return dto;
    }
}
