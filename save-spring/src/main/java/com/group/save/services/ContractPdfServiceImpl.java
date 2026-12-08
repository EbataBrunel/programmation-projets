package com.group.save.services;

import com.group.save.dto.ContractResponseDto;
import com.group.save.entity.Setting;
import com.group.save.entity.User;
import com.group.save.enums.ContractStatus;
import com.group.save.enums.ContractType;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ContractPdfServiceImpl implements ContractPdfService {

    @Value("${app.backend.url}")
    private String backendUrl;

    private final SettingRepository settingRepository;
    private final UserRepository userRepository;

    public ContractPdfServiceImpl(
            SettingRepository settingRepository, UserRepository userRepository
    ) {
        this.settingRepository = settingRepository;
        this.userRepository = userRepository;
    }

    // ============================================================
    // COULEURS
    // ============================================================

    private static final Color PRIMARY_COLOR =
            new Color(31, 78, 121);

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

    // ============================================================
    // GENERATE
    // ============================================================

    @Override
    public byte[] generate(
            ContractResponseDto dto
    ) throws Exception {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Le contrat ne peut pas être null."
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
        // TITRE DYNAMIQUE
        // ========================================================

        Paragraph title =
                new Paragraph(
                        getContractTitle(dto.getContractType()),
                        TITLE_FONT
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(title);

        Paragraph subtitle =
                new Paragraph(
                        getContractSubtitle(dto.getContractType()),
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
        // RÉFÉRENCE / TYPE / STATUT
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
                dto.getPublicId() != null
                        ? dto.getPublicId().toString()
                        : "-"
        );

        addInfoBox(
                referenceTable,
                "TYPE DE CONTRAT",
                formatContractType(
                        dto.getContractType()
                )
        );

        addInfoBox(
                referenceTable,
                "STATUT",
                formatContractStatus(
                        dto.getContractStatus()
                )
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
        // EMPLOYEUR
        // --------------------------------------------------------

        PdfPCell employerCell =
                createInformationContainer();

        employerCell.addElement(
                createSectionTitle("EMPLOYEUR")
        );

        employerCell.addElement(
                createInformationLine(
                        "Entreprise",
                        safe(setting.getNameApp()),
                        true
                )
        );

        employerCell.addElement(
                createInformationLine(
                        "Adresse",
                        safe(setting.getAddress()),
                        false
                )
        );

        employerCell.addElement(
                createInformationLine(
                        "Téléphone",
                        safe(setting.getPhone()),
                        false
                )
        );

        employerCell.addElement(
                createInformationLine(
                        "Email",
                        safe(setting.getEmail()),
                        false
                )
        );

        parties.addCell(employerCell);

        // --------------------------------------------------------
        // SALARIÉ / STAGIAIRE / ALTERNANT
        // --------------------------------------------------------

        PdfPCell userCell =
                createInformationContainer();

        userCell.addElement(
                createSectionTitle(
                        getEmployeeLabel(dto.getContractType())
                )
        );

        userCell.addElement(
                createInformationLine(
                        "Nom et prénom",
                        safe(dto.getUserLastName())
                                + " "
                                + safe(dto.getUserFirstName()),
                        true
                )
        );

        userCell.addElement(
                createInformationLine(
                        "Identifiant",
                        dto.getUserId() != null
                                ? String.valueOf(getUser(dto.getUserId()).getPublicId())
                                : "-",
                        false
                )
        );

        userCell.addElement(
                createInformationLine(
                        "Date de naissance",
                        dto.getUserId() != null
                                ? String.valueOf(formatDate(getUser(dto.getUserId()).getProfile().getDateBirth()))
                                : "-",
                        false
                )
        );

        userCell.addElement(
                createInformationLine(
                        "Adresse",
                        dto.getUserId() != null
                                ? String.valueOf(getUser(dto.getUserId()).getProfile().getAddress())
                                : "-",
                        false
                )
        );

        parties.addCell(userCell);

        document.add(parties);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // INFORMATIONS DU CONTRAT
        // ========================================================

        document.add(
                createSectionTitle(
                        "INFORMATIONS DU CONTRAT"
                )
        );

        PdfPTable contractTable =
                new PdfPTable(2);

        contractTable.setWidthPercentage(100);

        contractTable.setWidths(
                new float[]{
                        3,
                        2
                }
        );

        addKeyValueRow(
                contractTable,
                "Type de contrat",
                formatContractType(
                        dto.getContractType()
                )
        );

        addKeyValueRow(
                contractTable,
                "Date de début",
                formatDate(dto.getStartDate())
        );

        addKeyValueRow(
                contractTable,
                "Date de fin",
                getEndDateLabel(
                        dto.getContractType(),
                        dto.getEndDate()
                )
        );

        addKeyValueRow(
                contractTable,
                "Rémunération mensuelle",
                formatAmount(dto.getMonthlySalary())
        );

        addKeyValueRow(
                contractTable,
                "Statut",
                formatContractStatus(
                        dto.getContractStatus()
                )
        );

        document.add(contractTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // DESCRIPTION DU CONTRAT
        // ========================================================

        document.add(
                createSectionTitle(
                        getContractSectionTitle(
                                dto.getContractType()
                        )
                )
        );

        Paragraph description =
                new Paragraph(
                        getContractDescription(
                                dto,
                                setting
                        ),
                        VALUE_FONT
                );

        description.setLeading(14);

        document.add(description);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // CONDITIONS SPÉCIFIQUES
        // ========================================================

        document.add(
                createSectionTitle(
                        "CONDITIONS PARTICULIÈRES"
                )
        );

        Paragraph conditions =
                new Paragraph();

        conditions.setFont(VALUE_FONT);
        conditions.setLeading(14);

        addSpecificConditions(
                conditions,
                dto.getContractType(),
                setting
        );

        document.add(conditions);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // ADMINISTRATION
        // ========================================================

        document.add(
                createSectionTitle(
                        "INFORMATIONS ADMINISTRATIVES"
                )
        );

        PdfPTable adminTable =
                new PdfPTable(2);

        adminTable.setWidthPercentage(100);

        adminTable.setWidths(
                new float[]{
                        3,
                        2
                }
        );

        addKeyValueRow(
                adminTable,
                "Date de création",
                formatDateTime(
                        dto.getCreatedAt()
                )
        );

        addKeyValueRow(
                adminTable,
                "Administrateur",
                safe(dto.getAdminLastName())
                        + " "
                        + safe(dto.getAdminFirstName())
        );

        addKeyValueRow(
                adminTable,
                "Statut du contrat",
                formatContractStatus(
                        dto.getContractStatus()
                )
        );

        document.add(adminTable);

        document.add(
                new Paragraph(" ")
        );

        // ========================================================
        // CLAUSES GÉNÉRALES
        // ========================================================

        document.add(
                createSectionTitle(
                        "CLAUSES GÉNÉRALES"
                )
        );

        Paragraph generalClauses =
                new Paragraph();

        generalClauses.setFont(VALUE_FONT);
        generalClauses.setLeading(14);

        addGeneralClauses(
                generalClauses,
                dto,
                setting
        );

        document.add(generalClauses);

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
                        getEmployeeSignatureLabel(
                                dto.getContractType()
                        )
                )
        );

        signatures.addCell(
                createSignatureCell(
                        "Signature / Cachet de "
                                + safe(setting.getNameApp())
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
                                + LocalDateTime.now()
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
    // TITRE CONTRAT
    // ============================================================

    private String getContractTitle(
            ContractType type
    ) {

        if (type == null) {
            return "CONTRAT";
        }

        return switch (type) {

            case CDI ->
                    "CONTRAT DE TRAVAIL À DURÉE INDÉTERMINÉE";

            case CDD ->
                    "CONTRAT DE TRAVAIL À DURÉE DÉTERMINÉE";

            case STAGE ->
                    "CONVENTION DE STAGE";

            case ALTERNANCE ->
                    "CONTRAT D'ALTERNANCE";

            default ->
                    "CONTRAT";
        };
    }

    // ============================================================
    // SOUS-TITRE
    // ============================================================

    private String getContractSubtitle(
            ContractType type
    ) {

        if (type == null) {
            return "Document contractuel";
        }

        return switch (type) {

            case CDI ->
                    "Contrat de travail sans limitation de durée";

            case CDD ->
                    "Contrat de travail conclu pour une durée déterminée";

            case STAGE ->
                    "Convention encadrant la période de stage";

            case ALTERNANCE ->
                    "Contrat combinant formation théorique et activité professionnelle";

            default ->
                    "Document contractuel";
        };
    }

    // ============================================================
    // LABEL UTILISATEUR
    // ============================================================

    private String getEmployeeLabel(
            ContractType type
    ) {

        if (type == null) {
            return "BÉNÉFICIAIRE";
        }

        return switch (type) {

            case CDI, CDD ->
                    "SALARIÉ";

            case STAGE ->
                    "STAGIAIRE";

            case ALTERNANCE ->
                    "ALTERNANT";

            default ->
                    "BÉNÉFICIAIRE";
        };
    }

    // ============================================================
    // TITRE SECTION
    // ============================================================

    private String getContractSectionTitle(
            ContractType type
    ) {

        if (type == null) {
            return "OBJET DU CONTRAT";
        }

        return switch (type) {

            case CDI, CDD ->
                    "OBJET DU CONTRAT DE TRAVAIL";

            case STAGE ->
                    "OBJET DU STAGE";

            case ALTERNANCE ->
                    "OBJET DE L'ALTERNANCE";

            default ->
                    "OBJET DU CONTRAT";
        };
    }

    // ============================================================
    // DESCRIPTION
    // ============================================================

    private String getContractDescription(
            ContractResponseDto dto,
            Setting setting
    ) {

        String employeeName =
                safe(dto.getUserLastName())
                        + " "
                        + safe(dto.getUserFirstName());

        String company =
                safe(setting.getNameApp());

        String start =
                formatDate(dto.getStartDate());

        String end =
                formatDate(dto.getEndDate());

        String salary =
                formatAmount(dto.getMonthlySalary());

        if (dto.getContractType() == null) {
            return
                    "Le présent document formalise la relation "
                            + "contractuelle entre "
                            + company
                            + " et "
                            + employeeName
                            + ".";
        }

        return switch (dto.getContractType()) {

            case CDI ->

                    "Le présent contrat formalise l'engagement de "
                            + employeeName
                            + " par "
                            + company
                            + " dans le cadre d'un contrat de travail "
                            + "à durée indéterminée. "
                            + "La relation contractuelle prend effet "
                            + "à compter du "
                            + start
                            + ". "
                            + "La rémunération mensuelle indiquée dans "
                            + "le présent document est de "
                            + salary
                            + ".";

            case CDD ->

                    "Le présent contrat formalise l'engagement de "
                            + employeeName
                            + " par "
                            + company
                            + " dans le cadre d'un contrat de travail "
                            + "à durée déterminée. "
                            + "Le contrat prend effet le "
                            + start
                            + " et est prévu jusqu'au "
                            + end
                            + ". "
                            + "La rémunération mensuelle prévue est de "
                            + salary
                            + ".";

            case STAGE ->

                    "Le présent document encadre la période de stage "
                            + "de "
                            + employeeName
                            + " au sein de "
                            + company
                            + ". "
                            + "Le stage débute le "
                            + start
                            + " et est prévu jusqu'au "
                            + end
                            + ". "
                            + "L'indemnité ou rémunération mensuelle "
                            + "indiquée dans le système est de "
                            + salary
                            + ".";

            case ALTERNANCE ->

                    "Le présent document formalise l'accueil de "
                            + employeeName
                            + " au sein de "
                            + company
                            + " dans le cadre d'un contrat d'alternance. "
                            + "La période contractuelle commence le "
                            + start
                            + " et est prévue jusqu'au "
                            + end
                            + ". "
                            + "La rémunération mensuelle indiquée est de "
                            + salary
                            + ".";

            default ->

                    "Le présent document formalise la relation "
                            + "contractuelle entre "
                            + company
                            + " et "
                            + employeeName
                            + ".";
        };
    }

    // ============================================================
    // CONDITIONS SPÉCIFIQUES
    // ============================================================

    private void addSpecificConditions(
            Paragraph paragraph,
            ContractType type,
            Setting setting
    ) {

        String company =
                safe(setting.getNameApp());

        if (type == null) {

            paragraph.add(
                    "1. Les parties s'engagent à respecter les "
                            + "conditions définies dans le présent contrat.\n\n"
            );

            return;
        }

        switch (type) {

            case CDI -> {

                paragraph.add(
                        "1. Le présent contrat est conclu à durée "
                                + "indéterminée entre "
                                + company
                                + " et le salarié identifié ci-dessus.\n\n"
                );

                paragraph.add(
                        "2. Le salarié exerce ses fonctions dans le "
                                + "respect des règles, procédures et "
                                + "instructions applicables au sein "
                                + "de l'entreprise.\n\n"
                );

                paragraph.add(
                        "3. La rémunération mensuelle est celle "
                                + "indiquée dans la section financière "
                                + "du présent document.\n\n"
                );

                paragraph.add(
                        "4. La fin du contrat intervient conformément "
                                + "aux dispositions légales et "
                                + "contractuelles applicables."
                );
            }

            case CDD -> {

                paragraph.add(
                        "1. Le présent contrat est conclu pour une "
                                + "durée déterminée.\n\n"
                );

                paragraph.add(
                        "2. Les dates de début et de fin indiquées "
                                + "dans le présent document constituent "
                                + "la période contractuelle enregistrée.\n\n"
                );

                paragraph.add(
                        "3. Le salarié s'engage à exercer ses fonctions "
                                + "pendant la période contractuelle "
                                + "dans le respect des règles de "
                                + "l'entreprise.\n\n"
                );

                paragraph.add(
                        "4. Toute prolongation, modification ou "
                                + "renouvellement du contrat doit faire "
                                + "l'objet d'un document ou d'une "
                                + "validation appropriée."
                );
            }

            case STAGE -> {

                paragraph.add(
                        "1. Le stage a pour objectif de permettre au "
                                + "stagiaire de mettre en pratique ses "
                                + "connaissances et d'acquérir une "
                                + "expérience professionnelle.\n\n"
                );

                paragraph.add(
                        "2. Le stagiaire s'engage à respecter les "
                                + "horaires, consignes, règles internes "
                                + "et obligations de confidentialité "
                                + "applicables au sein de "
                                + company
                                + ".\n\n"
                );

                paragraph.add(
                        "3. La période de stage correspond aux dates "
                                + "indiquées dans la section "
                                + "« Informations du contrat ».\n\n"
                );

                paragraph.add(
                        "4. Le présent document ne doit pas être "
                                + "interprété comme un contrat de "
                                + "travail lorsque la réglementation "
                                + "applicable au stage prévoit un "
                                + "régime distinct."
                );
            }

            case ALTERNANCE -> {

                paragraph.add(
                        "1. L'alternance associe une période de "
                                + "formation théorique et une activité "
                                + "professionnelle au sein de "
                                + company
                                + ".\n\n"
                );

                paragraph.add(
                        "2. L'alternant s'engage à respecter les "
                                + "règles de l'entreprise ainsi que "
                                + "les obligations liées à sa formation.\n\n"
                );

                paragraph.add(
                        "3. Les dates de début et de fin indiquées "
                                + "dans le présent contrat correspondent "
                                + "à la période contractuelle "
                                + "enregistrée.\n\n"
                );

                paragraph.add(
                        "4. Toute modification du parcours ou de la "
                                + "période contractuelle doit être "
                                + "formalisée conformément aux "
                                + "dispositions applicables."
                );
            }
        }
    }

    // ============================================================
    // CLAUSES GÉNÉRALES
    // ============================================================

    private void addGeneralClauses(
            Paragraph paragraph,
            ContractResponseDto dto,
            Setting setting
    ) {

        paragraph.add(
                "1. Les informations figurant dans le présent "
                        + "document correspondent aux données "
                        + "enregistrées dans le système de gestion "
                        + "de "
                        + safe(setting.getNameApp())
                        + ".\n\n"
        );

        paragraph.add(
                "2. Les parties déclarent avoir pris connaissance "
                        + "des informations figurant dans le présent "
                        + "document.\n\n"
        );

        paragraph.add(
                "3. Toute modification du contrat doit être "
                        + "formalisée et enregistrée par les personnes "
                        + "habilitées.\n\n"
        );

        paragraph.add(
                "4. Les parties s'engagent à respecter les "
                        + "dispositions légales et réglementaires "
                        + "applicables à la relation contractuelle.\n\n"
        );

        paragraph.add(
                "5. En cas de divergence entre les informations "
                        + "du présent document et un document "
                        + "contractuel signé ultérieurement, les "
                        + "dispositions juridiquement applicables "
                        + "au contrat concerné prévalent."
        );
    }

    // ============================================================
    // DATE FIN
    // ============================================================

    private String getEndDateLabel(
            ContractType type,
            LocalDate endDate
    ) {

        if (type == ContractType.CDI) {
            return "Sans date de fin";
        }

        return formatDate(endDate);
    }

    // ============================================================
    // TYPE
    // ============================================================

    private String formatContractType(
            ContractType type
    ) {

        if (type == null) {
            return "-";
        }

        return switch (type) {

            case CDI ->
                    "CDI";

            case CDD ->
                    "CDD";

            case STAGE ->
                    "Stage";

            case ALTERNANCE ->
                    "Alternance";

            default ->
                    type.name();
        };
    }

    // ============================================================
    // STATUT
    // ============================================================

    private String formatContractStatus(
            ContractStatus status
    ) {

        if (status == null) {
            return "-";
        }

        return switch (status) {

            default ->
                    formatEnum(status.name());
        };
    }

    private String formatEnum(
            String value
    ) {

        if (value == null || value.isBlank()) {
            return "-";
        }

        String result =
                value.replace("_", " ")
                        .toLowerCase();

        return Character.toUpperCase(
                result.charAt(0)
        ) + result.substring(1);
    }

    // ============================================================
    // SIGNATURE
    // ============================================================

    private String getEmployeeSignatureLabel(
            ContractType type
    ) {

        if (type == null) {
            return "Signature du bénéficiaire";
        }

        return switch (type) {

            case CDI, CDD ->
                    "Signature du salarié";

            case STAGE ->
                    "Signature du stagiaire";

            case ALTERNANCE ->
                    "Signature de l'alternant";

            default ->
                    "Signature du bénéficiaire";
        };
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
    // SIGNATURE CELL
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
                )
                .replace(",", " ")
                + " FCFA";
    }

    // ============================================================
    // DATE
    // ============================================================

    private String formatDate(
            LocalDate date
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
            LocalDateTime date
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

    // ============================================================
    // USER
    // ============================================================

    private User getUser(
            Long id
    ) {

        if (id == null) {

            throw new BadRequestException(
                    "L'identifiant de l'utilisateur est obligatoire."
            );
        }

        return userRepository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Utilisateur introuvable."
                                )
                );
    }
}