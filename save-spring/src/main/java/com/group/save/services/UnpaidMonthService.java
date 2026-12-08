package com.group.save.services;

import com.group.save.dto.*;
import com.group.save.entity.UnpaidMonth;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface UnpaidMonthService {

    // POST
    UnpaidMonthResponseDto createUnpaidMonth(UnPaidMonthRequestDto dto, Long adminId);

    // GET
    UnpaidMonthResponseDto getByPublicId(UUID publicId);

    // GET
    List<UnpaidMonthResponseDto> getAll();

    // GET
    List<UnpaidMonthResponseDto> getByUser(UUID userPublicId);

    // GET
    List<UnpaidMonthResponseDto> getByMonth(YearMonth month);

    // PUT
    UnpaidMonthResponseDto updateUnpaidMonth(UnPaidMonthRequestDto dto, Long adminId, UUID publicId);

    //
    List<UnpaidMonthCountDto> countUnpaidMonthsByMonth();

    // GET
    List<UserUnpaidMonthCountDto> countUnpaidMonthsByUser();
    // GET
    void deleteUnpaidMonth(UUID publicId);
}
