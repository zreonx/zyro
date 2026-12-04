package com.zyro.domain.settings

import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceUseCasesTest {

    private val repository: AppearanceRepository = mockk(relaxed = true)

    @Test
    fun observeAppearanceConfigReturnsRepositoryStream() = runTest {
        val expected = AppAppearanceConfig(
            themeMode = ThemeMode.LIGHT,
            dynamicColorEnabled = true,
        )
        every { repository.appearanceConfig } returns flowOf(expected)

        val useCase = ObserveAppearanceConfigUseCase(repository)

        assertEquals(expected, useCase().first())
    }

    @Test
    fun updateThemeModeDelegatesToRepository() = runTest {
        val useCase = UpdateThemeModeUseCase(repository)

        useCase(ThemeMode.DARK)

        coVerify(exactly = 1) { repository.setThemeMode(ThemeMode.DARK) }
    }

    @Test
    fun updateDynamicColorDelegatesToRepository() = runTest {
        val useCase = UpdateDynamicColorUseCase(repository)

        useCase(true)

        coVerify(exactly = 1) { repository.setDynamicColorEnabled(true) }
    }
}
