package com.zyro.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion

private const val SEGMENT_MIN_HEIGHT_DP = 44

/**
 * Accessible segmented selector with animated selection transitions.
 */
@Composable
fun <T> ZyroSegmentedSelector(
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotion()
    val duration = if (reducedMotion) 0 else ZyroTheme.motion.fastMs

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = ZyroTheme.colors.surfaceSubtle,
                shape = ZyroTheme.shapes.md,
            )
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = ZyroTheme.colors.borderSubtle,
                shape = ZyroTheme.shapes.md,
            )
            .padding(ZyroTheme.spacing.xs)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) ZyroTheme.colors.surfaceElevated else Color.Transparent,
                animationSpec = tween(durationMillis = duration),
                label = "segment_bg",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) {
                    ZyroTheme.colors.textPrimary
                } else {
                    ZyroTheme.colors.textSecondary
                },
                animationSpec = tween(durationMillis = duration),
                label = "segment_text",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) ZyroTheme.colors.border else Color.Transparent,
                animationSpec = tween(durationMillis = duration),
                label = "segment_border",
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = SEGMENT_MIN_HEIGHT_DP.dp)
                    .clip(ZyroTheme.shapes.sm)
                    .background(color = containerColor)
                    .border(
                        width = ZyroTheme.dimens.borderHairline,
                        color = borderColor,
                        shape = ZyroTheme.shapes.sm,
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onOptionSelected(option) },
                    )
                    .padding(horizontal = ZyroTheme.spacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = optionLabel(option),
                    style = ZyroTheme.typography.label,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
