package com.zyro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

/**
 * Calm, informative empty state with optional action button.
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
    ZyroCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = ZyroTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        color = ZyroTheme.colors.surfaceSubtle,
                        shape = ZyroTheme.shapes.lg,
                    )
                    .border(
                        width = 1.dp,
                        color = ZyroTheme.colors.border,
                        shape = ZyroTheme.shapes.lg,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ZyroTheme.colors.accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (badgeText != null) {
                Spacer(modifier = Modifier.height(ZyroTheme.spacing.md))
                ZyroBadge(text = badgeText)
            }
            Spacer(modifier = Modifier.height(ZyroTheme.spacing.md))
            Text(
                text = title,
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(ZyroTheme.spacing.sm))
            Text(
                text = description,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(ZyroTheme.spacing.lg))
                Button(
                    onClick = onActionClick,
                    shape = ZyroTheme.shapes.md,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZyroTheme.colors.accent,
                        contentColor = ZyroTheme.colors.onAccent,
                    ),
                ) {
                    Text(
                        text = actionLabel,
                        style = ZyroTheme.typography.label,
                    )
                }
            }
        }
    }
}
