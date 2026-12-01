package com.eden.alarmplus.ui.common.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

@Composable
fun LabelItem(
    text: String,
    modifier: Modifier = Modifier
) {
    Row {
        Text(
            modifier = modifier,
            text = text,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelMediumEmphasized,
            color = MaterialTheme.colorScheme.primary
        )
    }
}