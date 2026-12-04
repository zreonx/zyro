package com.zyro.core.designsystem.component

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

/**
 * Subtle hairline separator consistent with ZYRO's border tokens.
 */
@Composable
fun ZyroDivider(
    modifier: Modifier = Modifier,
    color: Color = ZyroTheme.colors.borderSubtle,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = color,
    )
}
