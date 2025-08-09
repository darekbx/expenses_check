package com.darekbx.expensescheck.modules.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.darekbx.expensescheck.modules.theme.ExpensesCheckTheme
import com.darekbx.expensescheck.modules.theme.GROUP_COLORS

@Composable
fun NewGroupDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit,
) {
    val colors = remember { GROUP_COLORS }
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(GROUP_COLORS[0]) }

    AlertDialog(
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        onDismissRequest = onDismiss,
        title = { Text("New group") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )



                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colors.forEach {
                        val selectedModifier = if (it == color) {
                            Modifier.border(2.dp, Color.Black, CircleShape)
                        } else {
                            Modifier
                        }
                        Spacer(
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { color = it }
                                .background(it, CircleShape)
                                .then(selectedModifier)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, color.toArgb()) }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview
@Composable
fun NewGroupDialogPreview() {
    ExpensesCheckTheme {
        NewGroupDialog(
            onDismiss = { },
            onSave = { _, _ -> }
        )
    }
}