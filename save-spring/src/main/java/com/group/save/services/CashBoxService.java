package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.CashBox;
import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CashBoxService {

    // CREATE
    CashBoxResponseDto createCashBox(CashBoxRequestDto dto, Long userId);

    // READ
    List<CashBoxResponseDto> getAllCashBox();

    // GET
    CashBoxResponseDto getCashBoxByPublicId(UUID publicId);

    // GET
    List<CashBoxResponseDto> getCashBoxesByNature(CashBoxNature cashBoxNature);

    // UPDATE
    CashBoxResponseDto updateCashBox(UUID publicId, CashBoxRequestDto dto, Long userId);

    // GET
    BigDecimal cashBoxTotalByType(CashBoxType cashBoxType);

    // GET
    BigDecimal cashBoxTotalByTypeAutre(CashBoxType cashBoxType);

    // GET
    BigDecimal cashBoxTotal();

    // GET
    BigDecimal cashBoxTotalByNature(CashBoxNature cashBoxNature);

    // GET
    BigDecimal registerNetTotal();

    // GET
    BigDecimal totalBank();

    // GET
    List<CashBoxTypeCountDto> getCountCashBoxType();

    // GET
    List<CashBoxNatureCountDto> getCountCashBoxNature(CashBoxType cashBoxType);

    // GET
    RecipeCashBoxDto calculateRecipeCashBox();
    // DELETE
    void deleteCashBox(UUID publicId);

    void saveHistory(
            CashBox cashBox,
            String operation,
            CashBoxSnapshot before,
            CashBoxSnapshot after,
            Long actorUserId
    );

    List<CashBoxHistoryResponseDto> getHistory(UUID publicId);
    List<CashBoxHistoryResponseDto> getAllHistory();
}
