package com.darekbx.expensescheck.domain

import android.graphics.pdf.PdfRenderer
import com.darekbx.expensescheck.model.ImportSummary
import com.darekbx.expensescheck.model.PdfEntry
import com.darekbx.expensescheck.parser.BasePageParser
import kotlin.collections.filter

class ExtractPdfUseCase(private val pageParser: BasePageParser) {

    suspend operator fun invoke(
        pdfRenderer: PdfRenderer,
        pages: List<Int>
    ): ImportSummary {
        val pdfText = pagesToText(pages, pdfRenderer)
        val entriesResult = pageParser.processPage(pdfText)
        if (entriesResult.isSuccess) {
            val entries = entriesResult.getOrThrow()
            return createSummary(entries)
        } else {
            throw IllegalStateException("Unknown error during PDF processing")
        }
    }

    private fun createSummary(entries: List<PdfEntry>): ImportSummary {
        val amounts = entries.map { it.amount.toDouble() }
        return ImportSummary(
            expensesCount = amounts.size,
            incomingAmount = amounts.filter { it > 0 }.sum(),
            outgoingAmount = amounts.filter { it < 0 }.sum(),
            entries = entries
        )
    }

    private fun pagesToText(
        pages: List<Int>,
        pdfRenderer: PdfRenderer
    ) = buildString {
        for (pageIndex in pages) {
            pdfRenderer.openPage(pageIndex).use { page ->
                page.textContents.forEach { content ->
                    append(content.text)
                }
            }
        }
    }
}
