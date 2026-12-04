package com.zyro

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class ZyroNavigationUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun bottomNavigationSwitchesBetweenTopLevelDestinations() {
        composeRule.onNodeWithText("All Videos").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Search media").assertIsDisplayed()

        composeRule.onNodeWithText("Folders").performClick()
        composeRule.onNodeWithText("No video folders indexed").assertIsDisplayed()

        composeRule.onNodeWithText("Playlists").performClick()
        composeRule.onNodeWithText("No playlists yet").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Appearance").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("All Videos").assertIsDisplayed()
    }
}
