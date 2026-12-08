package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.Card;
import com.group.save.entity.Deposit;
import com.group.save.entity.DepositHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DepositService {
    // CREATE
    DepositResponseDto createDeposit(DepositRequestDto dto, Long userId);

    // READ
    List< DepositResponseDto> getAllDeposits();

    // GET
    DepositResponseDto getDepositByPublicId(UUID publicId);

    // UPDATE
    DepositResponseDto updateDeposit(UUID publicId, DepositRequestDto dto, Long userId);

    // GET
    List<CustomerDepositsCountDto> countCardByCustomerWithDeposit();

    // GET
    public List<DepositsByCardCountDto> countDepositsByCardAndCustomer(UUID customerPublicId);

    // GET
    public BigDecimal calculateCardTotal(Long cardId);

    // GET
    void updateCardAmountTotal(Card card);

    // GET
    List<DepositResponseDto> getDepositsByCard(UUID cardPublicId);

    // GET
    List<DepositCountByCustomerDTO> countDepositsByCustomer();

    // GET
    List<TableDepositDto> getTableDeposit(UUID depositPublicId);

    void saveHistory(
            Deposit deposit,
            String operation,
            DepositSnapshot before,
            DepositSnapshot after,
            Long actorUserId
    );

    List<DepositHistoryResponseDto> getHistory(UUID publicId);

    List<DepositHistoryResponseDto> getAllHistory();

    // GET
    public byte[] exportPdf(UUID cardPublicId) throws Exception;
    // DELETE
    void deleteDeposit(UUID publicId);
}
