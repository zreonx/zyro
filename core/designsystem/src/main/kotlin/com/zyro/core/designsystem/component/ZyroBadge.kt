package com.zyro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

/**
 * Compact semantic status pill.
 */
@Composable
fun ZyroBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = ZyroTheme.colors.accentContainer,
    contentColor: Color = ZyroTheme.colors.onAccentContainer,
    borderColor: Color = ZyroTheme.colors.borderSubtle,
) {
    Box(
        modifier = modifier
            .background(color = containerColor, shape = ZyroTheme.shapes.full)
            .border(width = 1.dp, color = borderColor, shape = ZyroTheme.shapes.full)
            .padding(
                horizontal = ZyroTheme.spacing.md,
                vertical = ZyroTheme.spacing.xs,
            ),
    ) {
        Text(
            text = text,
            style = ZyroTheme.typography.caption,
            color = contentColor,
        )
    }
}
