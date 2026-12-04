package com.zyro.core.designsystem.component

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

/**
 * Accessible segmented selector for choosing between discrete options.
 */
@Composable
fun <T> ZyroSegmentedSelector(
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = ZyroTheme.colors.surfaceSubtle,
                shape = ZyroTheme.shapes.md,
            )
            .border(
                width = 1.dp,
                color = ZyroTheme.colors.border,
                shape = ZyroTheme.shapes.md,
            )
            .padding(ZyroTheme.spacing.xs)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            val containerColor = if (isSelected) {
                ZyroTheme.colors.surface
            } else {
                ZyroTheme.colors.surfaceSubtle
            }
            val textColor = if (isSelected) {
                ZyroTheme.colors.textPrimary
            } else {
                ZyroTheme.colors.textSecondary
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(ZyroTheme.shapes.sm)
                    .background(color = containerColor)
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                width = 1.dp,
                                color = ZyroTheme.colors.border,
                                shape = ZyroTheme.shapes.sm,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onOptionSelected(option) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = optionLabel(option),
                    style = ZyroTheme.typography.label,
                    color = textColor,
                )
            }
        }
    }
}
