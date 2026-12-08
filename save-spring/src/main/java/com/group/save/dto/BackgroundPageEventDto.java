package com.group.save.dto;

import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.*;

public class BackgroundPageEventDto extends PdfPageEventHelper {
    private final Color backgroundColor = new Color(220, 230, 245);

    @Override
    public void onEndPage(PdfWriter writer, Document document) {

        PdfContentByte canvas = writer.getDirectContentUnder();

        canvas.saveState();

        canvas.setColorFill(backgroundColor);

        canvas.rectangle(
                0,
                0,
                document.getPageSize().getWidth(),
                document.getPageSize().getHeight()
        );

        canvas.fill();

        canvas.restoreState();
    }
}
