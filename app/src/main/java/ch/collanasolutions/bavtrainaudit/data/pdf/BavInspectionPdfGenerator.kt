// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.pdf

import android.content.Context
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveTrainAuditEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonErrorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ActiveWagonWithErrors
import ch.collanasolutions.bavtrainaudit.data.local.entities.AuditorEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.ErrorCatalogueEntity
import ch.collanasolutions.bavtrainaudit.data.local.entities.EvuEntity
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.events.Event
import com.itextpdf.kernel.events.IEventHandler
import com.itextpdf.kernel.events.PdfDocumentEvent
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.geom.Rectangle
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfPage
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.canvas.PdfCanvas
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject
import com.itextpdf.layout.Canvas
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.Border
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.AreaBreak
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.properties.AreaBreakType
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.itextpdf.layout.properties.VerticalAlignment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ch.collanasolutions.bavtrainaudit.ui.state.enums.TrainLanguage
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Data class containing all information needed to generate the PDF
 */
data class PdfReportData(
    val trainAudit: ActiveTrainAuditEntity,
    val evu: EvuEntity?,
    val controlNumber: Int,
    val wagonsWithErrors: List<ActiveWagonWithErrors> = emptyList(),
    val measureText: String = "",
    val protocolCreatedAt: Long = System.currentTimeMillis(),
    val controlledWagons: Int = 0,
    val trainAuditorForSignature: AuditorEntity?,
    val errorCatalogueMap: Map<String, ErrorCatalogueEntity> = emptyMap()
)

class BavInspectionPdfGenerator(private val context: Context) {

    companion object {
        private const val LOGO_ASSET_PATH = "logo/Logo_RGB_farbig_EN_positiv.png"
        private const val LEGAL_NOTICE_DE_PATH = "LegalNotes_DE.pdf"
        private const val LEGAL_NOTICE_FR_PATH = "LegalNotes_FR.pdf"
        private const val LEGAL_NOTICE_IT_PATH = "LegalNotes_IT.pdf"
        private const val HEADER_HEIGHT = 30f
        private const val FOOTER_HEIGHT = 30f
        private const val MARGIN_LEFT = 50f
        private const val MARGIN_RIGHT = 50f
        private const val MARGIN_TOP = 70f
        private const val MARGIN_BOTTOM = 50f
        
        // Colors
        private val GRAY_BACKGROUND = DeviceRgb(230, 230, 230)
        private val LIGHT_GRAY_BACKGROUND = DeviceRgb(245, 245, 245)
        private val YELLOW_BACKGROUND = DeviceRgb(255, 255, 200)
        private val CYAN_COLOR = DeviceRgb(0, 159, 218)
        private val RED_COLOR = DeviceRgb(255, 45, 48)
    }

    /**
     * PDF generation state
     */
    sealed class PdfGenerationState {
        object Idle : PdfGenerationState()
        object InProgress : PdfGenerationState()
        data class Success(val filePath: String) : PdfGenerationState()
        data class Error(val message: String, val exception: Throwable? = null) : PdfGenerationState()
    }

    private val _pdfState = MutableStateFlow<PdfGenerationState>(PdfGenerationState.Idle)
    val pdfState: StateFlow<PdfGenerationState> = _pdfState.asStateFlow()

    /**
     * Creates the inspection report PDF
     * @param outputPath The file path where the PDF will be saved
     * @param reportData The data to include in the report
     */
    fun createInspectionReport(outputPath: String, reportData: PdfReportData) {
        _pdfState.value = PdfGenerationState.InProgress

        try {
            val writer = PdfWriter(outputPath)
            val pdfDoc = PdfDocument(writer)
            val document = Document(pdfDoc, PageSize.A4)

            // Set margins to leave space for header and footer
            document.setMargins(MARGIN_TOP, MARGIN_RIGHT, MARGIN_BOTTOM, MARGIN_LEFT)

            // Resolve translations based on selected language
            val translations = PdfTranslations.forLanguage(TrainLanguage.fromCode(reportData.trainAudit.trainLanguage))

            // Placeholder for total page count – filled after all pages are created
            val totalPagePlaceholder = PdfFormXObject(Rectangle(0f, 0f, 20f, 10f))

            // Add event handlers for header and footer
            val headerFooterHandler = HeaderFooterEventHandler(
                trainNumber = reportData.trainAudit.trainNumber.toString(),
                trainDate = formatDate(reportData.trainAudit.trainDate),
                trainStation = reportData.trainAudit.trainControlStation ?: "",
                protocolCreatedAt = reportData.protocolCreatedAt,
                translations = translations,
                totalPagePlaceholder = totalPagePlaceholder
            )
            pdfDoc.addEventHandler(PdfDocumentEvent.END_PAGE, headerFooterHandler)

            // Add first page content
            addFirstPageContent(document, reportData)

            // Append legal notice pages from pre-formatted asset PDF
            val language = TrainLanguage.fromCode(reportData.trainAudit.trainLanguage)
            addLegalNoticePages(document, pdfDoc, language)

            // Fill the total-page placeholder now that all pages exist
            val totalPages = pdfDoc.numberOfPages
            PdfCanvas(totalPagePlaceholder, pdfDoc).let { xObjPdfCanvas ->
                Canvas(xObjPdfCanvas, Rectangle(0f, 0f, 20f, 10f)).use { canvas ->
                    canvas.add(Paragraph(totalPages.toString())
                        .setFontSize(9f)
                        .setItalic()
                        .setMargins(0f, 0f, 0f, 0f))
                }
            }

            document.close()

            // Log total pages for debugging
            Timber.d("Total pages in document: $totalPages")

            _pdfState.value = PdfGenerationState.Success(outputPath)
            Timber.i("PDF generation successful: $outputPath")
        } catch (e: Exception) {
            val errorMsg = "Failed to generate PDF: ${e.message}"
            _pdfState.value = PdfGenerationState.Error(errorMsg, e)
            Timber.e(e, errorMsg)
            throw e
        }
    }

    /**
     * Reset the PDF generation state
     */
    fun resetState() {
        _pdfState.value = PdfGenerationState.Idle
    }

    /**
     * Adds the first page content: logo, recipient info, and train info table
     */
    private fun addFirstPageContent(document: Document, reportData: PdfReportData) {
        val trainAudit = reportData.trainAudit
        val evu = reportData.evu
        val year = extractYear(trainAudit.trainDate)
        val trainID = trainAudit.trainId
        val translations = PdfTranslations.forLanguage(TrainLanguage.fromCode(trainAudit.trainLanguage))

        // Main layout table: Logo on left, Recipient on right
        val mainTable = Table(UnitValue.createPercentArray(floatArrayOf(55f, 45f)))
            .useAllAvailableWidth()
            .setMarginBottom(15f)

        // Left column: Logo and Control Number
        val leftCell = Cell().setBorder(Border.NO_BORDER)
        
        // Add logo
        try {
            val logoData = loadLogoFromAssets()
            if (logoData != null) {
                val image = Image(ImageDataFactory.create(logoData))
                    .setWidth(200f)
                    .setMarginBottom(10f)
                leftCell.add(image)
            }
        } catch (e: Exception) {
            Timber.w(e, "Could not load logo image")
            // Add text fallback
            leftCell.add(Paragraph("Schweizerische Eidgenossenschaft")
                .setFontSize(10f)
                .setBold())
            leftCell.add(Paragraph("Confédération suisse")
                .setFontSize(9f)
                .setItalic())
            leftCell.add(Paragraph("Confederazione Svizzera")
                .setFontSize(9f)
                .setItalic())
            leftCell.add(Paragraph("Confederaziun svizra")
                .setFontSize(9f)
                .setItalic())
        }

        // Add federal office name below logo
        leftCell.add(Paragraph(translations.federalOffice)
            .setFontSize(9f)
            .setBold()
            .setMarginTop(5f))

        // Add TrainID
        leftCell.add(Paragraph()
            .add(Text("ID: ").setFontSize(10f))
            //.add(Text("${reportData.controlNumber}").setFontSize(10f).setBold())
            //.add(Text("   / $year").setFontSize(10f))
            .add(Text("$trainID").setFontSize(10f).setBold())
            .setMarginTop(15f))

        mainTable.addCell(leftCell)

        // Right column: Recipient info in gray box
        val rightCell = Cell().setBorder(Border.NO_BORDER)
        
        // Urgent email header
        rightCell.add(Paragraph(translations.urgentEmailTo)
            .setFontSize(10f)
            .setBold()
            .setUnderline()
            .setTextAlignment(TextAlignment.LEFT)
            .setMarginBottom(5f))

        // EVU info box
        val evuBox = Table(1)
            .useAllAvailableWidth()
            .setBackgroundColor(GRAY_BACKGROUND)
            .setBorder(SolidBorder(0.5f))

        val evuInfo = buildEvuInfoString(evu)
        evuBox.addCell(Cell()
            .add(Paragraph(evuInfo).setFontSize(9f))
            .setBorder(Border.NO_BORDER)
            .setPadding(8f))

        rightCell.add(evuBox)
        mainTable.addCell(rightCell)

        document.add(mainTable)

        // Title
        document.add(Paragraph(translations.reportTitle)
            .setFontSize(14f)
            .setBold()
            .setMarginTop(15f)
            .setMarginBottom(10f))

        // Subtitle
        document.add(Paragraph(translations.reportSubtitle)
            .setFontSize(10f)
            .setMarginBottom(10f))

        // Train details table
        addTrainDetailsTable(document, trainAudit, year, reportData.controlledWagons, translations)
        
        // Massnahmen section
        addMassnahmenSection(document, reportData.measureText, translations)
        
        // Bemerkungen section
        addBemerkungenSection(document, trainAudit.comments, translations)
        
        // Defects header and entries
        val language = TrainLanguage.fromCode(trainAudit.trainLanguage)
        addDefectsSection(document, reportData.wagonsWithErrors, reportData.errorCatalogueMap, language, translations)

        // Signature section
        addSignatureSection(document, reportData.trainAuditorForSignature, translations)
    }

    /**
     * Adds the train details table with all inspection information
     */
    private fun addTrainDetailsTable(document: Document, trainAudit: ActiveTrainAuditEntity, year: String, controlledWagons: Int, t: PdfTranslations) {
        // Row 1: Zug, am, in
        val row1Table = Table(UnitValue.createPercentArray(floatArrayOf(8f, 17f, 8f, 17f, 8f, 42f)))
            .useAllAvailableWidth()
            .setBorder(SolidBorder(0.5f))

        row1Table.addCell(createLabelCell(t.train))
        row1Table.addCell(createValueCell(trainAudit.trainNumber.toString()))
        row1Table.addCell(createLabelCell(t.onDate))
        row1Table.addCell(createValueCell(formatDate(trainAudit.trainDate)))
        row1Table.addCell(createLabelCell(t.inStation))
        row1Table.addCell(createValueCell(trainAudit.trainControlStation ?: "").setBold())

        document.add(row1Table)

        // Row 2: von, nach
        val row2Table = Table(UnitValue.createPercentArray(floatArrayOf(8f, 42f, 8f, 42f)))
            .useAllAvailableWidth()
            .setBorder(SolidBorder(0.5f))

        row2Table.addCell(createLabelCell(t.from))
        row2Table.addCell(createValueCell(trainAudit.trainStartStation ?: ""))
        row2Table.addCell(createLabelCell(t.to))
        row2Table.addCell(createValueCell(trainAudit.trainEndStation ?: ""))

        document.add(row2Table)

        // Row 3: EVU, Debi, von (time), bis (time)
        val row3Table = Table(UnitValue.createPercentArray(floatArrayOf(8f, 17f, 8f, 17f, 8f, 17f, 8f, 17f)))
            .useAllAvailableWidth()
            .setBorder(SolidBorder(0.5f))

        row3Table.addCell(createLabelCell(t.evu))
        row3Table.addCell(createValueCell(trainAudit.trainIdEvu ?: ""))
        row3Table.addCell(createLabelCell(t.debi))
        row3Table.addCell(createValueCell(trainAudit.trainDebiCode?.toString() ?: ""))
        row3Table.addCell(createLabelCell(t.timeFrom))
        row3Table.addCell(createValueCell(formatTime(trainAudit.startTime)))
        row3Table.addCell(createLabelCell(t.timeTo))
        row3Table.addCell(createValueCell(formatTime(trainAudit.endTime)))

        document.add(row3Table)

        // Row 4: kontrollierte Wagen, davon RID
        val row4Table = Table(UnitValue.createPercentArray(floatArrayOf(25f, 12f, 20f, 12f, 31f)))
            .useAllAvailableWidth()
            .setBorder(SolidBorder(0.5f))

        row4Table.addCell(createLabelCell(t.controlledWagons))
        row4Table.addCell(createValueCell(controlledWagons.toString()))
        row4Table.addCell(createLabelCell(t.ofWhichRid))
        row4Table.addCell(createValueCell(trainAudit.wagonRid?.toString() ?: "0"))
        row4Table.addCell(Cell().setBorder(Border.NO_BORDER)) // Empty cell

        document.add(row4Table)
    }

    /**
     * Adds the Massnahmen (Measures) section with yellow background
     */
    private fun addMassnahmenSection(document: Document, measureText: String, t: PdfTranslations) {
        // Massnahmen title
        document.add(Paragraph(t.measures)
            .setFontSize(10f)
            .setBold()
            .setMarginTop(15f)
            .setMarginBottom(5f))

        // Yellow box with measure text
        val defaultMeasureText = t.textMissing
        
        val textToDisplay = measureText.ifBlank { defaultMeasureText }
        
        val measuresBox = Table(1)
            .useAllAvailableWidth()
            .setBackgroundColor(YELLOW_BACKGROUND)
            .setBorder(SolidBorder(0.5f))
            .setMarginBottom(10f)

        measuresBox.addCell(Cell()
            .add(Paragraph(textToDisplay).setFontSize(9f))
            .setBorder(Border.NO_BORDER)
            .setPadding(8f))

        document.add(measuresBox)
    }

    /**
     * Adds the Bemerkungen (Remarks) section
     */
    private fun addBemerkungenSection(document: Document, comments: String, t: PdfTranslations) {
        document.add(Paragraph(t.remarks)
            .setFontSize(10f)
            .setBold()
            .setMarginTop(10f))
        
        if (comments.isNotBlank()) {
            document.add(Paragraph(comments)
                .setFontSize(9f)
                .setMarginBottom(10f))
        } else {
            document.add(Paragraph(" ")
                .setFontSize(9f)
                .setMarginBottom(10f))
        }
    }

    /**
     * Adds the defects section header and all wagon error entries
     */
    private fun addDefectsSection(
        document: Document,
        wagonsWithErrors: List<ActiveWagonWithErrors>,
        errorCatalogueMap: Map<String, ErrorCatalogueEntity>,
        language: TrainLanguage,
        t: PdfTranslations
    ) {
        // Defects header with full-width underline
        val defectsHeader = Paragraph(t.defectsHeader)
            .setFontSize(10f)
            .setBold()
            .setMarginTop(15f)
            .setMarginBottom(5f)
        document.add(defectsHeader)
        
        // Full width separator line
        addFullWidthLine(document)
        
        // Add each wagon error entry
        for (wagonWithErrors in wagonsWithErrors) {
            for (error in wagonWithErrors.errors) {
                val catalogueEntry = errorCatalogueMap[error.errorCode]
                addWagonErrorEntry(document, wagonWithErrors.wagon.wagonNr, wagonWithErrors.wagon.unoGs, error, catalogueEntry, language, t)
                // Add separator line after each entry
                addFullWidthLine(document)
            }
        }
    }

    /**
     * Appends the legal notice PDF pages from assets.
     * Uses AreaBreak to create new pages (triggering the HeaderFooterEventHandler
     * for automatic header/footer and page numbering), then draws the asset PDF
     * page content via PdfCanvas at the original coordinates.
     *
     * Note: The asset PDFs should leave sufficient top (~70 pt) and bottom (~50 pt)
     * margins so their content does not overlap with the report header/footer.
     */
    private fun addLegalNoticePages(
        document: Document,
        pdfDoc: PdfDocument,
        language: TrainLanguage
    ) {
        val assetPath = when (language) {
            TrainLanguage.DE -> LEGAL_NOTICE_DE_PATH
            TrainLanguage.FR -> LEGAL_NOTICE_FR_PATH
            TrainLanguage.IT -> LEGAL_NOTICE_IT_PATH
        }
        try {
            context.assets.open(assetPath).use { inputStream ->
                val assetPdf = PdfDocument(PdfReader(inputStream))
                for (i in 1..assetPdf.numberOfPages) {
                    // AreaBreak creates a new page through the Document layout engine,
                    // which triggers the HeaderFooterEventHandler for header/footer.
                    document.add(AreaBreak(AreaBreakType.NEXT_PAGE))

                    // Copy the asset page as a FormXObject and draw it on the new page
                    val xObject = assetPdf.getPage(i).copyAsFormXObject(pdfDoc)
                    val currentPage = pdfDoc.getPage(pdfDoc.numberOfPages)
                    val canvas = PdfCanvas(currentPage)
                    canvas.addXObjectAt(xObject, 0f, 0f)
                    canvas.release()
                }
                assetPdf.close()
            }
        } catch (e: Exception) {
            Timber.w(e, "Could not append legal notice PDF from assets: $assetPath")
        }
    }

    /**
     * Adds the signature section footer
     */
    private fun addSignatureSection(document: Document, signature: AuditorEntity?, t: PdfTranslations) {
        // Two-column table: empty left half, signature in right half
        val signatureTable = Table(UnitValue.createPercentArray(floatArrayOf(50f, 50f)))
            .useAllAvailableWidth()
            .setMarginTop(10f)

        // Empty left cell
        signatureTable.addCell(Cell()
            .setBorder(Border.NO_BORDER))

        // Right cell with all signature content
        signatureTable.addCell(Cell()
            .add(Paragraph("${t.federalOfficeUpper}\n").setFontSize(10f))
            .add(Paragraph("${t.divisionSecurity}\n" +
                    t.sectionSurveillance).setFontSize(10f).setMarginBottom(5f))
            .add(Paragraph("${signature!!.nameAuditor} ${signature!!.vornameAuditor}\n" +
                    "${signature.mobiltelefonAuditor}").setFontSize(10f).setMarginBottom(5f))
            .setBorder(Border.NO_BORDER))

        document.add(signatureTable)
    }


        /**
     * Adds a full-width horizontal line
     */
    private fun addFullWidthLine(document: Document) {
        val lineTable = Table(1)
            .useAllAvailableWidth()
            .setBorderTop(SolidBorder(ColorConstants.BLACK, 0.5f))
            .setMarginTop(5f)
            .setMarginBottom(10f)
        
        lineTable.addCell(Cell()
            .setBorder(Border.NO_BORDER)
            .setHeight(1f))
        
        document.add(lineTable)
    }

    /**
     * Adds a single wagon error entry
     */
    private fun addWagonErrorEntry(
        document: Document,
        wagonNr: String,
        unoGS: String,
        error: ActiveWagonErrorEntity,
        catalogueEntry: ErrorCatalogueEntity?,
        language: TrainLanguage,
        t: PdfTranslations
    ) {
        // Resolve translated fields from catalogue, falling back to active_wagon_error (German)
        val chapter = resolveChapter(catalogueEntry, language) ?: error.errorChapter
        val measure = resolveMeasure(catalogueEntry, language) ?: error.errorMeasure
        val measureForDescr = resolveMeasureForDescription(catalogueEntry, language) ?: ""
        val abhilfe = resolveAbhilfe(catalogueEntry, language) ?: error.errorAbhlifel

        // Determine if it's a loading unit or wagon based on error chapter
        val isLoadingUnit = chapter.contains("ILU", ignoreCase = true) ||
                           chapter.contains(t.loadingUnit, ignoreCase = true)
        val wagonLabel = if (isLoadingUnit) t.loadingUnit else t.wagon
        
        // Main table for the error entry
        val mainTable = Table(UnitValue.createPercentArray(floatArrayOf(18f, 32f, 18f, 32f)))
            .useAllAvailableWidth()
            .setMarginBottom(5f)
        
        // Row 1: Wagon type + number, Wagenhalter
        mainTable.addCell(Cell()
            .add(Paragraph(wagonLabel).setFontSize(9f).setBold())
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        mainTable.addCell(Cell()
            .add(Paragraph()
                .add(Text("${t.wagonNumber}\n").setFontSize(8f))
                .add(Text(wagonNr).setFontSize(9f).setBold()))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        mainTable.addCell(Cell()
            .add(Paragraph()
                .add(Text("${t.wagonOwner}\n").setFontSize(8f))
                .add(Text(error.carOwner).setFontSize(9f).setBold()))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        mainTable.addCell(Cell()
            .add(Paragraph()
                .add(Text("UNO G/S:\n").setFontSize(8f))
                .add(Text(unoGS).setFontSize(9f).setFontColor(RED_COLOR).setBold()))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        // Row 2: Fehlercode + Kl., Massnahme BAV
        mainTable.addCell(Cell()
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        mainTable.addCell(Cell()
            .add(Paragraph()
                .add(Text("${t.errorCode}\n").setFontSize(8f))
                .add(Text(error.errorCode).setFontSize(9f).setBold()))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))

        mainTable.addCell(Cell()
            .add(Paragraph()
                .add(Text("${t.errorClass}\n").setFontSize(8f))
                .add(Text(error.errorKlasse).setFontSize(9f).setBold()))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))

        mainTable.addCell(Cell()
            .add(Paragraph()
                .add(Text("${t.measureBav}\n").setFontSize(8f))
                .add(Text(measure).setFontSize(9f).setBold()))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))

        document.add(mainTable)
        
        // Description section
        val descriptionTable = Table(UnitValue.createPercentArray(floatArrayOf(18f, 82f)))
            .useAllAvailableWidth()
            .setMarginBottom(5f)
        
        descriptionTable.addCell(Cell()
            .add(Paragraph(t.description).setFontSize(9f))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        // Build description from error catalogue (translated) or fallback to error entity (German)
        val descriptionText = buildDescriptionText(error, catalogueEntry, language)
        descriptionTable.addCell(Cell()
            .add(Paragraph(descriptionText).setFontSize(9f))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        document.add(descriptionTable)
        
        // Empfohlene Massnahme (in cyan/blue italic)
        val avvTable = Table(UnitValue.createPercentArray(floatArrayOf(18f, 82f)))
            .useAllAvailableWidth()
            .setMarginBottom(5f)
        
        avvTable.addCell(Cell()
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        avvTable.addCell(Cell()
            .add(Paragraph()
                .add(Text(t.recommendedMeasure).setFontSize(8f).setItalic().setFontColor(CYAN_COLOR))
                .add(Text("$measureForDescr $abhilfe").setFontSize(8f).setItalic().setFontColor(CYAN_COLOR)))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))
        
        document.add(avvTable)
        
        // Bemerkungen BAV
        val remarksTable = Table(UnitValue.createPercentArray(floatArrayOf(18f, 82f)))
            .useAllAvailableWidth()
            .setMarginBottom(5f)
        
        remarksTable.addCell(Cell()
            .add(Paragraph(t.remarksBav).setFontSize(9f).setBold().setItalic())
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))

        remarksTable.addCell(Cell()
            .add(Paragraph(error.comments).setFontSize(9f))
            .setBorder(Border.NO_BORDER)
            .setPadding(2f))

        document.add(remarksTable)
    }

    /**
     * Builds the description text from error catalogue fields in the selected language.
     * Falls back to the German-only fields stored in active_wagon_error if no catalogue entry is found.
     */
    private fun buildDescriptionText(
        error: ActiveWagonErrorEntity,
        catalogueEntry: ErrorCatalogueEntity?,
        language: TrainLanguage
    ): String {
        val department: String
        val subgroup: String
        val deficit: String
        val kriterien: String

        if (catalogueEntry != null) {
            department = when (language) {
                TrainLanguage.DE -> catalogueEntry.abteilungDe
                TrainLanguage.FR -> catalogueEntry.abteilungFr
                TrainLanguage.IT -> catalogueEntry.abteilungIt
            }
            subgroup = when (language) {
                TrainLanguage.DE -> catalogueEntry.untergruppeDe
                TrainLanguage.FR -> catalogueEntry.untergruppeFr
                TrainLanguage.IT -> catalogueEntry.untergruppeIt
            }
            deficit = when (language) {
                TrainLanguage.DE -> catalogueEntry.l1MangelDe
                TrainLanguage.FR -> catalogueEntry.l1MangelFr
                TrainLanguage.IT -> catalogueEntry.l1MangelIt
            }
            kriterien = when (language) {
                TrainLanguage.DE -> catalogueEntry.l1KriterienDe
                TrainLanguage.FR -> catalogueEntry.l1KriterienFr
                TrainLanguage.IT -> catalogueEntry.l1KriterienIt
            }
        } else {
            // Fallback to German-only fields from active_wagon_error
            department = error.errorDepartment
            subgroup = error.errorSubgroup
            deficit = error.errorDeficit
            kriterien = error.errorKriterien
        }

        return listOf(department, subgroup, deficit, kriterien)
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }

    /**
     * Resolves the chapter text from the error catalogue for the given language.
     */
    private fun resolveChapter(catalogueEntry: ErrorCatalogueEntity?, language: TrainLanguage): String? {
        return catalogueEntry?.let {
            when (language) {
                TrainLanguage.DE -> it.kapitelDe
                TrainLanguage.FR -> it.kapitelFr
                TrainLanguage.IT -> it.kapitelIt
            }
        }
    }

    /**
     * Resolves the measure text from the error catalogue for the given language.
     */
    private fun resolveMeasure(catalogueEntry: ErrorCatalogueEntity?, language: TrainLanguage): String? {
        return catalogueEntry?.let {
            when (language) {
                TrainLanguage.DE -> it.massnahmeNsaDe
                TrainLanguage.FR -> it.massnahmeNsaFr
                TrainLanguage.IT -> it.massnahmeNsaIt
            }
        }
    }

    /**
     * Resolves the measure for description text from the error catalogue for the given language.
     */
    private fun resolveMeasureForDescription(catalogueEntry: ErrorCatalogueEntity?, language: TrainLanguage): String? {
        return catalogueEntry?.let {
            when (language) {
                TrainLanguage.DE -> it.l1MassnahmeDe
                TrainLanguage.FR -> it.l1MassnahmeFr
                TrainLanguage.IT -> it.l1MassnahmeIt
            }
        }
    }

    /**
     * Resolves the remedy (Abhilfe) text from the error catalogue for the given language.
     */
    private fun resolveAbhilfe(catalogueEntry: ErrorCatalogueEntity?, language: TrainLanguage): String? {
        return catalogueEntry?.let {
            when (language) {
                TrainLanguage.DE -> it.l1AbhlifeDe
                TrainLanguage.FR -> it.l1AbhlifeFr
                TrainLanguage.IT -> it.l1AbhlifeIt
            }
        }
    }

    /**
     * Builds the EVU information string for the recipient box
     */
    private fun buildEvuInfoString(evu: EvuEntity?): String {
        if (evu == null) {
            return "EVU Information nicht verfügbar" // Fallback; PDF content is translated elsewhere
        }

        val sb = StringBuilder()
        sb.appendLine(evu.nameUnternehmen)
        
        evu.adresseStrasseUnternehmen?.let { 
            if (it.isNotBlank()) sb.appendLine(it) 
        }
        
        val plzOrt = listOfNotNull(
            evu.plzUnternehmen?.takeIf { it.isNotBlank() },
            evu.ortUnternehmen?.takeIf { it.isNotBlank() }
        ).joinToString(" ")
        if (plzOrt.isNotBlank()) {
            sb.appendLine(plzOrt)
        }
        
        evu.hotlineUnternehmen?.let { 
            if (it.isNotBlank()) sb.appendLine(it) 
        }
        
        evu.eMailUnternehmen?.let { 
            if (it.isNotBlank()) sb.append(it) 
        }
        
        return sb.toString().trimEnd()
    }

    /**
     * Loads the logo image from assets
     */
    private fun loadLogoFromAssets(): ByteArray? {
        return try {
            val inputStream: InputStream = context.assets.open(LOGO_ASSET_PATH)
            val outputStream = ByteArrayOutputStream()
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            outputStream.toByteArray()
        } catch (e: Exception) {
            Timber.w(e, "Failed to load logo from assets")
            null
        }
    }

    private fun createLabelCell(text: String): Cell {
        return Cell()
            .add(Paragraph(text).setFontSize(9f))
            .setBorder(SolidBorder(0.5f))
            .setPadding(3f)
            .setBackgroundColor(LIGHT_GRAY_BACKGROUND)
    }

    private fun createValueCell(text: String): Cell {
        return Cell()
            .add(Paragraph(text).setFontSize(9f))
            .setBorder(SolidBorder(0.5f))
            .setPadding(3f)
    }

    private fun formatDate(dateString: String): String {
        return try {
            // Assuming input is ISO format (yyyy-MM-dd)
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd.MM.yyyy", Locale.GERMAN)
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    private fun formatTime(timeString: String?): String {
        if (timeString.isNullOrBlank()) return ""
        return try {
            // Input is ISO datetime format (yyyy-MM-dd'T'HH:mm)
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMAN)
            val date = inputFormat.parse(timeString)
            date?.let { outputFormat.format(it) } ?: timeString
        } catch (e: Exception) {
            timeString
        }
    }

    private fun extractYear(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            val calendar = Calendar.getInstance()
            date?.let {
                calendar.time = it
                calendar.get(Calendar.YEAR).toString()
            } ?: Calendar.getInstance().get(Calendar.YEAR).toString()
        } catch (e: Exception) {
            Calendar.getInstance().get(Calendar.YEAR).toString()
        }
    }

    /**
     * Event handler for adding header and footer to every page
     */
    private inner class HeaderFooterEventHandler(
        private val trainNumber: String,
        private val trainDate: String,
        private val trainStation: String,
        private val protocolCreatedAt: Long,
        private val translations: PdfTranslations,
        private val totalPagePlaceholder: PdfFormXObject
    ) : IEventHandler {

        override fun handleEvent(event: Event) {
            val docEvent = event as PdfDocumentEvent
            val pdfDoc = docEvent.document
            val page = docEvent.page
            val pageSize = page.pageSize
            val currentPageNumber = pdfDoc.getPageNumber(page)

            val pdfCanvas = PdfCanvas(page.newContentStreamBefore(), page.resources, pdfDoc)

            // Draw header
            drawHeader(pdfCanvas, pdfDoc, page, pageSize, currentPageNumber)

            // Draw footer
            drawFooter(pdfCanvas, pdfDoc, page, pageSize)

            pdfCanvas.release()
        }

        private fun drawHeader(
            pdfCanvas: PdfCanvas,
            pdfDoc: PdfDocument,
            page: PdfPage,
            pageSize: Rectangle,
            currentPageNumber: Int
        ) {
            val headerY = pageSize.top - 35f
            val headerRect = Rectangle(
                MARGIN_LEFT,
                headerY,
                pageSize.width - MARGIN_LEFT - MARGIN_RIGHT,
                HEADER_HEIGHT
            )

            Canvas(pdfCanvas, headerRect).use { canvas ->
                // Create header table
            val headerTable = Table(UnitValue.createPercentArray(floatArrayOf(70f, 30f)))
                    .useAllAvailableWidth()

                // Left side: Train info
                val leftContent = Paragraph()
                    .add(Text(translations.trainNumber).setFontSize(9f).setItalic())
                    .add(Text(trainNumber).setFontSize(9f).setBold())
                    .add(Text("     ${translations.controlDate}").setFontSize(9f).setItalic())
                    .add(Text(trainDate).setFontSize(9f))
                    .add(Text("  ${translations.controlStation}").setFontSize(9f).setItalic())
                    .add(Text(trainStation).setFontSize(9f))

                headerTable.addCell(Cell()
                    .add(leftContent)
                    .setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE))

                // Right side: Page number – "Seite X von" is written now,
                // the total is a placeholder filled after all pages exist.
                val parts = translations.pageXOfY.split("%d")
                val pageInfo = Paragraph()
                    .add(Text("${parts[0]}$currentPageNumber${parts[1]}").setFontSize(9f).setItalic())
                    .add(Image(totalPagePlaceholder).setMarginTop(2.3f).setMarginBottom(-2.3f))

                headerTable.addCell(Cell()
                    .add(pageInfo)
                    .setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE))

                canvas.add(headerTable)
            }
        }

        private fun drawFooter(
            pdfCanvas: PdfCanvas,
            pdfDoc: PdfDocument,
            page: PdfPage,
            pageSize: Rectangle
        ) {
            val footerY = MARGIN_BOTTOM - 20f
            val footerRect = Rectangle(
                MARGIN_LEFT,
                footerY,
                pageSize.width - MARGIN_LEFT - MARGIN_RIGHT,
                FOOTER_HEIGHT
            )

            Canvas(pdfCanvas, footerRect).use { canvas ->
                // Format protocol creation date/time
                val dateFormat = SimpleDateFormat("EEEE, d. MMMM yyyy", Locale.GERMAN)
                val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.GERMAN)
                val createdDate = java.util.Date(protocolCreatedAt)
                val dateStr = dateFormat.format(createdDate)
                val timeStr = timeFormat.format(createdDate)

                // Create footer table
                val footerTable = Table(UnitValue.createPercentArray(floatArrayOf(70f, 30f)))
                    .useAllAvailableWidth()

                // Left side: Protocol created
                val leftContent = Paragraph()
                    .add(Text(translations.protocolCreated).setFontSize(8f).setItalic())
                    .add(Text(dateStr).setFontSize(8f))

                footerTable.addCell(Cell()
                    .add(leftContent)
                    .setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE))

                // Right side: Time
                val rightContent = Paragraph(timeStr)
                    .setFontSize(8f)

                footerTable.addCell(Cell()
                    .add(rightContent)
                    .setBorder(Border.NO_BORDER)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE))

                canvas.add(footerTable)
            }
        }
    }
}
