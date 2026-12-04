package com.zyro.data.settings

import com.zyro.core.datastore.AppearancePreferencesDataSource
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

class AppearanceRepositoryImplTest {

    private val dataSource: AppearancePreferencesDataSource = mockk(relaxed = true)

    @Test
    fun appearanceConfigEmitsValuesFromDataSource() = runTest {
        val expected = AppAppearanceConfig(themeMode = ThemeMode.DARK, dynamicColorEnabled = false)
        every { dataSource.appearanceConfig } returns flowOf(expected)

        val repository = AppearanceRepositoryImpl(dataSource)

        assertEquals(expected, repository.appearanceConfig.first())
    }

    @Test
    fun setThemeModeDelegatesToDataSource() = runTest {
        val repository = AppearanceRepositoryImpl(dataSource)

        repository.setThemeMode(ThemeMode.LIGHT)

        coVerify(exactly = 1) { dataSource.setThemeMode(ThemeMode.LIGHT) }
    }

    @Test
    fun setDynamicColorEnabledDelegatesToDataSource() = runTest {
        val repository = AppearanceRepositoryImpl(dataSource)

        repository.setDynamicColorEnabled(true)

        coVerify(exactly = 1) { dataSource.setDynamicColorEnabled(true) }
    }
}
