package com.group.save.services;

import com.group.save.dto.BackgroundPageEventDto;
import com.group.save.dto.CardResponseDto;
import com.group.save.dto.TableDepositDto;
import com.group.save.entity.Setting;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.repository.SettingRepository;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DepositPdfServiceImpl implements DepositPdfService {

    @Value("${app.backend.url}")
    private String backendUrl;

    private final SettingRepository settingRepository;

    /*
     * =========================================================
     * COULEURS
     * =========================================================
     */

    private static final Color BLUE =
            new Color(31, 78, 121);

    private static final Color LIGHT_BLUE =
            new Color(230, 238, 247);

    private static final Color VERY_LIGHT_BLUE =
            new Color(245, 248, 252);

    private static final Color BORDER =
            new Color(200, 210, 220);

    private static final Color DARK_GRAY =
            new Color(70, 70, 70);

    private static final Color WHITE =
            Color.WHITE;

    private static final Color DARK_RED =
            new Color(139, 0, 0);

    /*
     * VERT POUR LA VALEUR À RETIRER
     */
    private static final Color GREEN =
            new Color(0, 128, 0);

    /*
     * =========================================================
     * FONTS
     * =========================================================
     */

    private static final Font COMPANY_FONT =
            new Font(
                    Font.HELVETICA,
                    15,
                    Font.BOLD,
                    BLUE
            );

    /*
     * Titre légèrement réduit pour garder
     * tout le document sur une seule page
     */
    private static final Font TITLE_FONT =
            new Font(
                    Font.HELVETICA,
                    14,
                    Font.BOLD,
                    BLUE
            );

    private static final Font INFO_LABEL_FONT =
            new Font(
                    Font.HELVETICA,
                    8,
                    Font.BOLD,
                    DARK_GRAY
            );

    private static final Font INFO_FONT =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.NORMAL,
                    Color.BLACK
            );

    private static final Font TABLE_HEADER_FONT =
            new Font(
                    Font.HELVETICA,
                    8,
                    Font.BOLD,
                    WHITE
            );

    private static final Font TABLE_FONT =
            new Font(
                    Font.HELVETICA,
                    8,
                    Font.NORMAL,
                    Color.BLACK
            );

    private static final Font TOTAL_FONT =
            new Font(
                    Font.HELVETICA,
                    10,
                    Font.BOLD,
                    BLUE
            );

    /*
     * VALEUR À RETIRER / MONTANT RETIRÉ
     * VERT + GRAS
     */
    private static final Font WITHDRAWAL_VALUE_FONT =
            new Font(
                    Font.HELVETICA,
                    11,
                    Font.BOLD,
                    GREEN
            );

    private static final Font SMALL_FONT =
            new Font(
                    Font.HELVETICA,
                    7,
                    Font.NORMAL,
                    DARK_GRAY
            );

    /*
     * =========================================================
     * CONSTRUCTEUR
     * =========================================================
     */

    public DepositPdfServiceImpl(
            SettingRepository settingRepository
    ) {
        this.settingRepository = settingRepository;
    }

    /*
     * =========================================================
     * GENERATE PDF
     * =========================================================
     */

    @Override
    public byte[] generate(
            List<TableDepositDto> deposits,
            CardResponseDto card
    ) throws Exception {

        ByteArrayOutputStream out =
                new ByteArrayOutputStream();

        /*
         * =====================================================
         * A4 PAYSAGE
         * =====================================================
         */

        Document document =
                new Document(
                        PageSize.A4.rotate(),
                        25,
                        25,
                        20,
                        22
                );

        PdfWriter writer =
                PdfWriter.getInstance(
                        document,
                        out
                );

        /*
         * =====================================================
         * FOND AUTOMATIQUE
         * =====================================================
         */

        writer.setPageEvent(
                new BackgroundPageEventDto()
        );

        document.open();

        /*
         * =====================================================
         * SETTINGS
         * =====================================================
         */

        Setting setting =
                settingRepository
                        .findFirstByOrderByIdAsc()
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Paramètres introuvables"
                                )
                        );

        /*
         * =====================================================
         * HEADER
         * =====================================================
         */

        PdfPTable header =
                createHeader(setting);

        document.add(header);

        /*
         * ESPACE APRÈS LE HEADER
         */
        document.add(
                createSpacer(5)
        );

        /*
         * =====================================================
         * TITRE
         * =====================================================
         */

        PdfPTable titleTable =
                new PdfPTable(1);

        titleTable.setWidthPercentage(100);

        PdfPCell titleCell =
                new PdfPCell();

        titleCell.setBorder(
                Rectangle.NO_BORDER
        );

        titleCell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );

        Paragraph title =
                new Paragraph(
                        "LISTE DES POINTAGES",
                        TITLE_FONT
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        title.setSpacingAfter(3);

        titleCell.addElement(title);

        Paragraph subtitle =
                new Paragraph(
                        "Historique des pointages",
                        new Font(
                                Font.HELVETICA,
                                8,
                                Font.NORMAL,
                                DARK_GRAY
                        )
                );

        subtitle.setAlignment(
                Element.ALIGN_CENTER
        );

        titleCell.addElement(subtitle);

        titleTable.addCell(titleCell);

        document.add(titleTable);

        /*
         * ESPACE APRÈS LE TITRE
         */
        document.add(
                createSpacer(7)
        );

        /*
         * =====================================================
         * INFORMATIONS CLIENT + CARTE
         * =====================================================
         */

        PdfPTable infoTable =
                new PdfPTable(2);

        infoTable.setWidthPercentage(100);

        infoTable.setWidths(
                new float[]{1, 1}
        );

        /*
         * CLIENT
         */

        PdfPCell clientCell =
                createInfoCell();

        clientCell.addElement(
                createInfoTitle(
                        "INFORMATIONS DU CLIENT"
                )
        );

        String firstName =
                card.getCustomerFirstName() == null
                        ? ""
                        : card.getCustomerFirstName();

        String lastName =
                card.getCustomerLastName() == null
                        ? ""
                        : card.getCustomerLastName();

        clientCell.addElement(
                createInfoLine(
                        "Client",
                        (firstName + " " + lastName).trim()
                )
        );

        infoTable.addCell(clientCell);

        /*
         * CARTE
         */

        PdfPCell cardCell =
                createInfoCell();

        cardCell.addElement(
                createInfoTitle(
                        "INFORMATIONS DE LA CARTE"
                )
        );

        cardCell.addElement(
                createInfoLine(
                        "N° Carte",
                        card.getNumber() == null
                                ? "-"
                                : card.getNumber()
                )
        );

        infoTable.addCell(cardCell);

        document.add(infoTable);

        /*
         * ESPACE APRÈS INFORMATIONS CLIENT/CARTE
         */
        document.add(
                createSpacer(7)
        );

        /*
         * =====================================================
         * MONTANT DE LA CARTE
         * =====================================================
         */

        PdfPTable amountTable =
                new PdfPTable(2);

        amountTable.setWidthPercentage(100);

        amountTable.setWidths(
                new float[]{70, 30}
        );

        PdfPCell amountLabel =
                new PdfPCell(
                        new Phrase(
                                "MONTANT",
                                new Font(
                                        Font.HELVETICA,
                                        10,
                                        Font.BOLD,
                                        WHITE
                                )
                        )
                );

        amountLabel.setBackgroundColor(
                BLUE
        );

        amountLabel.setBorder(
                Rectangle.NO_BORDER
        );

        amountLabel.setPadding(5);

        amountLabel.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        BigDecimal cardAmount =
                card.getAmount() == null
                        ? BigDecimal.ZERO
                        : card.getAmount();

        PdfPCell amountValue =
                new PdfPCell(
                        new Phrase(
                                formatAmount(
                                        cardAmount,
                                        setting.getCurrency()
                                ),
                                TOTAL_FONT
                        )
                );

        amountValue.setBackgroundColor(
                LIGHT_BLUE
        );

        amountValue.setBorder(
                Rectangle.NO_BORDER
        );

        amountValue.setPadding(5);

        amountValue.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        amountTable.addCell(amountLabel);
        amountTable.addCell(amountValue);

        document.add(amountTable);

        /*
         * ESPACE AVANT LES TABLEAUX
         */
        document.add(
                createSpacer(7)
        );

        /*
         * =====================================================
         * TABLEAUX DES POINTAGES
         * =====================================================
         */

        int leftSize =
                (deposits.size() + 1) / 2;

        PdfPTable tablesContainer =
                new PdfPTable(2);

        tablesContainer.setWidthPercentage(100);

        tablesContainer.setWidths(
                new float[]{1, 1}
        );

        /*
         * TABLEAU GAUCHE
         */

        PdfPTable leftTable =
                createDepositTable(
                        deposits,
                        0,
                        leftSize,
                        setting,
                        card
                );

        PdfPCell leftCell =
                new PdfPCell(
                        leftTable
                );

        leftCell.setBorder(
                Rectangle.NO_BORDER
        );

        leftCell.setPadding(0);

        leftCell.setPaddingRight(3);

        /*
         * TABLEAU DROIT
         */

        PdfPTable rightTable =
                createDepositTable(
                        deposits,
                        leftSize,
                        deposits.size(),
                        setting,
                        card
                );

        PdfPCell rightCell =
                new PdfPCell(
                        rightTable
                );

        rightCell.setBorder(
                Rectangle.NO_BORDER
        );

        rightCell.setPadding(0);

        rightCell.setPaddingLeft(3);

        tablesContainer.addCell(leftCell);
        tablesContainer.addCell(rightCell);

        document.add(tablesContainer);

        /*
         * =====================================================
         * ESPACE AVANT LES TOTAUX
         * =====================================================
         */

        document.add(
                createSpacer(8)
        );

        /*
         * =====================================================
         * TOTAL
         * =====================================================
         */

        BigDecimal total =
                BigDecimal.ZERO;

        for (TableDepositDto d : deposits) {

            if (d.getAmount() != null) {

                total =
                        total.add(
                                d.getAmount()
                        );
            }
        }

        PdfPTable totalTable =
                new PdfPTable(2);

        totalTable.setWidthPercentage(100);

        totalTable.setWidths(
                new float[]{70, 30}
        );

        PdfPCell totalLabel =
                new PdfPCell(
                        new Phrase(
                                "MONTANT TOTAL",
                                new Font(
                                        Font.HELVETICA,
                                        10,
                                        Font.BOLD,
                                        WHITE
                                )
                        )
                );

        totalLabel.setBackgroundColor(
                BLUE
        );

        totalLabel.setBorder(
                Rectangle.NO_BORDER
        );

        totalLabel.setPadding(5);

        totalLabel.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        PdfPCell totalValue =
                new PdfPCell(
                        new Phrase(
                                formatAmount(
                                        total,
                                        setting.getCurrency()
                                ),
                                TOTAL_FONT
                        )
                );

        totalValue.setBackgroundColor(
                LIGHT_BLUE
        );

        totalValue.setBorder(
                Rectangle.NO_BORDER
        );

        totalValue.setPadding(5);

        totalValue.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        totalTable.addCell(totalLabel);
        totalTable.addCell(totalValue);

        document.add(totalTable);

        /*
         * ESPACE ENTRE LES TOTAUX
         */
        document.add(
                createSpacer(5)
        );

        /*
         * =====================================================
         * MONTANT RETENU
         * =====================================================
         */

        BigDecimal retainedAmount =
                calculateRetainedAmount(card);

        PdfPTable retainedTable =
                new PdfPTable(2);

        retainedTable.setWidthPercentage(100);

        retainedTable.setWidths(
                new float[]{70, 30}
        );

        PdfPCell retainedLabel =
                new PdfPCell(
                        new Phrase(
                                "MONTANT RETENU",
                                new Font(
                                        Font.HELVETICA,
                                        10,
                                        Font.BOLD,
                                        WHITE
                                )
                        )
                );

        retainedLabel.setBackgroundColor(
                BLUE
        );

        retainedLabel.setBorder(
                Rectangle.NO_BORDER
        );

        retainedLabel.setPadding(5);

        retainedLabel.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        PdfPCell retainedValue =
                new PdfPCell(
                        new Phrase(
                                formatAmount(
                                        retainedAmount,
                                        setting.getCurrency()
                                ),
                                TOTAL_FONT
                        )
                );

        retainedValue.setBackgroundColor(
                LIGHT_BLUE
        );

        retainedValue.setBorder(
                Rectangle.NO_BORDER
        );

        retainedValue.setPadding(5);

        retainedValue.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        retainedTable.addCell(retainedLabel);
        retainedTable.addCell(retainedValue);

        document.add(retainedTable);

        /*
         * ESPACE AVANT VALEUR À RETIRER
         */
        document.add(
                createSpacer(6)
        );

        /*
         * =====================================================
         * MONTANT RETIRÉ / VALEUR À RETIRER
         * =====================================================
         */

        BigDecimal amountToDisplay =
                calculateAmountToDisplay(card);

        String withdrawalLabelText;

        if (Boolean.TRUE.equals(card.getWithdrawn())) {

            withdrawalLabelText =
                    "MONTANT RETIRE";

        } else {

            withdrawalLabelText =
                    "VALEUR A RETIRER";
        }

        PdfPTable withdrawalTable =
                new PdfPTable(2);

        withdrawalTable.setWidthPercentage(100);

        withdrawalTable.setWidths(
                new float[]{70, 30}
        );

        /*
         * LABEL
         */

        PdfPCell withdrawalLabel =
                new PdfPCell(
                        new Phrase(
                                withdrawalLabelText,
                                new Font(
                                        Font.HELVETICA,
                                        10,
                                        Font.BOLD,
                                        WHITE
                                )
                        )
                );

        withdrawalLabel.setBackgroundColor(
                BLUE
        );

        withdrawalLabel.setBorder(
                Rectangle.NO_BORDER
        );

        withdrawalLabel.setPadding(6);

        withdrawalLabel.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        withdrawalLabel.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        /*
         * =====================================================
         * VALEUR EN VERT + GRAS
         * =====================================================
         */

        PdfPCell withdrawalValue =
                new PdfPCell(
                        new Phrase(
                                formatAmount(
                                        amountToDisplay,
                                        setting.getCurrency()
                                ),
                                WITHDRAWAL_VALUE_FONT
                        )
                );

        withdrawalValue.setBackgroundColor(
                LIGHT_BLUE
        );

        withdrawalValue.setBorderColor(
                GREEN
        );

        withdrawalValue.setBorderWidth(
                1.2f
        );

        withdrawalValue.setPadding(6);

        withdrawalValue.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        withdrawalValue.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        withdrawalTable.addCell(
                withdrawalLabel
        );

        withdrawalTable.addCell(
                withdrawalValue
        );

        document.add(withdrawalTable);

        /*
         * =====================================================
         * FOOTER
         * =====================================================
         */

        document.add(
                createSpacer(8)
        );

        Paragraph footer =
                new Paragraph(
                        "Document généré automatiquement par "
                                + safe(
                                setting.getNameApp()
                        )
                                + " • "
                                + "Merci pour votre confiance.",
                        SMALL_FONT
                );

        footer.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(footer);

        /*
         * =====================================================
         * FERMETURE
         * =====================================================
         */

        document.close();

        return out.toByteArray();
    }

    /*
     * =========================================================
     * ESPACE ENTRE LES SECTIONS
     * =========================================================
     */

    private Paragraph createSpacer(
            float size
    ) {

        Paragraph spacer =
                new Paragraph(
                        " "
                );

        spacer.setLeading(size);

        spacer.setSpacingBefore(0);

        spacer.setSpacingAfter(0);

        return spacer;
    }

    /*
     * =========================================================
     * CALCUL MONTANT RETENU
     * =========================================================
     */

    private BigDecimal calculateRetainedAmount(
            CardResponseDto card
    ) {

        BigDecimal amount =
                card.getAmount() == null
                        ? BigDecimal.ZERO
                        : card.getAmount();

        BigDecimal maxSpaceRemove =
                card.getMaxSpaceRemove() == null
                        ? BigDecimal.ZERO
                        : BigDecimal.valueOf(
                        card.getMaxSpaceRemove()
                );

        if (Boolean.TRUE.equals(card.getFinished())) {

            return maxSpaceRemove.multiply(
                    amount
            );
        }

        return maxSpaceRemove
                .add(BigDecimal.ONE)
                .multiply(amount);
    }

    /*
     * =========================================================
     * CALCUL MONTANT À AFFICHER
     * =========================================================
     */

    private BigDecimal calculateAmountToDisplay(
            CardResponseDto card
    ) {

        /*
         * CARTE RETIRÉE
         */

        if (Boolean.TRUE.equals(card.getWithdrawn())) {

            return card.getWithdrawnTotal() == null
                    ? BigDecimal.ZERO
                    : card.getWithdrawnTotal();
        }

        /*
         * VALEURS DE BASE
         */

        BigDecimal amountTotal =
                card.getAmountTotal() == null
                        ? BigDecimal.ZERO
                        : card.getAmountTotal();

        BigDecimal amount =
                card.getAmount() == null
                        ? BigDecimal.ZERO
                        : card.getAmount();

        /*
         * CARTE FINIE
         */

        if (Boolean.TRUE.equals(card.getFinished())) {

            return amountTotal.subtract(
                    amount.multiply(
                            BigDecimal.valueOf(2)
                    )
            );
        }

        /*
         * CARTE NON FINIE
         */

        return amountTotal.subtract(
                amount.multiply(
                        BigDecimal.valueOf(3)
                )
        );
    }

    /*
     * =========================================================
     * CRÉATION TABLEAU DE DÉPÔTS
     * =========================================================
     */

    private PdfPTable createDepositTable(
            List<TableDepositDto> deposits,
            int start,
            int end,
            Setting setting,
            CardResponseDto card
    ) {

        PdfPTable table =
                new PdfPTable(4);

        table.setWidthPercentage(100);

        table.setWidths(
                new float[]{
                        12,
                        25,
                        20,
                        43
                }
        );

        /*
         * EN-TÊTE
         */

        addHeader(
                table,
                "N°"
        );

        addHeader(
                table,
                "MONTANT ("
                        + safe(
                        setting.getCurrency()
                )
                        + ")"
        );

        addHeader(
                table,
                "DATE"
        );

        addHeader(
                table,
                "SIGNATURE"
        );

        /*
         * NOMBRE DE LIGNES ROUGES
         */

        int redLineCount = 0;

        if (Boolean.FALSE.equals(card.getFinished())) {

            redLineCount = 3;

        } else if (Boolean.TRUE.equals(card.getClosed())) {

            redLineCount = 2;
        }

        redLineCount =
                Math.min(
                        redLineCount,
                        deposits.size()
                );

        int firstRedIndex =
                deposits.size() - redLineCount;

        /*
         * LIGNES
         */

        for (int i = start; i < end; i++) {

            TableDepositDto d =
                    deposits.get(i);

            Color rowColor;

            if (i >= firstRedIndex) {

                rowColor = DARK_RED;

            } else {

                int localIndex =
                        i - start;

                rowColor =
                        localIndex % 2 == 0
                                ? WHITE
                                : VERY_LIGHT_BLUE;
            }

            /*
             * NUMÉRO
             */

            PdfPCell numberCell =
                    createTableCell(
                            d.getNumber() == null
                                    ? ""
                                    : d.getNumber()
                                    .toString(),
                            Element.ALIGN_CENTER,
                            rowColor
                    );

            /*
             * MONTANT
             */

            String amount =
                    d.getAmount() == null
                            || d.getAmount()
                            .compareTo(
                                    BigDecimal.ZERO
                            ) == 0
                            ? ""
                            : d.getAmount()
                            .toString();

            PdfPCell amountCell =
                    createTableCell(
                            amount,
                            Element.ALIGN_CENTER,
                            rowColor
                    );

            /*
             * DATE
             */

            String date =
                    d.getDate() == null
                            ? ""
                            : d.getDate().format(
                            DateTimeFormatter.ofPattern(
                                    "dd/MM/yyyy"
                            )
                    );

            PdfPCell dateCell =
                    createTableCell(
                            date,
                            Element.ALIGN_CENTER,
                            rowColor
                    );

            /*
             * SIGNATURE
             */

            PdfPCell signatureCell =
                    createTableCell(
                            d.getSignature() == null
                                    ? ""
                                    : d.getSignature(),
                            Element.ALIGN_LEFT,
                            rowColor
                    );

            table.addCell(numberCell);
            table.addCell(amountCell);
            table.addCell(dateCell);
            table.addCell(signatureCell);
        }

        return table;
    }

    /*
     * =========================================================
     * HEADER
     * =========================================================
     */

    @Override
    public PdfPTable createHeader(
            Setting setting
    ) throws Exception {

        PdfPTable header =
                new PdfPTable(2);

        header.setWidthPercentage(100);

        header.setWidths(
                new float[]{1.2f, 5}
        );

        /*
         * LOGO
         */

        PdfPCell logoCell =
                new PdfPCell();

        logoCell.setBorder(
                Rectangle.NO_BORDER
        );

        logoCell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        logoCell.setPadding(0);

        if (setting.getLogo() != null
                && !setting.getLogo().isBlank()) {

            String url =
                    backendUrl
                            + "/uploads/"
                            + setting.getLogo();

            try {

                Image logo =
                        Image.getInstance(
                                new URL(url)
                        );

                logo.scaleToFit(
                        Math.min(
                                setting.getWidth(),
                                65
                        ),
                        Math.min(
                                setting.getHeight(),
                                45
                        )
                );

                logoCell.addElement(logo);

            } catch (Exception e) {

                Paragraph logoText =
                        new Paragraph(
                                "LOGO",
                                COMPANY_FONT
                        );

                logoText.setAlignment(
                        Element.ALIGN_CENTER
                );

                logoCell.addElement(
                        logoText
                );
            }

        } else {

            Paragraph logoText =
                    new Paragraph(
                            "LOGO",
                            COMPANY_FONT
                    );

            logoText.setAlignment(
                    Element.ALIGN_CENTER
            );

            logoCell.addElement(
                    logoText
            );
        }

        /*
         * INFORMATIONS ENTREPRISE
         */

        PdfPCell infoCell =
                new PdfPCell();

        infoCell.setBorder(
                Rectangle.NO_BORDER
        );

        infoCell.setPaddingLeft(6);

        infoCell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        /*
         * NOM
         */

        Paragraph company =
                new Paragraph(
                        safe(
                                setting.getNameApp()
                        ),
                        COMPANY_FONT
                );

        company.setSpacingAfter(3);

        infoCell.addElement(company);

        /*
         * ADRESSE
         */

        Paragraph addressLine =
                createHeaderLine(
                        "Adresse",
                        setting.getAddress()
                );

        addressLine.setSpacingAfter(2);

        infoCell.addElement(
                addressLine
        );

        /*
         * EMAIL
         */

        Paragraph emailLine =
                createHeaderLine(
                        "Email",
                        setting.getEmail()
                );

        emailLine.setSpacingAfter(2);

        infoCell.addElement(
                emailLine
        );

        /*
         * TÉLÉPHONE
         */

        Paragraph phoneLine =
                createHeaderLine(
                        "Téléphone",
                        setting.getPhone()
                );

        infoCell.addElement(
                phoneLine
        );

        header.addCell(logoCell);
        header.addCell(infoCell);

        return header;
    }

    /*
     * =========================================================
     * HEADER LINE
     * =========================================================
     */

    private Paragraph createHeaderLine(
            String label,
            String value
    ) {

        Paragraph paragraph =
                new Paragraph();

        paragraph.setLeading(9);

        paragraph.add(
                new Chunk(
                        label + " : ",
                        INFO_LABEL_FONT
                )
        );

        paragraph.add(
                new Chunk(
                        safe(value),
                        INFO_FONT
                )
        );

        return paragraph;
    }

    /*
     * =========================================================
     * INFO CELL
     * =========================================================
     */

    private PdfPCell createInfoCell() {

        PdfPCell cell =
                new PdfPCell();

        cell.setBackgroundColor(
                VERY_LIGHT_BLUE
        );

        cell.setBorderColor(
                BORDER
        );

        cell.setBorderWidth(
                0.5f
        );

        cell.setPadding(
                6
        );

        return cell;
    }

    /*
     * =========================================================
     * INFO TITLE
     * =========================================================
     */

    private Paragraph createInfoTitle(
            String text
    ) {

        Paragraph title =
                new Paragraph(
                        text,
                        new Font(
                                Font.HELVETICA,
                                8,
                                Font.BOLD,
                                BLUE
                        )
                );

        title.setSpacingAfter(3);

        return title;
    }

    /*
     * =========================================================
     * INFO LINE
     * =========================================================
     */

    private Paragraph createInfoLine(
            String label,
            String value
    ) {

        Paragraph paragraph =
                new Paragraph();

        paragraph.setLeading(9);

        paragraph.add(
                new Chunk(
                        label + " : ",
                        INFO_LABEL_FONT
                )
        );

        paragraph.add(
                new Chunk(
                        safe(value),
                        INFO_FONT
                )
        );

        return paragraph;
    }

    /*
     * =========================================================
     * TABLE HEADER
     * =========================================================
     */

    @Override
    public void addHeader(
            PdfPTable table,
            String text
    ) {

        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                text,
                                TABLE_HEADER_FONT
                        )
                );

        cell.setBackgroundColor(
                BLUE
        );

        cell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );

        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        cell.setPaddingTop(4);
        cell.setPaddingBottom(4);

        cell.setBorderColor(
                BLUE
        );

        table.addCell(cell);
    }

    /*
     * =========================================================
     * TABLE CELL
     * =========================================================
     */

    private PdfPCell createTableCell(
            String text,
            int alignment,
            Color background
    ) {

        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                safe(text),
                                TABLE_FONT
                        )
                );

        cell.setBackgroundColor(
                background
        );

        /*
         * Lignes rouges :
         * texte blanc
         */

        if (background.equals(DARK_RED)) {

            cell.setPhrase(
                    new Phrase(
                            safe(text),
                            new Font(
                                    Font.HELVETICA,
                                    8,
                                    Font.NORMAL,
                                    WHITE
                            )
                    )
            );
        }

        cell.setHorizontalAlignment(
                alignment
        );

        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        /*
         * Cellules compactes
         */

        cell.setPaddingTop(2.5f);
        cell.setPaddingBottom(2.5f);

        cell.setPaddingLeft(4);
        cell.setPaddingRight(4);

        cell.setBorderColor(
                BORDER
        );

        cell.setBorderWidth(
                0.4f
        );

        return cell;
    }

    /*
     * =========================================================
     * FORMAT AMOUNT
     * =========================================================
     */

    private String formatAmount(
            BigDecimal amount,
            String currency
    ) {

        if (amount == null) {

            amount =
                    BigDecimal.ZERO;
        }

        return String.format(
                "%,.2f",
                amount
        )
                + " "
                + safe(currency);
    }

    /*
     * =========================================================
     * SAFE
     * =========================================================
     */

    private String safe(
            String value
    ) {

        if (value == null
                || value.isBlank()) {

            return "-";
        }

        return value;
    }
}