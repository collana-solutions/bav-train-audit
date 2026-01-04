package ch.collanasolutions.bavtrainaudit.data.pdf

import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import com.itextpdf.kernel.font.PdfFont
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.File

class BavInspectionPdfGenerator {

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

    fun createInspectionReport(outputPath: String) {
        _pdfState.value = PdfGenerationState.InProgress
        
        try {
        val writer = PdfWriter(outputPath)
        val pdfDoc = PdfDocument(writer)
        val document = Document(pdfDoc, PageSize.A4)

        // Set margins
        document.setMargins(40f, 40f, 40f, 40f)

        // Add header
        addHeader(document)

        // Add train info section
        addTrainInfoSection(document)

        // Add defects section
        addDefectsSection(document)

        // Add footer for additional pages
        addFooterInfo(document)

        document.close()
        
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

    private fun addHeader(document: Document) {
        // Page number
        val pageInfo = Paragraph("Seite 1 von 4")
            .setFontSize(9f)
            .setTextAlignment(TextAlignment.LEFT)
        document.add(pageInfo)

        // Header table with train number, date, and station
        val headerTable = Table(UnitValue.createPercentArray(floatArrayOf(33f, 33f, 34f)))
            .useAllAvailableWidth()
            .setMarginTop(5f)

        headerTable.addCell(createHeaderCell("Zugnummer:", "40159"))
        headerTable.addCell(createHeaderCell("Kontrolldatum:", "28.08.2025"))
        headerTable.addCell(createHeaderCell("Kontrollbahnhof:", "Basel Bad Bf"))

        document.add(headerTable)

        // Control number and recipient
        val controlTable = Table(UnitValue.createPercentArray(floatArrayOf(50f, 50f)))
            .useAllAvailableWidth()
            .setMarginTop(10f)

        controlTable.addCell(createSimpleCell("Kontrolle Nr.\n3553", TextAlignment.LEFT))
        controlTable.addCell(createSimpleCell("Dringend - per E-Mail an:", TextAlignment.RIGHT))

        document.add(controlTable)

        // Title
        val title = Paragraph("Prüfprotokoll Betriebskontrolle Güterzüge BAV")
            .setFontSize(14f)
            .setBold()
            .setMarginTop(15f)
            .setMarginBottom(10f)
        document.add(title)

        // Subtitle
        val subtitle = Paragraph("Das Bundesamt für Verkehr (BAV) hat folgenden Zug kontrolliert:")
            .setFontSize(10f)
            .setMarginBottom(10f)
        document.add(subtitle)
    }

    private fun addTrainInfoSection(document: Document) {
        // Company info box
        val companyBox = Table(1)
            .useAllAvailableWidth()
            .setBackgroundColor(DeviceRgb(230, 230, 230))
            .setMarginBottom(10f)

        val companyInfo = """BLS Cargo AG
Bollwerk 27
CH-3001 Bern
+41 58 5124439
customer-care.cargo@bls.ch"""

        companyBox.addCell(Cell()
            .add(Paragraph(companyInfo).setFontSize(9f))
            .setBorder(SolidBorder(1f))
            .setPadding(8f))

        document.add(companyBox)

        // Train details table
        val trainTable = Table(UnitValue.createPercentArray(floatArrayOf(15f, 20f, 15f, 15f, 15f, 20f)))
            .useAllAvailableWidth()
            .setMarginBottom(10f)

        trainTable.addCell(createLabelValueCell("Zug:", "40159"))
        trainTable.addCell(createLabelValueCell("am:", "28.08.2025"))
        trainTable.addCell(createLabelValueCell("EVU:", "BLSC"))
        trainTable.addCell(createLabelValueCell("Debi:", "7049"))
        trainTable.addCell(createLabelValueCell("von:", "10:25"))
        trainTable.addCell(createLabelValueCell("/ 2025", ""))

        trainTable.addCell(createLabelValueCell("in:", "Basel Bad Bf"))
        trainTable.addCell(createLabelValueCell("von:", "Bierset"))
        trainTable.addCell(createLabelValueCell("nach:", "Milano Smistamento"))
        trainTable.addCell(createLabelValueCell("bis:", "11:00"))
        trainTable.addCell(createLabelValueCell("kontrollierte Wagen:", "19"))
        trainTable.addCell(createLabelValueCell("davon RID:", "0"))

        document.add(trainTable)

        // Defects header
        val defectsHeader = Paragraph("Folgende Mängel wurden festgestellt (bleibt leer, wenn keine Mängel festgestellt wurden):")
            .setFontSize(10f)
            .setMarginTop(10f)
            .setMarginBottom(10f)
        document.add(defectsHeader)
    }

    private fun addDefectsSection(document: Document) {
        // Defect 1
        addDefectEntry(document,
            wagonNumber = "31 80 4954 311-5",
            wagenhalter = "D-AAEC",
            errorCode = "5.2.3.2",
            classification = "5",
            description = """Pufferteller:
Verriefungen an den Berührungsflächen
- mehr als 2 scharfkantige Verriefungen > 3 mm Tiefe und Länge > 50 mm""",
            measure = "Aussetzen",
            bavMeasure = "L) Beheben vor Weiterfahrt",
            bavRemarks = ""
        )

        // Defect 2
        addDefectEntry(document,
            wagonNumber = "31 80 4954 230-7",
            wagenhalter = "D-AAEC",
            errorCode = "5.2.3.2",
            classification = "5",
            description = """Pufferteller:
Verriefungen an den Berührungsflächen
- mehr als 2 scharfkantige Verriefungen > 3 mm Tiefe und Länge > 50 mm""",
            measure = "Aussetzen",
            bavMeasure = "L) Beheben vor Weiterfahrt",
            bavRemarks = ""
        )

        // Defect 3
        addDefectEntry(document,
            wagonNumber = "31 80 4953 700-0",
            wagenhalter = "D-AAEC",
            errorCode = "7.5.6",
            classification = "5",
            description = """ILU: Plane, Wände:
1)Verriegelung, Verzurrung nicht ausreichend
2)Planen Spannstange / Verriegelung beschädigt, unzureichend im Eingriff
** Beanstandung bei 1) LE, mit Gurten verschlossen (max. 2 Gurten je
Seite lose; nicht die erste / letzte, nicht nebeneinander); 2) LE mit Oesen
verschlossen (max. 4 Oesen längsseitig, max. 2 Oesen stirnseitig nicht
eingeschlauft / fehlen)""",
            measure = "Aussetzen",
            bavMeasure = "L) Beheben vor Weiterfahrt",
            bavRemarks = "MAGE0451828",
            isLoadingUnit = true
        )

        // Measures box
        val measuresBox = Table(1)
            .useAllAvailableWidth()
            .setBackgroundColor(DeviceRgb(255, 255, 200))
            .setMarginTop(15f)

        val measuresText = """Massnahmen:
Die Weiterfahrt des Zuges wird verboten. Die Mängel (L) müssen vor der Weiterfahrt behoben
werden. Sobald die Mängel behoben sind, kann die Zugbereitschaft erstellt und der
Infrastrukturbetreiberin gemeldet werden. Es erfolgt keine Freigabe durch das BAV."""

        measuresBox.addCell(Cell()
            .add(Paragraph(measuresText).setFontSize(9f))
            .setBorder(SolidBorder(1f))
            .setPadding(8f))

        document.add(measuresBox)

        // Remarks section
        val remarksTitle = Paragraph("Bemerkungen:")
            .setFontSize(10f)
            .setBold()
            .setMarginTop(15f)
        document.add(remarksTitle)
    }

    private fun addDefectEntry(
        document: Document,
        wagonNumber: String,
        wagenhalter: String,
        errorCode: String,
        classification: String,
        description: String,
        measure: String,
        bavMeasure: String,
        bavRemarks: String,
        isLoadingUnit: Boolean = false
    ) {
        val defectTable = Table(UnitValue.createPercentArray(floatArrayOf(25f, 75f)))
            .useAllAvailableWidth()
            .setMarginBottom(10f)
            .setBorder(SolidBorder(1f))

        // Wagon/Loading unit number
        val wagonLabel = if (isLoadingUnit) "Ladeeinheit" else "Wagen"
        defectTable.addCell(createDefectLabelCell("Wagennummer:"))
        defectTable.addCell(createDefectValueCell("$wagonLabel $wagonNumber"))

        // Wagenhalter
        defectTable.addCell(createDefectLabelCell("Wagenhalter:"))
        defectTable.addCell(createDefectValueCell(wagenhalter))

        // Error code
        defectTable.addCell(createDefectLabelCell("Fehlercode:"))
        defectTable.addCell(createDefectValueCell("$errorCode  Kl. $classification"))

        // Description
        defectTable.addCell(createDefectLabelCell("Beschreibung:"))
        defectTable.addCell(createDefectValueCell(description))

        // Measure
        defectTable.addCell(createDefectLabelCell("Massnahme nach AVV:"))
        defectTable.addCell(createDefectValueCell(measure))

        // BAV Measure
        defectTable.addCell(createDefectLabelCell("Massnahme BAV:"))
        defectTable.addCell(createDefectValueCell(bavMeasure))

        // BAV Remarks
        defectTable.addCell(createDefectLabelCell("Bemerkungen BAV:"))
        defectTable.addCell(createDefectValueCell(bavRemarks))

        document.add(defectTable)
    }

    private fun addFooterInfo(document: Document) {
        val footer = Paragraph("\nProtokoll erstellt:\nDonnerstag, 28. August 2025 11:31:38")
            .setFontSize(8f)
            .setMarginTop(20f)
        document.add(footer)

        val inspector = Paragraph("\nSchüpfer Roger\n+41 79 619 43 86")
            .setFontSize(9f)
            .setMarginTop(10f)
        document.add(inspector)
    }

    private fun createHeaderCell(label: String, value: String): Cell {
        val content = Paragraph("$label\n$value")
            .setFontSize(9f)
        return Cell()
            .add(content)
            .setBorder(SolidBorder(1f))
            .setPadding(5f)
            .setBackgroundColor(DeviceRgb(240, 240, 240))
    }

    private fun createSimpleCell(text: String, alignment: TextAlignment): Cell {
        return Cell()
            .add(Paragraph(text).setFontSize(9f).setTextAlignment(alignment))
            .setBorder(null)
    }

    private fun createLabelValueCell(label: String, value: String): Cell {
        val content = Paragraph(label).setFontSize(8f).setBold()
            .add(Paragraph(value).setFontSize(9f))
        return Cell()
            .add(content)
            .setBorder(SolidBorder(0.5f))
            .setPadding(3f)
    }

    private fun createDefectLabelCell(label: String): Cell {
        return Cell()
            .add(Paragraph(label).setFontSize(8f).setBold())
            .setBorder(null)
            .setPadding(5f)
            .setBackgroundColor(DeviceRgb(245, 245, 245))
    }

    private fun createDefectValueCell(value: String): Cell {
        return Cell()
            .add(Paragraph(value).setFontSize(8f))
            .setBorder(null)
            .setPadding(5f)
    }
}

// Usage example
//    val generator = BavInspectionPdfGenerator()
//    generator.createInspectionReport("/path/to/output/inspection_report.pdf")
