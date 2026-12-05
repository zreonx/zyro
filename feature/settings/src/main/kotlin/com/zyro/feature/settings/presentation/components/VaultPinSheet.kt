package com.zyro.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSecondaryButton
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.VaultPreferences
import com.zyro.domain.media.VideoMedia

private const val PIN_LENGTH = 4
private const val KEYPAD_ROWS = 3
private const val KEYPAD_COLS = 3
private const val DOT_SIZE_DP = 14
private const val KEY_BUTTON_SIZE_DP = 64
private const val BADGE_SIZE_DP = 44
private const val KEY_DELETE = "DEL"
private const val KEY_ZERO = "0"

private enum class VaultMode {
    UNLOCK,
    CREATE_PIN,
    CONFIRM_PIN,
    UNLOCKED_CONTENT,
}

/**
 * PIN-protected Private Vault sheet supporting PIN creation, verification, vaulted video
 * playback, restore-to-library, and PIN reset.
 */
@Composable
fun VaultPinSheet(
    vaultPrefs: VaultPreferences,
    hiddenItems: List<VideoMedia>,
    isUnlocked: Boolean,
    vaultError: String?,
    onUnlockWithPin: (String) -> Unit,
    onSetupPin: (String) -> Unit,
    onClearPin: () -> Unit,
    onClearError: () -> Unit,
    onPlayVaultVideo: (VideoMedia) -> Unit,
    onRestoreVideo: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var isChangingPin by remember { mutableStateOf(false) }
    var firstPin by remember { mutableStateOf<String?>(null) }
    var enteredPin by remember(isUnlocked, vaultPrefs.isPinEnabled, isChangingPin) {
        mutableStateOf("")
    }
    var localMismatch by remember { mutableStateOf<String?>(null) }

    val mode = resolveVaultMode(
        isChangingPin = isChangingPin,
        isPinEnabled = vaultPrefs.isPinEnabled,
        hasFirstPin = firstPin != null,
        isUnlocked = isUnlocked,
    )

    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        if (mode == VaultMode.UNLOCKED_CONTENT) {
            UnlockedVaultContent(
                hiddenItems = hiddenItems,
                onPlayVaultVideo = onPlayVaultVideo,
                onRestoreVideo = onRestoreVideo,
                onChangePin = {
                    firstPin = null
                    isChangingPin = true
                },
                onRemovePin = onClearPin,
            )
        } else {
            PinPadStep(
                mode = mode,
                enteredPin = enteredPin,
                errorText = localMismatch ?: vaultError,
                onDigit = { digit ->
                    if (enteredPin.length < PIN_LENGTH) {
                        localMismatch = null
                        onClearError()
                        val updated = enteredPin + digit
                        if (updated.length < PIN_LENGTH) {
                            enteredPin = updated
                        } else {
                            enteredPin = ""
                            when (mode) {
                                VaultMode.UNLOCK -> onUnlockWithPin(updated)
                                VaultMode.CREATE_PIN -> firstPin = updated
                                VaultMode.CONFIRM_PIN -> {
                                    if (updated == firstPin) {
                                        isChangingPin = false
                                        firstPin = null
                                        onSetupPin(updated)
                                    } else {
                                        localMismatch = "PINs did not match. Try again."
                                        firstPin = null
                                    }
                                }
                                VaultMode.UNLOCKED_CONTENT -> Unit
                            }
                        }
                    }
                },
                onBackspace = { enteredPin = enteredPin.dropLast(1) },
                onCancelChange = if (isChangingPin) {
                    {
                        isChangingPin = false
                        firstPin = null
                    }
                } else {
                    null
                },
            )
        }
    }
}

private fun resolveVaultMode(
    isChangingPin: Boolean,
    isPinEnabled: Boolean,
    hasFirstPin: Boolean,
    isUnlocked: Boolean,
): VaultMode = when {
    isChangingPin || !isPinEnabled -> if (hasFirstPin) VaultMode.CONFIRM_PIN else VaultMode.CREATE_PIN
    isUnlocked -> VaultMode.UNLOCKED_CONTENT
    else -> VaultMode.UNLOCK
}

@Composable
private fun PinPadStep(
    mode: VaultMode,
    enteredPin: String,
    errorText: String?,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onCancelChange: (() -> Unit)?,
) {
    val heading = when (mode) {
        VaultMode.CREATE_PIN -> "Create 4-Digit Vault PIN"
        VaultMode.CONFIRM_PIN -> "Confirm Your Vault PIN"
        else -> "Enter Vault PIN"
    }
    val subtitle = when (mode) {
        VaultMode.CREATE_PIN -> "Protects Private Vault access inside ZYRO"
        VaultMode.CONFIRM_PIN -> "Re-enter the same 4 digits"
        else -> "Unlock your hidden local videos"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ZyroTheme.spacing.xl, vertical = ZyroTheme.spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.lg),
    ) {
        ZyroIconBadge(
            icon = ZyroIcons.Vault,
            size = BADGE_SIZE_DP.dp,
            containerColor = ZyroTheme.colors.accentContainer,
            iconTint = ZyroTheme.colors.accent,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            Text(text = heading, style = ZyroTheme.typography.title)
            Text(
                text = subtitle,
                style = ZyroTheme.typography.caption,
                color = ZyroTheme.colors.textSecondary,
            )
        }

        PinDotsRow(enteredLength = enteredPin.length)

        if (errorText != null) {
            Text(
                text = errorText,
                style = ZyroTheme.typography.caption,
                color = ZyroTheme.colors.error,
            )
        }

        PinKeypadGrid(onDigit = onDigit, onBackspace = onBackspace)

        if (onCancelChange != null) {
            TextButton(onClick = onCancelChange) {
                Text("Cancel", style = ZyroTheme.typography.label)
            }
        }
    }
}

@Composable
private fun PinDotsRow(enteredLength: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.lg)) {
        repeat(PIN_LENGTH) { index ->
            val filled = index < enteredLength
            Box(
                modifier = Modifier
                    .size(DOT_SIZE_DP.dp)
                    .clip(CircleShape)
                    .background(
                        if (filled) ZyroTheme.colors.accent else ZyroTheme.colors.surfaceSubtle,
                    )
                    .border(
                        width = ZyroTheme.dimens.borderHairline,
                        color = if (filled) ZyroTheme.colors.accent else ZyroTheme.colors.border,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun PinKeypadGrid(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md)) {
        for (row in 0 until KEYPAD_ROWS) {
            Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.lg)) {
                for (col in 1..KEYPAD_COLS) {
                    val number = (row * KEYPAD_COLS + col).toString()
                    PinKeyButton(label = number, onClick = { onDigit(number) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.lg)) {
            Box(modifier = Modifier.size(KEY_BUTTON_SIZE_DP.dp))
            PinKeyButton(label = KEY_ZERO, onClick = { onDigit(KEY_ZERO) })
            PinKeyButton(label = KEY_DELETE, onClick = onBackspace, isSecondary = true)
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit,
    isSecondary: Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(KEY_BUTTON_SIZE_DP.dp)
            .clip(CircleShape)
            .background(
                if (isSecondary) ZyroTheme.colors.surface else ZyroTheme.colors.surfaceSubtle,
            )
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = ZyroTheme.colors.borderSubtle,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (isSecondary) ZyroTheme.typography.caption else ZyroTheme.typography.title,
            color = ZyroTheme.colors.textPrimary,
        )
    }
}

@Composable
private fun UnlockedVaultContent(
    hiddenItems: List<VideoMedia>,
    onPlayVaultVideo: (VideoMedia) -> Unit,
    onRestoreVideo: (String) -> Unit,
    onChangePin: () -> Unit,
    onRemovePin: () -> Unit,
) {
    ZyroSheetHeader(
        title = "Private Vault",
        subtitle = "${hiddenItems.size} hidden video(s)",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ZyroTheme.spacing.xl, vertical = ZyroTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        ZyroSecondaryButton(onClick = onChangePin, modifier = Modifier.weight(1f)) {
            Text("Change PIN", style = ZyroTheme.typography.label)
        }
        TextButton(onClick = onRemovePin) {
            Text(
                text = "Disable PIN",
                style = ZyroTheme.typography.label,
                color = ZyroTheme.colors.error,
            )
        }
    }
    Spacer(modifier = Modifier.height(ZyroTheme.spacing.xs))
    ZyroDivider(color = ZyroTheme.colors.borderSubtle)
    if (hiddenItems.isEmpty()) {
        Text(
            text = "No videos in Private Vault. Use \"Move to Private Vault\" from any video's " +
                "details menu on Home.",
            style = ZyroTheme.typography.body,
            color = ZyroTheme.colors.textSecondary,
            modifier = Modifier.padding(ZyroTheme.spacing.xl),
        )
    } else {
        LazyColumn(contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs)) {
            items(items = hiddenItems, key = { it.id }) { item ->
                ZyroListRow(
                    title = item.title,
                    subtitle = item.folderName,
                    leadingIcon = ZyroIcons.Play,
                    onClick = { onPlayVaultVideo(item) },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(modifier = Modifier.width(ZyroTheme.spacing.xs))
                            TextButton(onClick = { onRestoreVideo(item.id) }) {
                                Text(
                                    text = "Restore",
                                    style = ZyroTheme.typography.label,
                                    color = ZyroTheme.colors.accent,
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}
