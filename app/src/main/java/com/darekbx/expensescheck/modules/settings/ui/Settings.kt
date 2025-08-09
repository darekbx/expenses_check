package com.darekbx.expensescheck.modules.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Settings(openGroups: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(
                    text = "Settings",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            })
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            Text(
                text = "Groups",
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable { openGroups() }
                    .padding(16.dp)
            )
        }
    }
}


