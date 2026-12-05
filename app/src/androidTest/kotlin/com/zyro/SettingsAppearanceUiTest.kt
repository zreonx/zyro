package com.zyro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.AppSettings
import com.zyro.core.model.ThemeMode
import com.zyro.feature.settings.presentation.SettingsScreen
import com.zyro.feature.settings.presentation.SettingsUiEvent
import com.zyro.feature.settings.presentation.SettingsUiState
import org.junit.Rule
import org.junit.Test

class SettingsAppearanceUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun themeSelectorUpdatesSelectedThemeModeAndShowsCategories() {
        composeRule.setContent {
            var uiState by remember {
                mutableStateOf(
                    SettingsUiState(
                        settings = AppSettings(
                            appearance = AppAppearanceConfig(
                                themeMode = ThemeMode.SYSTEM,
                                dynamicColorEnabled = false,
                            ),
                        ),
                        isLoaded = true,
                    ),
                )
            }
            ZyroTheme {
                SettingsScreen(
                    uiState = uiState,
                    onEvent = { event ->
                        when (event) {
                            is SettingsUiEvent.OnThemeModeSelected -> {
                                uiState = uiState.copy(
                                    settings = uiState.settings.copy(
                                        appearance = uiState.settings.appearance.copy(
                                            themeMode = event.themeMode,
                                        ),
                                    ),
                                )
                            }
                            is SettingsUiEvent.OnDynamicColorToggled -> {
                                uiState = uiState.copy(
                                    settings = uiState.settings.copy(
                                        appearance = uiState.settings.appearance.copy(
                                            dynamicColorEnabled = event.enabled,
                                        ),
                                    ),
                                )
                            }
                            else -> Unit
                        }
                    },
                )
            }
        }

        composeRule.onNodeWithText("System").assertIsSelected()
        composeRule.onNodeWithText("Dark").performClick()
        composeRule.onNodeWithText("Dark").assertIsSelected()
        composeRule.onNodeWithText("Light").performClick()
        composeRule.onNodeWithText("Light").assertIsSelected()
        composeRule.onNodeWithText("Player & Playback").assertIsDisplayed()
        composeRule.onNodeWithText("Private Vault").assertIsDisplayed()
        composeRule.onNodeWithText("General").assertIsDisplayed()
    }
}
