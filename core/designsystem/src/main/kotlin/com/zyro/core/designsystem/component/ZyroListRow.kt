package com.zyro.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

private const val MIN_ROW_HEIGHT_DP = 56

/**
 * Standard list row with minimum 56dp touch height, flexible leading slot, and trailing slot.
 */
@Composable
fun ZyroListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val rowModifier = modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = MIN_ROW_HEIGHT_DP.dp)
        .let { base ->
            if (onClick != null) base.clickable(onClick = onClick) else base
        }
        .padding(
            horizontal = ZyroTheme.spacing.lg,
            vertical = ZyroTheme.spacing.md,
        )

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        if (leadingContent != null) {
            Box {
                leadingContent()
            }
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = ZyroTheme.colors.textSecondary,
                modifier = Modifier.size(ZyroTheme.dimens.iconMd),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = ZyroTheme.typography.bodyLarge,
                color = ZyroTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Box {
                trailing()
            }
        }
    }
}
