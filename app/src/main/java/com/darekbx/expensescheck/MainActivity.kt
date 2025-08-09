package com.darekbx.expensescheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.darekbx.expensescheck.navigation.AppNavDisplay
import com.darekbx.expensescheck.navigation.AppScreen
import com.darekbx.expensescheck.modules.theme.ExpensesCheckTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val backStack = remember { mutableStateListOf<Any>(AppScreen.StatementList) }
            ExpensesCheckTheme {
                AppNavDisplay(backStack)
            }
        }
    }
}
