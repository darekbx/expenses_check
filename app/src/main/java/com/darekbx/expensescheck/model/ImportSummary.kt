package com.darekbx.expensescheck.model

import kotlin.math.abs


data class ImportSummary(
    val expensesCount: Int,
    val incomingAmount: Double,
    val outgoingAmount: Double,
    val entries: List<PdfEntry>
) {

    fun formattedIncomingAmount() = incomingAmount.formatAmount()

    fun formattedOutgoingAmount() = outgoingAmount.formatAmount()

    private fun Double.formatAmount() = "%,.2fzł".format(abs(this)).replace(",", " ")
}
