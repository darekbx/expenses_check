package com.darekbx.expensescheck.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.darekbx.expensescheck.modules.pdfexport.ui.PdfPreview
import com.darekbx.expensescheck.modules.settings.ui.Groups
import com.darekbx.expensescheck.modules.settings.ui.Settings
import com.darekbx.expensescheck.modules.statementedit.ui.StatementEdit
import com.darekbx.expensescheck.modules.statementlist.ui.StatementList
import com.darekbx.expensescheck.modules.statistics.Statistics

@Composable
fun AppNavDisplay(
    backStack: SnapshotStateList<Any>
) {
    NavDisplay(
        modifier = Modifier.fillMaxSize(),
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<AppScreen.StatementList> {
                StatementList(
                    newStatement = { backStack.add(AppScreen.NewStatement) },
                    openStatistics = { backStack.add(AppScreen.Statistics()) },
                    openSettings = { backStack.add(AppScreen.Settings) },
                    openStatement = { id, date -> backStack.add(AppScreen.StatementEdit(id, date)) }
                )
            }
            entry<AppScreen.NewStatement> {
                PdfPreview {
                    backStack.removeLastOrNull()
                }
            }
            entry<AppScreen.StatementEdit> {
                StatementEdit(it.id, it.date, openStatistics = { statementId ->
                    backStack.add(AppScreen.Statistics(statementId))
                })
            }
            entry<AppScreen.Statistics> {
                Statistics(it.id)
            }
            entry<AppScreen.Settings> {
                Settings(openGroups = { backStack.add(AppScreen.SettingsGroups) })
            }
            entry<AppScreen.SettingsGroups> {
                Groups()
            }
        }
    )
}
