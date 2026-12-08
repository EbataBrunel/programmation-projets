package com.group.save.services;

import com.group.save.dto.CardResponseDto;
import com.group.save.dto.TableDepositDto;
import com.lowagie.text.pdf.PdfPTable;
import com.group.save.entity.Setting;

import java.util.List;

public interface DepositPdfService {

    public byte[] generate(List<TableDepositDto> deposits, CardResponseDto card) throws Exception;
    public PdfPTable createHeader(Setting setting) throws Exception;
    public void addHeader(PdfPTable table, String text);
}
