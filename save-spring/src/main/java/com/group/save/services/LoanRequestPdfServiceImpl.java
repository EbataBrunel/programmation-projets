package com.group.save.services;

import com.group.save.dto.LoanRequestResponseDto;
import com.group.save.entity.Customer;
import com.group.save.entity.Setting;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.repository.CustomerRepository;
import com.group.save.repository.SettingRepository;
import com.group.save.repository.UserRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class LoanRequestPdfServiceImpl
        implements LoanRequestPdfService {

    @Value("${app.backend.url}")
    private String backendUrl;

    private final SettingRepository settingRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public LoanRequestPdfServiceImpl(
            SettingRepository settingRepository,
            UserRepository userRepository, CustomerRepository customerRepository
    ) {
        this.settingRepository = settingRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    // ============================================================
    // COULEURS
    // ============================================================

    private static final Color PRIMARY_COLOR =
            new Color(31, 78, 121);

    private static final Color DARK_PRIMARY_COLOR =
            new Color(23, 58, 91);

    private static final Color LIGHT_BLUE =
            new Color(238, 244, 249);

    private static final Color LIGHT_GRAY =
            new Color(245, 245, 245);

    private static final Color BORDER_COLOR =
            new Color(210, 218, 225);

    private static final Color DARK_GRAY =
            new Color(80, 80, 80);

    private static final Color SUCCESS_COLOR =
            new Color(39, 125, 80);

    private static final Color SUCCESS_BACKGROUND =
            new Color(235, 247, 239);

    // ============================================================
    // POLICES
    // ============================================================

    private static final Font REPUBLIC_FONT =
            new Font(
                    Font.HELVETICA,
                    11,
                    Font.BOLD,
                    Color.BLACK
            );

    private static final Font MOTTO_FONT =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.BOLD,
                    DARK_GRAY
            );

    private static final Font COMPANY_FONT =
            new Font(
                    Font.HELVETICA,
                    17,
                    Font.BOLD,
                    PRIMARY_COLOR
            );

    private static final Font COMPANY_INFO_FONT =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.NORMAL,
                    DARK_GRAY
            );

    private static final Font TITLE_FONT =
            new Font(
                    Font.HELVETICA,
                    18,
                    Font.BOLD,
                    PRIMARY_COLOR
            );

    private static final Font SECTION_FONT =
            new Font(
                    Font.HELVETICA,
                    10,
                    Font.BOLD,
                    Color.WHITE
            );

    private static final Font LABEL_FONT =
            new Font(
                    Font.HELVETICA,
                    8,
                    Font.BOLD,
                    DARK_GRAY
            );

    private static final Font VALUE_FONT =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.NORMAL,
                    Color.BLACK
            );

    private static final Font VALUE_BOLD_FONT =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.BOLD,
                    Color.BLACK
            );

    private static final Font SMALL_FONT =
            new Font(
                    Font.HELVETICA,
                    7,
                    Font.NORMAL,
                    DARK_GRAY
            );

    private static final Font TOTAL_AMOUNT_FONT =
            new Font(
                    Font.HELVETICA,
                    14,
                    Font.BOLD,
                    SUCCESS_COLOR
            );

    // ============================================================
    // GENERATE
    // ============================================================

    @Override
    public byte[] generate(
            LoanRequestResponseDto dto
    ) throws Exception {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "La demande de prêt ne peut pas être null."
            );
        }

        Setting setting = getSetting();

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document =
                new Document(
                        PageSize.A4,
                        36,
                        36,
                        40,
                        45
                );

        PdfWriter writer =
                PdfWriter.getInstance(
                        document,
                        outputStream
                );

        // ========================================================
        // FOOTER
        // ========================================================

        writer.setPageEvent(
                new PdfPageEventHelper() {

                    @Override
                    public void onEndPage(
                            PdfWriter writer,
                            Document document
                    ) {

                        try {

                            PdfPTable footer =
                                    new PdfPTable(1);

                            footer.setTotalWidth(
                                    document.right()
                                            - document.left()
                            );

                            PdfPCell footerCell =
                                    new PdfPCell(
                                            new Phrase(
                                                    "Document généré automatiquement • "
                                                            + safe(setting.getNameApp()),
                                                    SMALL_FONT
                                            )
                                    );

                            footerCell.setBorder(
                                    Rectangle.TOP
                            );

                            footerCell.setBorderColor(
                                    BORDER_COLOR
                            );

                            footerCell.setPaddingTop(5);

                            footerCell.setHorizontalAlignment(
                                    Element.ALIGN_CENTER
                            );

                            footer.addCell(
                                    footerCell
                            );

                            footer.writeSelectedRows(
                                    0,
                                    -1,
                                    document.left(),
                                    28,
                                    writer.getDirectContent()
                            );

                        } catch (Exception ignored) {
                        }
                    }
                }
        );

        document.open();

        // ========================================================
        // HEADER
        // ========================================================

        document.add(
                createHeader(setting)
        );

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // TITRE
        // ========================================================

        Paragraph title =
                new Paragraph(
                        "CONTRAT DE PRÊT",
                        TITLE_FONT
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(title);

        Paragraph subtitle =
                new Paragraph(
                        "Convention de prêt d'argent",
                        COMPANY_INFO_FONT
                );

        subtitle.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(subtitle);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // RÉFÉRENCE / STATUT
        // ========================================================

        PdfPTable referenceTable =
                new PdfPTable(3);

        referenceTable.setWidthPercentage(100);

        referenceTable.setWidths(
                new float[]{
                        1,
                        1,
                        1
                }
        );

        addInfoBox(
                referenceTable,
                "RÉFÉRENCE",
                safe(dto.getPublicId().toString())
        );

        addInfoBox(
                referenceTable,
                "STATUT",
                formatStatus(dto)
        );

        addInfoBox(
                referenceTable,
                "DATE DE DEMANDE",
                formatDateTime(dto.getCreatedAt())
        );

        document.add(referenceTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // PARTIES
        // ========================================================

        PdfPTable parties =
                new PdfPTable(2);

        parties.setWidthPercentage(100);

        parties.setWidths(
                new float[]{
                        1,
                        1
                }
        );

        // --------------------------------------------------------
        // PRÊTEUR
        // --------------------------------------------------------

        PdfPCell lenderCell =
                createInformationContainer();

        lenderCell.addElement(
                createSectionTitle("PRÊTEUR")
        );

        lenderCell.addElement(
                createInformationLine(
                        "Entreprise",
                        safe(setting.getNameApp()),
                        true
                )
        );

        lenderCell.addElement(
                createInformationLine(
                        "Adresse",
                        safe(setting.getAddress()),
                        false
                )
        );

        lenderCell.addElement(
                createInformationLine(
                        "Téléphone",
                        safe(setting.getPhone()),
                        false
                )
        );

        lenderCell.addElement(
                createInformationLine(
                        "Email",
                        safe(setting.getEmail()),
                        false
                )
        );

        parties.addCell(lenderCell);

        // --------------------------------------------------------
        // EMPRUNTEUR
        // --------------------------------------------------------

        PdfPCell borrowerCell =
                createInformationContainer();

        borrowerCell.addElement(
                createSectionTitle("EMPRUNTEUR")
        );

        borrowerCell.addElement(
                createInformationLine(
                        "Nom et prénom",
                        dto.getCustomerLastName()+' '+dto.getCustomerFirstName(),
                        true
                )
        );

        borrowerCell.addElement(
                createInformationLine(
                        "Identifiant",
                        dto.getCustomerPublicId() != null
                                ? String.valueOf(dto.getCustomerPublicId())
                                : "-",
                        false
                )
        );

        if (dto.getCustomerPublicId() != null) {

            borrowerCell.addElement(
                    createInformationLine(
                            "Téléphone",
                            safe(getCustomer(dto.getCustomerPublicId()).getPhone()),
                            false
                    )
            );

            borrowerCell.addElement(
                    createInformationLine(
                            "Profession",
                            safe(getCustomer(dto.getCustomerPublicId()).getProfession()),
                            false
                    )
            );
        }

        borrowerCell.addElement(
                createInformationLine(
                        "Adresse",
                        safe(getCustomer(dto.getCustomerPublicId()).getAddress()),
                        false
                )
        );

        parties.addCell(borrowerCell);

        document.add(parties);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // CONDITIONS FINANCIÈRES
        // ========================================================

        document.add(
                createSectionTitle(
                        "CONDITIONS FINANCIÈRES"
                )
        );

        PdfPTable financialTable =
                new PdfPTable(2);

        financialTable.setWidthPercentage(100);

        financialTable.setWidths(
                new float[]{
                        3,
                        2
                }
        );

        addKeyValueRow(
                financialTable,
                "Montant demandé",
                formatAmount(dto.getAmount())
        );

        addKeyValueRow(
                financialTable,
                "Taux d'intérêt",
                formatPercentage(dto.getInterestRate())
        );

        addKeyValueRow(
                financialTable,
                "Montant total à rembourser",
                formatAmount(dto.getTotalAmount())
        );

        addKeyValueRow(
                financialTable,
                "Durée du prêt",
                dto.getDurationMonths() != null
                        ? dto.getDurationMonths()
                        + " mois"
                        : "-"
        );

        addKeyValueRow(
                financialTable,
                "Mensualité",
                formatAmount(dto.getMonthlyPayment())
        );

        document.add(financialTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // PÉRIODE DU PRÊT
        // ========================================================

        document.add(
                createSectionTitle(
                        "PÉRIODE DU PRÊT"
                )
        );

        PdfPTable periodTable =
                new PdfPTable(2);

        periodTable.setWidthPercentage(100);

        periodTable.setWidths(
                new float[]{
                        3,
                        2
                }
        );

        addKeyValueRow(
                periodTable,
                "Date de début",
                formatDate(dto.getStartDate())
        );

        addKeyValueRow(
                periodTable,
                "Date de fin",
                formatDate(dto.getEndDate())
        );

        document.add(periodTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // MOTIF
        // ========================================================

        document.add(
                createSectionTitle(
                        "OBJET DE LA DEMANDE"
                )
        );

        PdfPCell reasonCell =
                new PdfPCell(
                        new Phrase(
                                safe(dto.getReason()),
                                VALUE_FONT
                        )
                );

        reasonCell.setBorderColor(
                BORDER_COLOR
        );

        reasonCell.setPadding(8);

        PdfPTable reasonTable =
                new PdfPTable(1);

        reasonTable.setWidthPercentage(100);

        reasonTable.addCell(reasonCell);

        document.add(reasonTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // INFORMATIONS DU TRAITEMENT
        // ========================================================

        document.add(
                createSectionTitle(
                        "TRAITEMENT DE LA DEMANDE"
                )
        );

        PdfPTable processingTable =
                new PdfPTable(2);

        processingTable.setWidthPercentage(100);

        processingTable.setWidths(
                new float[]{
                        3,
                        2
                }
        );

        addKeyValueRow(
                processingTable,
                "Statut",
                formatStatus(dto)
        );

        addKeyValueRow(
                processingTable,
                "Date de traitement",
                formatDateTime(dto.getProcessedAt())
        );

        addKeyValueRow(
                processingTable,
                "Administrateur",
                dto.getAdminLastName()+' '+dto.getCustomerFirstName()
        );

        if (dto.getAdminComment() != null
                && !dto.getAdminComment().isBlank()) {

            addKeyValueRow(
                    processingTable,
                    "Commentaire",
                    dto.getAdminComment()
            );
        }

        document.add(processingTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // RÉCAPITULATIF TOTAL
        // ========================================================

        PdfPTable totalTable =
                new PdfPTable(2);

        totalTable.setWidthPercentage(100);

        totalTable.setWidths(
                new float[]{
                        3,
                        2
                }
        );

        addSummaryRow(
                totalTable,
                "Montant emprunté",
                dto.getAmount()
        );

        addSummaryRow(
                totalTable,
                "Taux d'intérêt",
                dto.getInterestRate()
        );

        PdfPCell totalLabel =
                new PdfPCell(
                        new Phrase(
                                "TOTAL À REMBOURSER",
                                new Font(
                                        Font.HELVETICA,
                                        11,
                                        Font.BOLD,
                                        Color.WHITE
                                )
                        )
                );

        totalLabel.setBackgroundColor(
                PRIMARY_COLOR
        );

        totalLabel.setPadding(9);

        totalLabel.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        PdfPCell totalValue =
                new PdfPCell(
                        new Phrase(
                                formatAmount(
                                        dto.getTotalAmount()
                                ),
                                TOTAL_AMOUNT_FONT
                        )
                );

        totalValue.setBackgroundColor(
                SUCCESS_BACKGROUND
        );

        totalValue.setPadding(9);

        totalValue.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        totalTable.addCell(totalLabel);
        totalTable.addCell(totalValue);

        document.add(totalTable);

        // ========================================================
        // CONDITIONS
        // ========================================================

        document.add(
                new Paragraph(" ")
        );

        document.add(
                createSectionTitle(
                        "CONDITIONS DU PRÊT"
                )
        );

        Paragraph conditions =
                new Paragraph();

        conditions.setFont(VALUE_FONT);

        conditions.add(
                "1. Le présent document matérialise les conditions "
                        + "du prêt accordé par "
                        + safe(setting.getNameApp())
                        + " à l'emprunteur identifié ci-dessus.\n\n"
        );

        conditions.add(
                "2. L'emprunteur reconnaît avoir pris connaissance "
                        + "du montant du prêt, du taux d'intérêt, "
                        + "de la durée et du montant des échéances "
                        + "indiqués dans le présent contrat.\n\n"
        );

        conditions.add(
                "3. Le remboursement est effectué selon les "
                        + "modalités convenues entre les parties "
                        + "et conformément aux informations figurant "
                        + "dans le présent document.\n\n"
        );

        conditions.add(
                "4. Toute modification des conditions du prêt "
                        + "doit être enregistrée et validée par "
                        + "les parties concernées.\n\n"
        );

        conditions.add(
                "5. Le présent document constitue un récapitulatif "
                        + "des informations enregistrées dans le "
                        + "système de gestion de "
                        + safe(setting.getNameApp())
                        + "."
        );

        document.add(conditions);

        // ========================================================
        // SIGNATURES
        // ========================================================

        document.add(
                new Paragraph(" ")
        );

        document.add(
                new Paragraph(" ")
        );

        PdfPTable signatures =
                new PdfPTable(2);

        signatures.setWidthPercentage(100);

        signatures.setWidths(
                new float[]{
                        1,
                        1
                }
        );

        signatures.addCell(
                createSignatureCell(
                        "Signature de l'emprunteur"
                )
        );

        signatures.addCell(
                createSignatureCell(
                        "Signature / Cachet de " +
                                safe(setting.getNameApp())
                )
        );

        document.add(signatures);

        // ========================================================
        // FIN
        // ========================================================

        document.add(
                new Paragraph(" ")
        );

        Paragraph generated =
                new Paragraph(
                        "Contrat généré le "
                                + java.time.LocalDateTime.now()
                                .format(
                                        DateTimeFormatter.ofPattern(
                                                "dd/MM/yyyy HH:mm"
                                        )
                                ),
                        SMALL_FONT
                );

        generated.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(generated);

        document.close();

        return outputStream.toByteArray();
    }

    // ============================================================
    // HEADER
    // ============================================================

    private PdfPTable createHeader(
            Setting setting
    ) throws Exception {

        PdfPTable mainHeader =
                new PdfPTable(1);

        mainHeader.setWidthPercentage(100);

        // --------------------------------------------------------
        // République du Congo
        // --------------------------------------------------------

        PdfPCell republicCell =
                new PdfPCell();

        republicCell.setBorder(
                Rectangle.NO_BORDER
        );

        republicCell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );

        republicCell.setPaddingBottom(8);

        Paragraph republic =
                new Paragraph(
                        "RÉPUBLIQUE DU CONGO",
                        REPUBLIC_FONT
                );

        republic.setAlignment(
                Element.ALIGN_CENTER
        );

        Paragraph motto =
                new Paragraph(
                        "Travail • Unité • Progrès",
                        MOTTO_FONT
                );

        motto.setAlignment(
                Element.ALIGN_CENTER
        );

        republicCell.addElement(republic);
        republicCell.addElement(motto);

        mainHeader.addCell(republicCell);

        // --------------------------------------------------------
        // Logo + entreprise
        // --------------------------------------------------------

        PdfPTable companyHeader =
                new PdfPTable(2);

        companyHeader.setWidthPercentage(100);

        companyHeader.setWidths(
                new float[]{
                        1.4f,
                        5f
                }
        );

        // --------------------------------------------------------
        // LOGO
        // --------------------------------------------------------

        PdfPCell logoCell =
                new PdfPCell();

        logoCell.setBorder(
                Rectangle.NO_BORDER
        );

        logoCell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        logoCell.setHorizontalAlignment(
                Element.ALIGN_LEFT
        );

        logoCell.setPadding(5);

        if (setting.getLogo() != null
                && !setting.getLogo().isBlank()) {

            String logoUrl =
                    backendUrl
                            + "/uploads/"
                            + setting.getLogo();

            try {

                Image logo =
                        Image.getInstance(
                                new URL(logoUrl)
                        );

                float logoWidth =
                        setting.getWidth() != null
                                ? setting.getWidth()
                                : 90f;

                float logoHeight =
                        setting.getHeight() != null
                                ? setting.getHeight()
                                : 70f;

                logo.scaleToFit(
                        logoWidth,
                        logoHeight
                );

                logo.setAlignment(
                        Element.ALIGN_LEFT
                );

                logoCell.addElement(logo);

            } catch (Exception e) {

                logoCell.addElement(
                        new Paragraph(
                                "LOGO",
                                COMPANY_FONT
                        )
                );
            }

        } else {

            logoCell.addElement(
                    new Paragraph(
                            "LOGO",
                            COMPANY_FONT
                    )
            );
        }

        // --------------------------------------------------------
        // ENTREPRISE
        // --------------------------------------------------------

        PdfPCell companyCell =
                new PdfPCell();

        companyCell.setBorder(
                Rectangle.NO_BORDER
        );

        companyCell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        companyCell.setHorizontalAlignment(
                Element.ALIGN_LEFT
        );

        companyCell.setPaddingLeft(12);

        Paragraph companyName =
                new Paragraph(
                        safe(setting.getNameApp()),
                        COMPANY_FONT
                );

        companyCell.addElement(companyName);

        if (setting.getAddress() != null
                && !setting.getAddress().isBlank()) {

            companyCell.addElement(
                    new Paragraph(
                            safe(setting.getAddress()),
                            COMPANY_INFO_FONT
                    )
            );
        }

        if (setting.getPhone() != null
                && !setting.getPhone().isBlank()) {

            companyCell.addElement(
                    new Paragraph(
                            "Tél. : "
                                    + safe(setting.getPhone()),
                            COMPANY_INFO_FONT
                    )
            );
        }

        if (setting.getEmail() != null
                && !setting.getEmail().isBlank()) {

            companyCell.addElement(
                    new Paragraph(
                            "Email : "
                                    + safe(setting.getEmail()),
                            COMPANY_INFO_FONT
                    )
            );
        }

        companyHeader.addCell(logoCell);
        companyHeader.addCell(companyCell);

        PdfPCell container =
                new PdfPCell(companyHeader);

        container.setBorder(
                Rectangle.NO_BORDER
        );

        container.setPadding(0);

        mainHeader.addCell(container);

        // --------------------------------------------------------
        // Ligne
        // --------------------------------------------------------

        PdfPCell separator =
                new PdfPCell();

        separator.setBorder(
                Rectangle.BOTTOM
        );

        separator.setBorderColor(
                BORDER_COLOR
        );

        separator.setBorderWidth(0.8f);

        separator.setFixedHeight(6);

        mainHeader.addCell(separator);

        return mainHeader;
    }

    // ============================================================
    // SECTION
    // ============================================================

    private Paragraph createSectionTitle(
            String text
    ) {

        PdfPTable titleTable =
                new PdfPTable(1);

        titleTable.setWidthPercentage(100);

        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                text,
                                SECTION_FONT
                        )
                );

        cell.setBackgroundColor(
                PRIMARY_COLOR
        );

        cell.setBorder(
                Rectangle.NO_BORDER
        );

        cell.setPadding(5);

        titleTable.addCell(cell);

        Paragraph paragraph =
                new Paragraph();

        paragraph.add(titleTable);

        paragraph.setSpacingAfter(6);

        return paragraph;
    }

    // ============================================================
    // CONTAINER
    // ============================================================

    private PdfPCell createInformationContainer() {

        PdfPCell cell =
                new PdfPCell();

        cell.setBorderColor(
                BORDER_COLOR
        );

        cell.setBorderWidth(0.8f);

        cell.setPadding(7);

        cell.setBackgroundColor(
                Color.WHITE
        );

        return cell;
    }

    // ============================================================
    // INFORMATION LINE
    // ============================================================

    private Paragraph createInformationLine(
            String label,
            String value,
            boolean boldValue
    ) {

        Paragraph paragraph =
                new Paragraph();

        paragraph.setSpacingAfter(3);

        paragraph.add(
                new Chunk(
                        label + " : ",
                        LABEL_FONT
                )
        );

        paragraph.add(
                new Chunk(
                        safe(value),
                        boldValue
                                ? VALUE_BOLD_FONT
                                : VALUE_FONT
                )
        );

        return paragraph;
    }

    // ============================================================
    // INFO BOX
    // ============================================================

    private void addInfoBox(
            PdfPTable table,
            String label,
            String value
    ) {

        PdfPCell cell =
                new PdfPCell();

        cell.setBackgroundColor(
                LIGHT_BLUE
        );

        cell.setBorderColor(
                BORDER_COLOR
        );

        cell.setBorderWidth(0.6f);

        cell.setPadding(6);

        cell.addElement(
                new Paragraph(
                        label,
                        LABEL_FONT
                )
        );

        cell.addElement(
                new Paragraph(
                        safe(value),
                        VALUE_BOLD_FONT
                )
        );

        table.addCell(cell);
    }

    // ============================================================
    // KEY VALUE
    // ============================================================

    private void addKeyValueRow(
            PdfPTable table,
            String key,
            String value
    ) {

        PdfPCell keyCell =
                new PdfPCell(
                        new Phrase(
                                key,
                                LABEL_FONT
                        )
                );

        PdfPCell valueCell =
                new PdfPCell(
                        new Phrase(
                                safe(value),
                                VALUE_FONT
                        )
                );

        keyCell.setBackgroundColor(
                LIGHT_GRAY
        );

        keyCell.setPadding(6);

        valueCell.setPadding(6);

        table.addCell(keyCell);
        table.addCell(valueCell);
    }

    // ============================================================
    // SUMMARY
    // ============================================================

    private void addSummaryRow(
            PdfPTable table,
            String label,
            BigDecimal amount
    ) {

        PdfPCell labelCell =
                new PdfPCell(
                        new Phrase(
                                label,
                                LABEL_FONT
                        )
                );

        PdfPCell valueCell =
                new PdfPCell(
                        new Phrase(
                                formatAmount(amount),
                                VALUE_FONT
                        )
                );

        labelCell.setPadding(6);
        valueCell.setPadding(6);

        labelCell.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        valueCell.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    // ============================================================
    // SIGNATURE
    // ============================================================

    private PdfPCell createSignatureCell(
            String text
    ) {

        PdfPCell cell =
                new PdfPCell();

        cell.setBorder(
                Rectangle.NO_BORDER
        );

        cell.setPadding(8);

        Paragraph title =
                new Paragraph(
                        text,
                        LABEL_FONT
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        cell.addElement(title);

        cell.addElement(
                new Paragraph("\n\n")
        );

        Paragraph line =
                new Paragraph(
                        "____________________________",
                        SMALL_FONT
                );

        line.setAlignment(
                Element.ALIGN_CENTER
        );

        cell.addElement(line);

        return cell;
    }


    // ============================================================
    // FORMAT STATUS
    // ============================================================

    private String formatStatus(
            LoanRequestResponseDto dto
    ) {

        if (dto.getStatus() == null) {
            return "-";
        }

        return switch (dto.getStatus()) {

            case EN_ATTENTE ->
                    "En attente";

            case EN_ETUDE ->
                    "En étude";

            case ACCEPTEE ->
                    "Acceptée";

            case REFUSEE ->
                    "Refusée";

            case ANNULEE ->
                    "Annulée";

            default ->
                    dto.getStatus().name();
        };
    }

    // ============================================================
    // FORMAT AMOUNT
    // ============================================================

    private String formatAmount(
            BigDecimal amount
    ) {

        if (amount == null) {
            return "0,00 FCFA";
        }

        return String.format(
                "%,.2f",
                amount
        ).replace(",", " ")
                + " FCFA";
    }

    // ============================================================
    // FORMAT %
    // ============================================================

    private String formatPercentage(
            BigDecimal percentage
    ) {

        if (percentage == null) {
            return "-";
        }

        return percentage
                .stripTrailingZeros()
                .toPlainString()
                + " %";
    }

    // ============================================================
    // DATE
    // ============================================================

    private String formatDate(
            java.time.LocalDate date
    ) {

        if (date == null) {
            return "-";
        }

        return date.format(
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy"
                )
        );
    }

    // ============================================================
    // DATE TIME
    // ============================================================

    private String formatDateTime(
            java.time.LocalDateTime date
    ) {

        if (date == null) {
            return "-";
        }

        return date.format(
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy HH:mm"
                )
        );
    }

    // ============================================================
    // SAFE
    // ============================================================

    private String safe(
            String value
    ) {

        return value == null
                || value.isBlank()
                ? "-"
                : value;
    }

    // ============================================================
    // CUSTOMER
    // ============================================================

    private Customer getCustomer(
            UUID customerPublicId
    ) {

        if (customerPublicId == null) {

            throw new BadRequestException(
                    "L'identifiant public du client est obligatoire."
            );
        }

        return customerRepository
                .findByPublicId(customerPublicId)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Client introuvable."
                                )
                );
    }

    // ============================================================
    // SETTING
    // ============================================================

    private Setting getSetting() {

        return settingRepository
                .findFirstByOrderByIdAsc()
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Paramètres de l'entreprise introuvables."
                                )
                );
    }
}