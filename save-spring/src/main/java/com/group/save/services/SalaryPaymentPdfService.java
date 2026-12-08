package com.group.save.services;


import com.group.save.dto.SalaryPaymentResponseDto;
import com.group.save.entity.SalaryPayment;
import com.group.save.entity.Setting;
import com.lowagie.text.pdf.PdfPTable;

public interface SalaryPaymentPdfService {
    public byte[] generate(SalaryPaymentResponseDto dto) throws Exception;
    public PdfPTable createHeader(Setting setting) throws Exception;
    public void addHeader(PdfPTable table, String text);
}
