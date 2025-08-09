package com.darekbx.expensescheck.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.test.runTest

class TextBasedPageParserTest {

    @Test
    fun `should parse text based page`() = runTest {
        // Given
        val parser = TextBasedPageParser()
        val textContent = """
2025.05.01
2025.04.29
PRZELEW KRAJOWY -3 900,00 17 100,22
11 2222 3333 4444 5555 6666 0000 Jan Kowlski Nowa
Bankowość Internetowa Opłaty za maj
        """.trimIndent()

        // When
        val result = parser.processPage(textContent)

        // Then
        assertTrue(result.isSuccess)
        val list = result.getOrNull()!!
        assertEquals(list.size, 1)
        with (list[0]) {
            assertEquals( amount, "-3900.00")
            assertEquals(title, "PRZELEW KRAJOWY")
            assertEquals(description,
                "11 2222 3333 4444 5555 6666 0000 Jan Kowlski Nowa\nBankowość Internetowa Opłaty za maj"
            )
            assertEquals(transactionDate, "2025.04.29")
        }
    }
}