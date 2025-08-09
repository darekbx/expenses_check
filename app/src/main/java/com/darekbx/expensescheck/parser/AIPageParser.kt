package com.darekbx.expensescheck.parser

import com.darekbx.expensescheck.BuildConfig
import com.darekbx.expensescheck.model.PdfEntry
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class AIPageParser(
    val apiKey: String,
    val model: String,
    private val moshi: Moshi
) : BasePageParser {

    private val generativeModel = GenerativeModel(
        modelName = model,
        apiKey = apiKey
    )

    override suspend fun processPage(inputPage: String): Result<List<PdfEntry>> {
        val type = Types.newParameterizedType(List::class.java, PdfEntry::class.java)
        return try {
            val content = content {
                text(PROMPT)
                text(inputPage)
            }
            val response = generativeModel.generateContent(content)
            val json = response.text ?: throw IllegalStateException("Response is empty")

            // Clean up
            val cleanJson = json.trim().removePrefix("```json").removeSuffix("```").trim()
            val adapter = moshi.adapter<List<PdfEntry>>(type)
            val entries = adapter.fromJson(cleanJson) ?: emptyList()
            Result.success(entries)
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                e.printStackTrace()
            }
            Result.failure(e)
        }
    }

    companion object {
        private const val PROMPT =
            """
Extract payment details from the following Polish bank statement text. For each transaction, extract:
* amount: the numeric value with sign (e.g. -167.80)
* title: short description of the transaction (usually the merchant or source)
* description: full text of the transaction (detailed line including account info or extra data)
* transactionDate: the date labeled explicitly as Data transakcji or shown next to it (not the posting date which is the first date in each entry)

Skip the first (posting) date in each entry.
Return the result in the following JSON format:
[
  {
    "amount": "",
    "title": "",
    "description": "",
    "transactionDate": ""
  }
]
Do not include any additional text or explanations like "```json" or "```", just the JSON array with objects.
"""
    }
}