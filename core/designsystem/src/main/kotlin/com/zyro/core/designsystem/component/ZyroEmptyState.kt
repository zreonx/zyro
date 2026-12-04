package com.zyro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

private const val EMPTY_BADGE_SIZE_DP = 56
private const val EMPTY_ICON_SIZE_DP = 26

/**
 * Calm, informative empty state with optional badge and primary action CTA.
 */
@Composable
fun ZyroEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    ZyroCard(
        modifier = modifier,
        containerColor = ZyroTheme.colors.surface,
        borderColor = ZyroTheme.colors.borderSubtle,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = ZyroTheme.spacing.md,
                    vertical = ZyroTheme.spacing.xl,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ZyroIconBadge(
                icon = icon,
                size = EMPTY_BADGE_SIZE_DP.dp,
                iconSize = EMPTY_ICON_SIZE_DP.dp,
                containerColor = ZyroTheme.colors.accentContainer,
                iconTint = ZyroTheme.colors.accent,
                borderColor = ZyroTheme.colors.borderSubtle,
            )
            if (badgeText != null) {
                Spacer(modifier = Modifier.height(ZyroTheme.spacing.md))
                ZyroBadge(text = badgeText)
            }
            Spacer(modifier = Modifier.height(ZyroTheme.spacing.lg))
            Text(
                text = title,
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(ZyroTheme.spacing.xs))
            Text(
                text = description,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(ZyroTheme.spacing.xl))
                ZyroPrimaryButton(onClick = onActionClick) {
                    Text(
                        text = actionLabel,
                        style = ZyroTheme.typography.label,
                    )
                }
            }
        }
    }
}
