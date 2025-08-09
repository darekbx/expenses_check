package com.darekbx.expensescheck.parser

import com.darekbx.expensescheck.model.PdfEntry
import java.lang.StringBuilder

class TextBasedPageParser: BasePageParser {

    override suspend fun processPage(inputPage: String): Result<List<PdfEntry>> {
        val entres = extractPdfEntries(inputPage)
        return Result.success(entres)
    }

    /**
     * Code written using ChatGPT
     */
    private fun extractPdfEntries(text: String): List<PdfEntry> {
        val amountRegex = Regex("""(-?\d[\d ]*,\d{2})""")
        val dateRegex = Regex("""\d{4}\.\d{2}\.\d{2}""")
        val lines = text.lines()
        val entries = mutableListOf<PdfEntry>()

        var i = 0
        while (i < lines.size - 2) {
            val line1 = lines[i].trim()
            val line2 = lines[i + 1].trim()

            // Match lines that look like a valid entry start
            if (dateRegex.matches(line1) && dateRegex.matches(line2)) {
                val titleLine = lines.getOrNull(i + 2)?.trim() ?: ""
                val nextLine = lines.getOrNull(i + 3)?.trim() ?: ""
                val followingLine = lines.getOrNull(i + 4)?.trim() ?: ""

                val amountMatch = amountRegex.find(titleLine)
                val amount = amountMatch?.value ?: continue

                // Remove all amounts from title line
                val cleanedTitle = amountRegex.replace(titleLine, "").trim()

                val descriptionBuilder = StringBuilder()
                if (!dateRegex.matches(nextLine)) descriptionBuilder.appendLine(nextLine)
                if (!dateRegex.matches(followingLine)) descriptionBuilder.appendLine(followingLine)

                entries.add(
                    PdfEntry(
                        amount = cleanUpAmount(amount),
                        title = cleanedTitle,
                        description = descriptionBuilder.toString().trim(),
                        transactionDate = line2
                    )
                )
                i += 5
            } else {
                i++
            }
        }

        return entries
    }

    private fun cleanUpAmount(amount: String): String {
        return amount.replace(" ", "").replace(",",".").replace(" ", "")
    }
}
