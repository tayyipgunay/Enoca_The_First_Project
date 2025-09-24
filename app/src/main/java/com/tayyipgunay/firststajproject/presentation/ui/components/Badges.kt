package com.tayyipgunay.firststajproject.presentation.ui.components


import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun StatusBadge(isActive: Boolean) {
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(if (isActive) "Active" else "Passive") }
    )
}
