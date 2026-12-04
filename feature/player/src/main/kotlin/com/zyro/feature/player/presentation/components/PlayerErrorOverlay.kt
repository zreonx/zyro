package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroPrimaryButton
import com.zyro.core.designsystem.component.ZyroSecondaryButton
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.playback.api.PlaybackError

private const val ERROR_SCRIM_ALPHA = 0.80f
private const val ERROR_CARD_MAX_WIDTH_DP = 400
private const val ERROR_BADGE_SIZE_DP = 52
private const val ERROR_ICON_SIZE_DP = 24
private const val ERROR_BG_ALPHA = 0.12f

@Composable
fun PlayerErrorOverlay(
    error: PlaybackError,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = ERROR_SCRIM_ALPHA))
            .padding(ZyroTheme.spacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        ZyroCard(
            modifier = Modifier.widthIn(max = ERROR_CARD_MAX_WIDTH_DP.dp),
            containerColor = ZyroTheme.colors.surfaceElevated,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
            ) {
                ZyroIconBadge(
                    icon = ZyroIcons.AlertCircle,
                    size = ERROR_BADGE_SIZE_DP.dp,
                    iconSize = ERROR_ICON_SIZE_DP.dp,
                    containerColor = ZyroTheme.colors.error.copy(alpha = ERROR_BG_ALPHA),
                    iconTint = ZyroTheme.colors.error,
                    borderColor = ZyroTheme.colors.error.copy(alpha = ERROR_BG_ALPHA),
                )
                Text(
                    text = "Playback Error",
                    style = ZyroTheme.typography.title,
                    color = ZyroTheme.colors.textPrimary,
                )
                Text(
                    text = error.userMessage,
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                if (error.diagnosticDetail != null) {
                    Text(
                        text = error.diagnosticDetail.orEmpty(),
                        style = ZyroTheme.typography.caption,
                        color = ZyroTheme.colors.textTertiary,
                        textAlign = TextAlign.Center,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
                ) {
                    ZyroSecondaryButton(onClick = onBack) {
                        Text(
                            text = "Back",
                            style = ZyroTheme.typography.label,
                        )
                    }
                    ZyroPrimaryButton(onClick = onRetry) {
                        Text(
                            text = "Retry",
                            style = ZyroTheme.typography.label,
                        )
                    }
                }
            }
        }
    }
}
