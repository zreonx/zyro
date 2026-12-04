package com.zyro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.zyro.core.designsystem.theme.ZyroTheme

/**
 * Section header with strong typographic hierarchy and optional trailing content.
 */
@Composable
fun ZyroSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            Text(
                text = title,
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}
