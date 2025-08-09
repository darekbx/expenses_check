package com.darekbx.expensescheck.parser

import com.darekbx.expensescheck.model.PdfEntry

interface BasePageParser {
    suspend fun processPage(inputPage: String): Result<List<PdfEntry>>
}
