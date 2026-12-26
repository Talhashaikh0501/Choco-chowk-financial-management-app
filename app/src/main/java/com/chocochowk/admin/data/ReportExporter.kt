package com.chocochowk.admin.data

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.chocochowk.admin.data.MoneyFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ReportExporter {

    fun exportPdf(
        context: Context,
        uri: Uri,
        event: EventEntity,
        accounts: List<DailyAccountEntity>,
        expenses: List<ExpenseEntity>
    ) {
        val income = accounts.sumOf { it.cashSalesPaise + it.upiSalesPaise }
        val cash = accounts.sumOf { it.cashSalesPaise }
        val upi = accounts.sumOf { it.upiSalesPaise }
        val expenseTotal = expenses.sumOf { it.amountPaise }

        val lines = mutableListOf<ReportLine>()
        lines += ReportLine("C.C. ADMIN", 22f, true)
        lines += ReportLine("EVENT FINANCIAL REPORT", 15f, true)
        lines += ReportLine("Generated: " + java.time.LocalDate.now().toString(), 10f)
        lines += ReportLine("", 8f)
        lines += ReportLine("Event: " + event.name, 13f, true)
        lines += ReportLine("Venue: " + event.venue.ifBlank { "Not specified" }, 11f)
        lines += ReportLine("Dates: " + event.startDate + " to " + event.endDate, 11f)
        lines += ReportLine("", 8f)
        lines += ReportLine("FINANCIAL SUMMARY", 14f, true)
        lines += ReportLine("Cash sales: " + MoneyFormatter.formatPaise(cash))
        lines += ReportLine("UPI sales: " + MoneyFormatter.formatPaise(upi))
        lines += ReportLine("Total income: " + MoneyFormatter.formatPaise(income), bold = true)
        lines += ReportLine("Total expenses: " + MoneyFormatter.formatPaise(expenseTotal), bold = true)
        lines += ReportLine("Net profit / loss: " + MoneyFormatter.formatPaise(income - expenseTotal), 13f, true)
        lines += ReportLine("", 8f)
        lines += ReportLine("DAILY ACCOUNTING", 14f, true)

        if (accounts.isEmpty()) {
            lines += ReportLine("No daily sales records.")
        } else {
            accounts.sortedBy { it.date }.forEach { account ->
                lines += ReportLine(account.date, 11f, true)
                lines += ReportLine("  Cash: " + MoneyFormatter.formatPaise(account.cashSalesPaise))
                lines += ReportLine("  UPI: " + MoneyFormatter.formatPaise(account.upiSalesPaise))
                lines += ReportLine(
                    "  Income: " + MoneyFormatter.formatPaise(
                        account.cashSalesPaise + account.upiSalesPaise
                    )
                )
                if (account.remarks.isNotBlank()) {
                    wrap(account.remarks, 76).forEach { lines += ReportLine("  " + it, 9f) }
                }
            }
        }

        lines += ReportLine("", 8f)
        lines += ReportLine("EXPENSE BREAKDOWN", 14f, true)
        if (expenses.isEmpty()) {
            lines += ReportLine("No expenses recorded.")
        } else {
            expenses.sortedWith(compareBy<ExpenseEntity> { it.expenseDate }.thenBy { it.title })
                .forEach { expense ->
                    lines += ReportLine(
                        expense.expenseDate + " | " + expense.title,
                        11f,
                        true
                    )
                    lines += ReportLine(
                        "  " + expense.category + " · " +
                            if (expense.isOneTime) "One-time" else "Daily"
                    )
                    lines += ReportLine("  Amount: " + MoneyFormatter.formatPaise(expense.amountPaise))
                    if (expense.notes.isNotBlank()) {
                        wrap(expense.notes, 76).forEach { lines += ReportLine("  " + it, 9f) }
                    }
                }
        }

        val output = context.contentResolver.openOutputStream(uri)
            ?: error("Unable to open the selected PDF destination.")
        output.use {
            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 42f
            val lineGap = 23f
            var pageNumber = 1
            var page = document.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
            var canvas = page.canvas
            var y = 58f

            fun nextPage() {
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                )
                canvas = page.canvas
                y = 58f
            }

            lines.forEach { line ->
                if (y > pageHeight - 54f) nextPage()
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = line.size
                    typeface = if (line.bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    else Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    color = android.graphics.Color.rgb(36, 33, 29)
                }
                canvas.drawText(line.text.take(95), margin, y, paint)
                y += lineGap
            }

            document.finishPage(page)
            document.writeTo(it)
            document.close()
        }
    }

    fun exportXlsx(
        context: Context,
        uri: Uri,
        event: EventEntity,
        accounts: List<DailyAccountEntity>,
        expenses: List<ExpenseEntity>
    ) {
        val cash = accounts.sumOf { it.cashSalesPaise }
        val upi = accounts.sumOf { it.upiSalesPaise }
        val income = cash + upi
        val expenseTotal = expenses.sumOf { it.amountPaise }

        val rows = mutableListOf<List<XlsxCell>>()
        fun row(vararg cells: XlsxCell) { rows += cells.toList() }

        row(XlsxCell("C.C. Admin - Event Financial Report"))
        row(XlsxCell("Event"), XlsxCell(event.name))
        row(XlsxCell("Venue"), XlsxCell(event.venue))
        row(XlsxCell("Start date"), XlsxCell(event.startDate))
        row(XlsxCell("End date"), XlsxCell(event.endDate))
        row(XlsxCell("Generated"), XlsxCell(java.time.LocalDate.now().toString()))
        row()
        row(XlsxCell("FINANCIAL SUMMARY"))
        row(XlsxCell("Cash sales"), XlsxCell(excelRupees(cash), true))
        row(XlsxCell("UPI sales"), XlsxCell(excelRupees(upi), true))
        row(XlsxCell("Total income"), XlsxCell(excelRupees(income), true))
        row(XlsxCell("Total expenses"), XlsxCell(excelRupees(expenseTotal), true))
        row(XlsxCell("Net profit / loss"), XlsxCell(excelRupees(income - expenseTotal), true))
        row()
        row(XlsxCell("DAILY ACCOUNTING"))
        row(XlsxCell("Date"), XlsxCell("Cash (INR)"), XlsxCell("UPI (INR)"), XlsxCell("Income (INR)"))
        accounts.sortedBy { it.date }.forEach { account ->
            row(
                XlsxCell(account.date),
                XlsxCell(excelRupees(account.cashSalesPaise), true),
                XlsxCell(excelRupees(account.upiSalesPaise), true),
                XlsxCell(excelRupees(account.cashSalesPaise + account.upiSalesPaise), true)
            )
        }
        row()
        row(XlsxCell("EXPENSE BREAKDOWN"))
        row(
            XlsxCell("Date"),
            XlsxCell("Expense"),
            XlsxCell("Category"),
            XlsxCell("Type"),
            XlsxCell("Amount (INR)"),
            XlsxCell("Notes")
        )
        expenses.sortedWith(compareBy<ExpenseEntity> { it.expenseDate }.thenBy { it.title })
            .forEach { expense ->
                row(
                    XlsxCell(expense.expenseDate),
                    XlsxCell(expense.title),
                    XlsxCell(expense.category),
                    XlsxCell(if (expense.isOneTime) "One-time" else "Daily"),
                    XlsxCell(excelRupees(expense.amountPaise), true),
                    XlsxCell(expense.notes)
                )
            }

        val output = context.contentResolver.openOutputStream(uri)
            ?: error("Unable to open the selected Excel destination.")
        output.use { stream ->
            ZipOutputStream(stream).use { zip ->
                addEntry(
                    zip,
                    "[Content_Types].xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""
                )
                addEntry(
                    zip,
                    "_rels/.rels",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
                )
                addEntry(
                    zip,
                    "xl/workbook.xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="Event Report" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""
                )
                addEntry(
                    zip,
                    "xl/_rels/workbook.xml.rels",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>"""
                )
                addEntry(zip, "xl/worksheets/sheet1.xml", buildSheetXml(rows))
            }
        }
    }

    private data class ReportLine(
        val text: String,
        val size: Float = 10f,
        val bold: Boolean = false
    )

    private data class XlsxCell(val value: String, val numeric: Boolean = false)

    private fun excelRupees(paise: Long): String =
        java.math.BigDecimal.valueOf(paise, 2).toPlainString()

    private fun wrap(text: String, width: Int): List<String> =
        text.split("\n").flatMap { part ->
            if (part.isEmpty()) listOf("") else part.chunked(width)
        }

    private fun addEntry(zip: ZipOutputStream, name: String, value: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(value.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun buildSheetXml(rows: List<List<XlsxCell>>): String {
        val body = rows.mapIndexed { rowIndex, row ->
            val rowNumber = rowIndex + 1
            val cells = row.mapIndexed { columnIndex, cell ->
                val reference = columnName(columnIndex + 1) + rowNumber
                if (cell.numeric) {
                    "<c r=\"" + reference + "\" t=\"n\"><v>" +
                        xmlEscape(cell.value) + "</v></c>"
                } else {
                    "<c r=\"" + reference + "\" t=\"inlineStr\"><is><t xml:space=\"preserve\">" +
                        xmlEscape(cell.value) + "</t></is></c>"
                }
            }.joinToString("")
            "<row r=\"" + rowNumber + "\">" + cells + "</row>"
        }.joinToString("")

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<sheetData>$body</sheetData>
</worksheet>"""
    }

    private fun columnName(columnNumber: Int): String {
        var number = columnNumber
        val result = StringBuilder()
        while (number > 0) {
            val remainder = (number - 1) % 26
            result.insert(0, ('A'.code + remainder).toChar())
            number = (number - 1) / 26
        }
        return result.toString()
    }

    private fun xmlEscape(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
