package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.playback.api.PlaybackError

private const val ERROR_SCRIM_ALPHA = 0.78f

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
            modifier = Modifier.widthIn(max = 420.dp),
            containerColor = ZyroTheme.colors.surface,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
            ) {
                Icon(
                    imageVector = ZyroIcons.AlertCircle,
                    contentDescription = null,
                    tint = ZyroTheme.colors.error,
                    modifier = Modifier.size(32.dp),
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
                    OutlinedButton(
                        onClick = onBack,
                        shape = ZyroTheme.shapes.md,
                    ) {
                        Text(
                            text = "Back",
                            style = ZyroTheme.typography.label,
                            color = ZyroTheme.colors.textPrimary,
                        )
                    }
                    Button(
                        onClick = onRetry,
                        shape = ZyroTheme.shapes.md,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ZyroTheme.colors.accent,
                            contentColor = ZyroTheme.colors.onAccent,
                        ),
                    ) {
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
