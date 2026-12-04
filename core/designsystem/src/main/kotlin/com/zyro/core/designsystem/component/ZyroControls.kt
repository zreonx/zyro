package com.zyro.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion

private const val DEFAULT_ICON_BADGE_SIZE_DP = 40
private const val DEFAULT_BUTTON_HEIGHT_DP = 44
private const val CLEAR_ICON_SIZE_DP = 16
private const val FILTER_MIN_HEIGHT_DP = 36

/**
 * Consistent minimalist switch styled with ZYRO semantic color tokens.
 */
@Composable
fun ZyroSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = ZyroTheme.colors.onAccent,
            checkedTrackColor = ZyroTheme.colors.accent,
            checkedBorderColor = ZyroTheme.colors.accent,
            uncheckedThumbColor = ZyroTheme.colors.textSecondary,
            uncheckedTrackColor = ZyroTheme.colors.surfaceSubtle,
            uncheckedBorderColor = ZyroTheme.colors.border,
            disabledCheckedTrackColor = ZyroTheme.colors.accentContainer,
            disabledUncheckedTrackColor = ZyroTheme.colors.surfaceSubtle,
        ),
    )
}

/**
 * Clean animated pill selector replacing heavy default filter chips.
 */
@Composable
fun ZyroFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotion()
    val duration = if (reducedMotion) 0 else ZyroTheme.motion.fastMs
    val containerColor by animateColorAsState(
        targetValue = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.surface,
        animationSpec = tween(durationMillis = duration),
        label = "pill_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ZyroTheme.colors.onAccent else ZyroTheme.colors.textSecondary,
        animationSpec = tween(durationMillis = duration),
        label = "pill_content",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.border,
        animationSpec = tween(durationMillis = duration),
        label = "pill_border",
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = FILTER_MIN_HEIGHT_DP.dp)
            .clip(ZyroTheme.shapes.full)
            .background(containerColor)
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = borderColor,
                shape = ZyroTheme.shapes.full,
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(
                horizontal = ZyroTheme.spacing.lg,
                vertical = ZyroTheme.spacing.sm,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = ZyroTheme.typography.label,
            color = contentColor,
        )
    }
}

/**
 * Recessed minimalist search / text input with rounded borderless resting look.
 */
@Composable
fun ZyroTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textTertiary,
            )
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = ZyroTheme.colors.textTertiary,
                    modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                )
            }
        } else {
            null
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = ZyroIcons.Close,
                        contentDescription = "Clear text",
                        tint = ZyroTheme.colors.textSecondary,
                        modifier = Modifier.size(CLEAR_ICON_SIZE_DP.dp),
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        textStyle = ZyroTheme.typography.body,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        shape = ZyroTheme.shapes.md,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ZyroTheme.colors.surfaceSubtle,
            unfocusedContainerColor = ZyroTheme.colors.surfaceSubtle,
            focusedBorderColor = ZyroTheme.colors.accent,
            unfocusedBorderColor = ZyroTheme.colors.borderSubtle,
            focusedTextColor = ZyroTheme.colors.textPrimary,
            unfocusedTextColor = ZyroTheme.colors.textPrimary,
            cursorColor = ZyroTheme.colors.accent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Soft-tinted rounded-square emblem for folders, playlists, settings, and empty states.
 */
@Composable
fun ZyroIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = DEFAULT_ICON_BADGE_SIZE_DP.dp,
    iconSize: Dp = ZyroTheme.dimens.iconMd,
    containerColor: Color = ZyroTheme.colors.surfaceSubtle,
    iconTint: Color = ZyroTheme.colors.textSecondary,
    borderColor: Color = ZyroTheme.colors.borderSubtle,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(ZyroTheme.shapes.md)
            .background(containerColor)
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = borderColor,
                shape = ZyroTheme.shapes.md,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Primary filled CTA button aligned with ZYRO radius and typography tokens.
 */
@Composable
fun ZyroPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = ZyroTheme.spacing.xl,
        vertical = ZyroTheme.spacing.sm,
    ),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = DEFAULT_BUTTON_HEIGHT_DP.dp),
        shape = ZyroTheme.shapes.md,
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = ZyroTheme.colors.accent,
            contentColor = ZyroTheme.colors.onAccent,
            disabledContainerColor = ZyroTheme.colors.surfaceSubtle,
            disabledContentColor = ZyroTheme.colors.textTertiary,
        ),
        content = content,
    )
}

/**
 * Calm secondary outlined button with subtle hairline border.
 */
@Composable
fun ZyroSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = ZyroTheme.spacing.lg,
        vertical = ZyroTheme.spacing.sm,
    ),
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = DEFAULT_BUTTON_HEIGHT_DP.dp),
        shape = ZyroTheme.shapes.md,
        contentPadding = contentPadding,
        border = BorderStroke(
            width = ZyroTheme.dimens.borderHairline,
            color = ZyroTheme.colors.border,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ZyroTheme.colors.surface,
            contentColor = ZyroTheme.colors.textPrimary,
            disabledContentColor = ZyroTheme.colors.textTertiary,
        ),
        content = content,
    )
}
