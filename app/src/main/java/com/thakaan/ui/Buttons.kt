package com.thakaan.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.MaterialTheme

/**
 * The screens in this package call Button and OutlinedButton with Material's signature; these resolve here instead, so
 * every button in the app has the same shape (radius 12, not a pill) and the same two looks: asphalt fill for the chosen
 * or main choice, an asphalt outline for the other. The yellow [PrimaryAction] stays for the one action to take next.
 */
@Composable
fun Button(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    M3Button(
        onClick, modifier, enabled, shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Ink.asphalt, contentColor = Ink.onAsphalt, disabledContainerColor = Ink.line, disabledContentColor = Ink.sub),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    ) { ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)) { content() } }
}

@Composable
fun OutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    M3OutlinedButton(
        onClick, modifier, enabled, shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink.ink, disabledContentColor = Ink.sub),
        border = BorderStroke(2.dp, if (enabled) Ink.ink else Ink.line),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    ) { ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)) { content() } }
}
