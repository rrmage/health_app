package com.healthmonitor.ui.screens

import android.content.Context
import com.healthmonitor.data.repository.HealthRepository
import com.healthmonitor.data.model.AppSettings
import com.healthmonitor.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: HealthRepository
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        whenever(repository.getSettings()).thenReturn(flowOf(null))
        viewModel = SettingsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadSettings applies values to form fields`() = runTest {
        val settings = AppSettings(
            id = 0,
            themeMode = "DARK",
            backgroundMode = "GRADIENT_GREEN_TEAL",
            languageCode = "ru",
            notificationSoundUri = "silent",
            bpReminderEnabled = true,
            bpReminderTimes = listOf("08:00", "20:00"),
            bpMeasurementsPerDay = 2,
            lowStockAlertEnabled = false,
            purchaseReminderEnabled = true,
            sugarReminderEnabled = false,
            sugarReminderTimes = listOf("12:00"),
            sugarMeasurementsPerDay = 1
        )
        whenever(repository.getSettings()).thenReturn(flowOf(settings))
        viewModel = SettingsViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.first()

        assertEquals(ThemeMode.DARK, viewModel.themeMode)
        assertEquals("GRADIENT_GREEN_TEAL", viewModel.backgroundMode)
        assertEquals("ru", viewModel.languageCode)
        assertEquals("silent", viewModel.notificationSoundUri)
        assertEquals(true, viewModel.bpReminderEnabled)
        assertEquals(listOf("08:00", "20:00"), viewModel.bpReminderTimes)
        assertEquals(2, viewModel.bpMeasurementsPerDay.toIntOrNull())
        assertEquals(false, viewModel.lowStockAlertEnabled)
        assertEquals(false, viewModel.sugarReminderEnabled)
    }

    @Test
    fun `updateThemeMode changes form field`() {
        viewModel.updateThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, viewModel.themeMode)
    }

    @Test
    fun `updateBackgroundMode changes form field`() {
        viewModel.updateBackgroundMode("SOLID_BLUE")
        assertEquals("SOLID_BLUE", viewModel.backgroundMode)
    }

    @Test
    fun `updateBpReminderTimes changes form field`() {
        viewModel.updateBpReminderTimes(listOf("09:00", "21:00"))
        assertEquals(listOf("09:00", "21:00"), viewModel.bpReminderTimes)
    }

    @Test
    fun `saveSettings calls repository update when settings exist`() = runTest {
        val existing = AppSettings(id = 0, themeMode = "LIGHT")
        whenever(repository.getSettingsSync()).thenReturn(existing)

        val mockContext: Context = mock()
        viewModel.updateThemeMode(ThemeMode.DARK)
        viewModel.updateBackgroundMode("SOLID_PURPLE")
        viewModel.saveSettings(mockContext)
        testDispatcher.scheduler.advanceUntilIdle()

        val captured = argumentCaptor<AppSettings>()
        org.mockito.kotlin.verify(repository).updateSettings(captured.capture())
        assertEquals(ThemeMode.DARK.name, captured.firstValue.themeMode)
        assertEquals("SOLID_PURPLE", captured.firstValue.backgroundMode)
    }

    @Test
    fun `saveSettings calls repository insert when no settings exist`() = runTest {
        whenever(repository.getSettingsSync()).thenReturn(null)

        val mockContext: Context = mock()
        testDispatcher.scheduler.advanceUntilIdle()
        org.mockito.kotlin.clearInvocations(repository)
        viewModel.updateThemeMode(ThemeMode.SYSTEM)
        viewModel.saveSettings(mockContext)
        testDispatcher.scheduler.advanceUntilIdle()

        val captured = argumentCaptor<AppSettings>()
        org.mockito.kotlin.verify(repository).insertSettings(captured.capture())
        assertEquals(ThemeMode.SYSTEM.name, captured.firstValue.themeMode)
    }

    @Test
    fun `saveSettings validates measurements per day`() = runTest {
        // bpMeasurementsPerDay is a String field; setting invalid value should not crash
        viewModel.updateBpMeasurementsPerDay("abc")
        viewModel.updateSugarMeasurementsPerDay("xyz")

        val mockContext: Context = mock()
        // Should not throw even with invalid string values
        viewModel.saveSettings(mockContext)
        testDispatcher.scheduler.advanceUntilIdle()
    }
}