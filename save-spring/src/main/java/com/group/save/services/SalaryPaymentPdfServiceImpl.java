package com.group.save.services;

import com.group.save.dto.SalaryPaymentResponseDto;
import com.group.save.entity.Setting;
import com.group.save.entity.User;
import com.group.save.entity.UserProfile;
import com.group.save.enums.SalaryPaymentMethod;
import com.group.save.enums.SalaryPaymentStatus;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.repository.SettingRepository;
import com.group.save.repository.UserRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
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

@Service
public class SalaryPaymentPdfServiceImpl implements SalaryPaymentPdfService {

    @Value("${app.backend.url}")
    private String backendUrl;

    /*
     * =========================================================
     * COULEURS
     * =========================================================
     */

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


    /*
     * =========================================================
     * POLICES
     * =========================================================
     */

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

    private static final Font NET_AMOUNT_FONT =
            new Font(
                    Font.HELVETICA,
                    14,
                    Font.BOLD,
                    SUCCESS_COLOR
            );


    /*
     * =========================================================
     * REPOSITORIES
     * =========================================================
     */

    private final SettingRepository settingRepository;

    private final UserRepository userRepository;


    /*
     * =========================================================
     * CONSTRUCTEUR
     * =========================================================
     */

    public SalaryPaymentPdfServiceImpl(
            SettingRepository settingRepository,
            UserRepository userRepository
    ) {
        this.settingRepository = settingRepository;
        this.userRepository = userRepository;
    }


    /*
     * =========================================================
     * GENERATE
     * =========================================================
     */

    @Override
    public byte[] generate(
            SalaryPaymentResponseDto dto
    ) throws Exception {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Le paiement salarial ne peut pas être null."
            );
        }


        /*
         * =====================================================
         * RÉCUPÉRER ENTREPRISE
         * =====================================================
         */

        Setting setting = getSetting();


        /*
         * =====================================================
         * RÉCUPÉRER UTILISATEUR
         * =====================================================
         */

        User user = getUser(
                dto.getUserId()
        );


        /*
         * =====================================================
         * STREAM
         * =====================================================
         */

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();


        /*
         * =====================================================
         * DOCUMENT A4
         * =====================================================
         */

        Document document =
                new Document(
                        PageSize.A4,
                        36,
                        36,
                        40,
                        45
                );


        /*
         * =====================================================
         * WRITER
         * =====================================================
         */

        PdfWriter writer =
                PdfWriter.getInstance(
                        document,
                        outputStream
                );


        /*
         * =====================================================
         * FOOTER
         * =====================================================
         */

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


        /*
         * =====================================================
         * OUVERTURE
         * =====================================================
         */

        document.open();


        /*
         * =====================================================
         * HEADER
         * =====================================================
         */

        document.add(
                createHeader(setting)
        );


        /*
         * ESPACE
         */

        document.add(
                new Paragraph(" ")
        );


        /*
         * =====================================================
         * TITRE BULLETIN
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
                        "BULLETIN DE PAIE",
                        TITLE_FONT
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        titleCell.addElement(title);


        if (dto.getSalaryMonth() != null) {

            Paragraph period =
                    new Paragraph(
                            "Période : "
                                    + dto.getSalaryMonth(),
                            new Font(
                                    Font.HELVETICA,
                                    9,
                                    Font.NORMAL,
                                    DARK_GRAY
                            )
                    );

            period.setAlignment(
                    Element.ALIGN_CENTER
            );

            titleCell.addElement(period);
        }


        titleTable.addCell(
                titleCell
        );


        document.add(
                titleTable
        );


        /*
         * =====================================================
         * RÉFÉRENCE / STATUT / PAIEMENT
         * =====================================================
         */

        document.add(
                new Paragraph(" ")
        );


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
                safe(dto.getReference())
        );


        addInfoBox(
                referenceTable,
                "STATUT",
                dto.getStatus() != null
                        ? formatStatus(dto.getStatus())
                        : "-"
        );


        addInfoBox(
                referenceTable,
                "MODE DE PAIEMENT",
                dto.getPaymentMethod() != null
                        ? formatPaymentMethod(dto.getPaymentMethod())
                        : "-"
        );


        document.add(
                referenceTable
        );


        /*
         * =====================================================
         * INFORMATIONS EMPLOYEUR / SALARIÉ
         * =====================================================
         */

        document.add(
                new Paragraph(" ")
        );


        PdfPTable employeeTable =
                new PdfPTable(2);

        employeeTable.setWidthPercentage(100);

        employeeTable.setWidths(
                new float[]{
                        1,
                        1
                }
        );


        /*
         * =====================================================
         * EMPLOYEUR
         * =====================================================
         */

        PdfPCell employerCell =
                createInformationContainer();


        employerCell.addElement(
                createSectionTitle(
                        "EMPLOYEUR"
                )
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


        employeeTable.addCell(
                employerCell
        );


        /*
         * =====================================================
         * SALARIÉ
         * =====================================================
         */

        PdfPCell employeeCell =
                createInformationContainer();


        employeeCell.addElement(
                createSectionTitle(
                        "SALARIÉ"
                )
        );


        UserProfile profile =
                user.getProfile();


        /*
         * NOM COMPLET
         */

        String fullName =
                getFullName(
                        profile,
                        dto
                );


        employeeCell.addElement(
                createInformationLine(
                        "Nom et prénom",
                        fullName,
                        true
                )
        );


        /*
         * IDENTIFIANT
         */

        employeeCell.addElement(
                createInformationLine(
                        "Identifiant",
                        dto.getUserId() != null
                                ? String.valueOf(
                                dto.getUserId()
                        )
                                : "-",
                        false
                )
        );


        /*
         * FONCTION
         */

        if (profile != null) {

            employeeCell.addElement(
                    createInformationLine(
                            "Fonction",
                            safe(
                                    profile.getProfession()
                            ),
                            false
                    )
            );
        }


        /*
         * TÉLÉPHONE
         */

        if (profile != null) {

            employeeCell.addElement(
                    createInformationLine(
                            "Téléphone",
                            safe(
                                    profile.getPhone()
                            ),
                            false
                    )
            );
        }


        /*
         * EMAIL
         */

        employeeCell.addElement(
                createInformationLine(
                        "Email",
                        safe(
                                user.getEmail()
                        ),
                        false
                )
        );


        employeeTable.addCell(
                employeeCell
        );


        document.add(
                employeeTable
        );


        /*
         * =====================================================
         * DÉTAIL RÉMUNÉRATION
         * =====================================================
         */

        document.add(
                new Paragraph(" ")
        );


        Paragraph salaryTitle =
                new Paragraph(
                        "DÉTAIL DE LA RÉMUNÉRATION",
                        new Font(
                                Font.HELVETICA,
                                11,
                                Font.BOLD,
                                PRIMARY_COLOR
                        )
                );


        salaryTitle.setSpacingAfter(6);


        document.add(
                salaryTitle
        );


        PdfPTable salaryTable =
                new PdfPTable(3);

        salaryTable.setWidthPercentage(100);

        salaryTable.setWidths(
                new float[]{
                        4,
                        2,
                        2
                }
        );


        addSalaryHeader(
                salaryTable,
                "ÉLÉMENT",
                "TYPE",
                "MONTANT"
        );


        /*
         * SALAIRE BRUT
         */

        addSalaryRow(
                salaryTable,
                "Salaire brut",
                "Gain",
                dto.getGrossAmount()
        );


        /*
         * INDEMNITÉ
         */

        addSalaryRow(
                salaryTable,
                "Indemnité",
                "Gain",
                dto.getIndemnity()
        );


        /*
         * DÉDUCTION
         */

        addSalaryRow(
                salaryTable,
                "Déduction",
                "Retenue",
                dto.getDeduction()
        );


        document.add(
                salaryTable
        );


        /*
         * =====================================================
         * RÉCAPITULATIF
         * =====================================================
         */

        document.add(
                new Paragraph(" ")
        );


        PdfPTable summary =
                new PdfPTable(2);

        summary.setWidthPercentage(100);

        summary.setWidths(
                new float[]{
                        3,
                        1.5f
                }
        );


        addSummaryRow(
                summary,
                "Salaire brut",
                dto.getGrossAmount()
        );


        addSummaryRow(
                summary,
                "Indemnités",
                dto.getIndemnity()
        );


        addSummaryRow(
                summary,
                "Déductions",
                dto.getDeduction()
        );


        /*
         * NET À PAYER
         */

        PdfPCell netLabel =
                new PdfPCell(
                        new Phrase(
                                "NET À PAYER",
                                new Font(
                                        Font.HELVETICA,
                                        11,
                                        Font.BOLD,
                                        Color.WHITE
                                )
                        )
                );


        netLabel.setBackgroundColor(
                PRIMARY_COLOR
        );


        netLabel.setPadding(9);


        netLabel.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );


        PdfPCell netValue =
                new PdfPCell(
                        new Phrase(
                                formatAmount(
                                        dto.getNetAmount()
                                ),
                                NET_AMOUNT_FONT
                        )
                );


        netValue.setBackgroundColor(
                SUCCESS_BACKGROUND
        );


        netValue.setPadding(9);


        netValue.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );


        summary.addCell(
                netLabel
        );


        summary.addCell(
                netValue
        );


        document.add(
                summary
        );


        /*
         * =====================================================
         * INFORMATIONS DU PAIEMENT
         * =====================================================
         */

        document.add(
                new Paragraph(" ")
        );


        Paragraph paymentTitle =
                new Paragraph(
                        "INFORMATIONS DU PAIEMENT",
                        new Font(
                                Font.HELVETICA,
                                11,
                                Font.BOLD,
                                PRIMARY_COLOR
                        )
                );


        paymentTitle.setSpacingAfter(6);


        document.add(
                paymentTitle
        );


        PdfPTable paymentTable =
                new PdfPTable(2);

        paymentTable.setWidthPercentage(100);

        paymentTable.setWidths(
                new float[]{
                        2,
                        4
                }
        );


        /*
         * DATE
         */

        addKeyValueRow(
                paymentTable,
                "Date du paiement",
                dto.getPaymentDate() != null
                        ? dto.getPaymentDate()
                        .format(
                                DateTimeFormatter.ofPattern(
                                        "dd/MM/yyyy HH:mm"
                                )
                        )
                        : "-"
        );


        /*
         * RÉFÉRENCE
         */

        addKeyValueRow(
                paymentTable,
                "Référence",
                safe(
                        dto.getReference()
                )
        );


        /*
         * STATUT
         */

        addKeyValueRow(
                paymentTable,
                "Statut",
                dto.getStatus() != null
                        ? formatStatus(dto.getStatus())
                        : "-"
        );


        /*
         * MODE DE PAIEMENT
         */

        addKeyValueRow(
                paymentTable,
                "Mode de paiement",
                dto.getPaymentMethod() != null
                        ? formatPaymentMethod(dto.getPaymentMethod())
                        : "-"
        );


        /*
         * DESCRIPTION
         */

        if (dto.getDescription() != null
                && !dto.getDescription().isBlank()) {

            addKeyValueRow(
                    paymentTable,
                    "Description",
                    dto.getDescription()
            );
        }


        /*
         * NOTES
         */

        if (dto.getNotes() != null
                && !dto.getNotes().isBlank()) {

            addKeyValueRow(
                    paymentTable,
                    "Notes",
                    dto.getNotes()
            );
        }


        document.add(
                paymentTable
        );


        /*
         * =====================================================
         * INFORMATIONS CRÉATION
         * =====================================================
         */

        if (dto.getCreatedAt() != null) {

            document.add(
                    new Paragraph(" ")
            );


            Paragraph created =
                    new Paragraph(
                            "Bulletin généré à partir du paiement "
                                    + safe(
                                    dto.getReference()
                            )
                                    + " • Créé le "
                                    + dto.getCreatedAt()
                                    .format(
                                            DateTimeFormatter.ofPattern(
                                                    "dd/MM/yyyy HH:mm"
                                            )
                                    ),
                            SMALL_FONT
                    );


            created.setAlignment(
                    Element.ALIGN_LEFT
            );


            document.add(
                    created
            );
        }


        /*
         * =====================================================
         * SIGNATURES
         * =====================================================
         */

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
                        "Signature du salarié"
                )
        );


        signatures.addCell(
                createSignatureCell(
                        "Signature / Cachet de l'employeur"
                )
        );


        document.add(
                signatures
        );


        /*
         * =====================================================
         * FERMETURE
         * =====================================================
         */

        document.close();


        return outputStream.toByteArray();
    }


    /*
     * =========================================================
     * HEADER PROFESSIONNEL
     * =========================================================
     *
     * STRUCTURE :
     *
     *             RÉPUBLIQUE DU CONGO
     *           Travail • Unité • Progrès
     *
     *       LOGO       |      ENTREPRISE
     *                  |      Adresse
     *                  |      Téléphone
     *                  |      Email
     *
     * =========================================================
     */

    @Override
    public PdfPTable createHeader(
            Setting setting
    ) throws Exception {


        /*
         * =====================================================
         * TABLE PRINCIPALE
         * =====================================================
         */

        PdfPTable mainHeader =
                new PdfPTable(1);

        mainHeader.setWidthPercentage(100);


        /*
         * =====================================================
         * RÉPUBLIQUE DU CONGO
         * =====================================================
         */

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


        republicCell.addElement(
                republic
        );


        republicCell.addElement(
                motto
        );


        mainHeader.addCell(
                republicCell
        );


        /*
         * =====================================================
         * HEADER LOGO + ENTREPRISE
         * =====================================================
         */

        PdfPTable companyHeader =
                new PdfPTable(2);

        companyHeader.setWidthPercentage(100);


        /*
         * IMPORTANT :
         *
         * Première colonne = LOGO À GAUCHE
         * Deuxième colonne = ENTREPRISE À DROITE
         */

        companyHeader.setWidths(
                new float[]{
                        1.4f,
                        5f
                }
        );


        /*
         * =====================================================
         * CELLULE LOGO - GAUCHE
         * =====================================================
         */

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


        logoCell.setPadding(
                5
        );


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


                /*
                 * Taille maximale du logo
                 */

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


                /*
                 * ALIGNEMENT À GAUCHE
                 */

                logo.setAlignment(
                        Element.ALIGN_LEFT
                );


                logoCell.addElement(
                        logo
                );


            } catch (Exception e) {


                Paragraph placeholder =
                        new Paragraph(
                                "LOGO",
                                COMPANY_FONT
                        );


                placeholder.setAlignment(
                        Element.ALIGN_LEFT
                );


                logoCell.addElement(
                        placeholder
                );
            }


        } else {


            Paragraph placeholder =
                    new Paragraph(
                            "LOGO",
                            COMPANY_FONT
                    );


            placeholder.setAlignment(
                    Element.ALIGN_LEFT
            );


            logoCell.addElement(
                    placeholder
            );
        }


        /*
         * =====================================================
         * CELLULE ENTREPRISE - DROITE
         * =====================================================
         */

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


        companyCell.setPaddingLeft(
                12
        );


        /*
         * NOM ENTREPRISE
         */

        Paragraph companyName =
                new Paragraph(
                        safe(
                                setting.getNameApp()
                        ),
                        COMPANY_FONT
                );


        companyName.setAlignment(
                Element.ALIGN_LEFT
        );


        companyName.setSpacingAfter(
                5
        );


        companyCell.addElement(
                companyName
        );


        /*
         * ADRESSE
         */

        if (setting.getAddress() != null
                && !setting.getAddress().isBlank()) {


            Paragraph address =
                    new Paragraph(
                            safe(
                                    setting.getAddress()
                            ),
                            COMPANY_INFO_FONT
                    );


            companyCell.addElement(
                    address
            );
        }


        /*
         * TÉLÉPHONE
         */

        if (setting.getPhone() != null
                && !setting.getPhone().isBlank()) {


            Paragraph phone =
                    new Paragraph(
                            "Tél. : "
                                    + safe(
                                    setting.getPhone()
                            ),
                            COMPANY_INFO_FONT
                    );


            companyCell.addElement(
                    phone
            );
        }


        /*
         * EMAIL
         */

        if (setting.getEmail() != null
                && !setting.getEmail().isBlank()) {


            Paragraph email =
                    new Paragraph(
                            "Email : "
                                    + safe(
                                    setting.getEmail()
                            ),
                            COMPANY_INFO_FONT
                    );


            companyCell.addElement(
                    email
            );
        }


        /*
         * =====================================================
         * AJOUT DES DEUX CELLULES
         * =====================================================
         */

        companyHeader.addCell(
                logoCell
        );


        companyHeader.addCell(
                companyCell
        );


        /*
         * =====================================================
         * CONTENEUR DU HEADER
         * =====================================================
         */

        PdfPCell companyHeaderContainer =
                new PdfPCell(
                        companyHeader
                );


        companyHeaderContainer.setBorder(
                Rectangle.NO_BORDER
        );


        companyHeaderContainer.setPadding(
                0
        );


        mainHeader.addCell(
                companyHeaderContainer
        );


        /*
         * =====================================================
         * LIGNE DE SÉPARATION
         * =====================================================
         */

        PdfPCell separator =
                new PdfPCell();


        separator.setBorder(
                Rectangle.BOTTOM
        );


        separator.setBorderColor(
                BORDER_COLOR
        );


        separator.setBorderWidth(
                0.8f
        );


        separator.setFixedHeight(
                6
        );


        mainHeader.addCell(
                separator
        );


        return mainHeader;
    }


    /*
     * =========================================================
     * TITRE DE SECTION
     * =========================================================
     */

    private Paragraph createSectionTitle(
            String text
    ) {


        PdfPTable titleTable =
                new PdfPTable(1);


        titleTable.setWidthPercentage(
                100
        );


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


        cell.setPadding(
                5
        );


        cell.setHorizontalAlignment(
                Element.ALIGN_LEFT
        );


        titleTable.addCell(
                cell
        );


        Paragraph paragraph =
                new Paragraph();


        paragraph.add(
                titleTable
        );


        paragraph.setSpacingAfter(
                6
        );


        return paragraph;
    }


    /*
     * =========================================================
     * CONTAINER INFORMATIONS
     * =========================================================
     */

    private PdfPCell createInformationContainer() {


        PdfPCell cell =
                new PdfPCell();


        cell.setBorderColor(
                BORDER_COLOR
        );


        cell.setBorderWidth(
                0.8f
        );


        cell.setPadding(
                7
        );


        cell.setBackgroundColor(
                Color.WHITE
        );


        return cell;
    }


    /*
     * =========================================================
     * LIGNE INFORMATION
     * =========================================================
     */

    private Paragraph createInformationLine(
            String label,
            String value,
            boolean boldValue
    ) {


        Paragraph paragraph =
                new Paragraph();


        paragraph.setSpacingAfter(
                3
        );


        paragraph.add(
                new Chunk(
                        label + " : ",
                        LABEL_FONT
                )
        );


        paragraph.add(
                new Chunk(
                        value,
                        boldValue
                                ? VALUE_BOLD_FONT
                                : VALUE_FONT
                )
        );


        return paragraph;
    }


    /*
     * =========================================================
     * INFO BOX
     * =========================================================
     */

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


        cell.setBorderWidth(
                0.6f
        );


        cell.setPadding(
                6
        );


        Paragraph labelParagraph =
                new Paragraph(
                        label,
                        LABEL_FONT
                );


        Paragraph valueParagraph =
                new Paragraph(
                        value,
                        VALUE_BOLD_FONT
                );


        labelParagraph.setSpacingAfter(
                2
        );


        cell.addElement(
                labelParagraph
        );


        cell.addElement(
                valueParagraph
        );


        table.addCell(
                cell
        );
    }


    /*
     * =========================================================
     * SALARY HEADER
     * =========================================================
     */

    private void addSalaryHeader(
            PdfPTable table,
            String first,
            String second,
            String third
    ) {


        addTableHeaderCell(
                table,
                first
        );


        addTableHeaderCell(
                table,
                second
        );


        addTableHeaderCell(
                table,
                third
        );
    }


    /*
     * =========================================================
     * TABLE HEADER CELL
     * =========================================================
     */

    private void addTableHeaderCell(
            PdfPTable table,
            String text
    ) {


        PdfPCell cell =
                new PdfPCell(
                        new Phrase(
                                text,
                                new Font(
                                        Font.HELVETICA,
                                        8,
                                        Font.BOLD,
                                        Color.WHITE
                                )
                        )
                );


        cell.setBackgroundColor(
                PRIMARY_COLOR
        );


        cell.setPadding(
                6
        );


        cell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );


        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );


        table.addCell(
                cell
        );
    }


    /*
     * =========================================================
     * SALARY ROW
     * =========================================================
     */

    private void addSalaryRow(
            PdfPTable table,
            String label,
            String type,
            BigDecimal amount
    ) {


        PdfPCell labelCell =
                new PdfPCell(
                        new Phrase(
                                label,
                                VALUE_FONT
                        )
                );


        PdfPCell typeCell =
                new PdfPCell(
                        new Phrase(
                                type,
                                VALUE_FONT
                        )
                );


        PdfPCell amountCell =
                new PdfPCell(
                        new Phrase(
                                formatAmount(amount),
                                VALUE_FONT
                        )
                );


        labelCell.setPadding(
                6
        );


        typeCell.setPadding(
                6
        );


        amountCell.setPadding(
                6
        );


        amountCell.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );


        table.addCell(
                labelCell
        );


        table.addCell(
                typeCell
        );


        table.addCell(
                amountCell
        );
    }


    /*
     * =========================================================
     * SUMMARY ROW
     * =========================================================
     */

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


        labelCell.setPadding(
                6
        );


        valueCell.setPadding(
                6
        );


        labelCell.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );


        valueCell.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );


        table.addCell(
                labelCell
        );


        table.addCell(
                valueCell
        );
    }


    /*
     * =========================================================
     * KEY / VALUE
     * =========================================================
     */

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
                                value,
                                VALUE_FONT
                        )
                );


        keyCell.setBackgroundColor(
                LIGHT_GRAY
        );


        keyCell.setPadding(
                6
        );


        valueCell.setPadding(
                6
        );


        table.addCell(
                keyCell
        );


        table.addCell(
                valueCell
        );
    }


    /*
     * =========================================================
     * SIGNATURE
     * =========================================================
     */

    private PdfPCell createSignatureCell(
            String text
    ) {


        PdfPCell cell =
                new PdfPCell();


        cell.setBorder(
                Rectangle.NO_BORDER
        );


        cell.setPadding(
                8
        );


        Paragraph title =
                new Paragraph(
                        text,
                        LABEL_FONT
                );


        title.setAlignment(
                Element.ALIGN_CENTER
        );


        cell.addElement(
                title
        );


        cell.addElement(
                new Paragraph(
                        "\n\n"
                )
        );


        Paragraph line =
                new Paragraph(
                        "____________________________",
                        SMALL_FONT
                );


        line.setAlignment(
                Element.ALIGN_CENTER
        );


        cell.addElement(
                line
        );


        return cell;
    }


    /*
     * =========================================================
     * NOM COMPLET
     * =========================================================
     */

    private String getFullName(
            UserProfile profile,
            SalaryPaymentResponseDto dto
    ) {


        if (profile != null) {

            String firstName =
                    profile.getFirstName();

            String lastName =
                    profile.getLastName();


            boolean hasFirstName =
                    firstName != null
                            && !firstName.isBlank();


            boolean hasLastName =
                    lastName != null
                            && !lastName.isBlank();


            if (hasFirstName
                    && hasLastName) {

                return firstName.trim()
                        + " "
                        + lastName.trim();
            }


            if (hasFirstName) {
                return firstName.trim();
            }


            if (hasLastName) {
                return lastName.trim();
            }
        }


        return safe(
                dto.getUserName()
        );
    }


    /*
     * =========================================================
     * FORMAT MONTANT
     * =========================================================
     */

    private String formatAmount(
            BigDecimal amount
    ) {


        if (amount == null) {
            return "0,00 FCFA";
        }


        return String.format(
                "%,.2f",
                amount
        ).replace(
                ",",
                " "
        ) + " FCFA";
    }


    /*
     * =========================================================
     * SAFE
     * =========================================================
     */

    private String safe(
            String value
    ) {


        return value == null
                || value.isBlank()
                ? "-"
                : value;
    }


    /*
     * =========================================================
     * GET USER
     * =========================================================
     */

    private User getUser(
            Long userId
    ) {


        return findUserById(
                userId
        );
    }


    /*
     * =========================================================
     * GET SETTING
     * =========================================================
     */

    private Setting getSetting() {


        return settingRepository
                .findFirstByOrderByIdAsc()
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Paramètre introuvable."
                                )
                );
    }


    /*
     * =========================================================
     * ADD HEADER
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
                                new Font(
                                        Font.HELVETICA,
                                        9,
                                        Font.BOLD
                                )
                        )
                );


        cell.setBackgroundColor(
                Color.LIGHT_GRAY
        );


        cell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );


        cell.setPadding(
                6
        );


        table.addCell(
                cell
        );
    }


    /*
     * =========================================================
     * FIND USER
     * =========================================================
     */

    private User findUserById(
            Long userId
    ) {


        if (userId == null) {

            throw new BadRequestException(
                    "L'identifiant de l'utilisateur est obligatoire."
            );
        }


        return userRepository
                .findById(userId)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Utilisateur introuvable."
                                )
                );
    }


    private String formatStatus(
            SalaryPaymentStatus status
    ) {
        if (status == null) {
            return "-";
        }

        return switch (status) {
            case PENDING -> "En attente";
            case PAID -> "Payé";
            case CANCELLED -> "Annulé";
        };
    }

    private String formatPaymentMethod(
            SalaryPaymentMethod method
    ) {
        if (method == null) {
            return "-";
        }

        return switch (method) {

            case BANK_TRANSFER ->
                    "Virement bancaire";

            case CASH ->
                    "Espèces";

            case MOBILE ->
                    "Mobile Money";

            case CHECK ->
                    "Chèque";
        };
    }
}
