package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalculationEntity
import com.example.data.preferences.UserSettings
import com.example.data.repository.CalculatorRepository
import com.example.domain.math.AngleUnit
import com.example.domain.math.NumberFormatMode
import com.example.ui.CalculatorViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeCalculatorRepository : CalculatorRepository {
    private val settingsState = MutableStateFlow(UserSettings())
    private val historyState = MutableStateFlow<List<CalculationEntity>>(emptyList())
    private var nextId = 1L

    override val settings: Flow<UserSettings> = settingsState
    override val history: Flow<List<CalculationEntity>> = historyState

    override suspend fun setDarkTheme(isDark: Boolean) {
        settingsState.update { it.copy(isDarkTheme = isDark) }
    }

    override suspend fun setHapticEnabled(enabled: Boolean) {
        settingsState.update { it.copy(hapticEnabled = enabled) }
    }

    override suspend fun setNumberFormatMode(mode: NumberFormatMode) {
        settingsState.update { it.copy(numberFormatMode = mode) }
    }

    override suspend fun setUseGrouping(enabled: Boolean) {
        settingsState.update { it.copy(useGrouping = enabled) }
    }

    override suspend fun setAngleUnit(unit: AngleUnit) {
        settingsState.update { it.copy(angleUnit = unit) }
    }

    override suspend fun setMemory(value: Double, hasMemory: Boolean) {
        settingsState.update { it.copy(memoryValue = value, hasMemory = hasMemory) }
    }

    override suspend fun addHistoryEntry(expression: String, result: String) {
        historyState.update { current ->
            listOf(CalculationEntity(id = nextId++, expression = expression, result = result)) + current
        }
    }

    override suspend fun deleteHistoryEntry(id: Long) {
        historyState.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun clearHistory() {
        historyState.value = emptyList()
    }

    fun currentSettings(): UserSettings = settingsState.value
    fun currentHistory(): List<CalculationEntity> = historyState.value
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app metadata and package id match specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ماشین حساب", appName)
        assertEquals("com.navora.calculator", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `calculator operations precedence division by zero and history flow`() {
        val repo = FakeCalculatorRepository()
        val vm = CalculatorViewModel(repo)
        composeRule.setContent {
            NavoraCalculatorApp(repository = repo, calculatorViewModel = vm)
        }
        composeRule.waitForIdle()

        // 2 + 3 * 4 = 14 (displayed in Persian digits by default: ۱۴)
        composeRule.onNodeWithTag("btn_2").performClick()
        composeRule.onNodeWithTag("btn_add").performClick()
        composeRule.onNodeWithTag("btn_3").performClick()
        composeRule.onNodeWithTag("btn_mul").performClick()
        composeRule.onNodeWithTag("btn_4").performClick()
        composeRule.onNodeWithTag("btn_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("display_result").assertTextContains("۱۴", substring = true)
        assertEquals(1, repo.currentHistory().size)
        assertEquals("14", repo.currentHistory().first().result)

        // Clear and test division by zero safety
        composeRule.onNodeWithTag("btn_clear").performClick()
        composeRule.onNodeWithTag("btn_8").performClick()
        composeRule.onNodeWithTag("btn_div").performClick()
        composeRule.onNodeWithTag("btn_0").performClick()
        composeRule.onNodeWithTag("btn_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("display_error").assertIsDisplayed()

        // Navigate to History and clear it
        composeRule.onNodeWithTag("history_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("clear_history_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("confirm_clear_history_button").performClick()
        composeRule.waitForIdle()
        assertTrue(repo.currentHistory().isEmpty())
    }

    @Test
    fun `scientific mode memory and theme switching work properly`() {
        val repo = FakeCalculatorRepository()
        val vm = CalculatorViewModel(repo)
        composeRule.setContent {
            NavoraCalculatorApp(repository = repo, calculatorViewModel = vm)
        }
        composeRule.waitForIdle()

        // Toggle theme from default dark to light
        assertTrue(repo.currentSettings().isDarkTheme)
        composeRule.onNodeWithTag("theme_toggle_button").performClick()
        composeRule.waitForIdle()
        assertFalse(repo.currentSettings().isDarkTheme)

        // Expand scientific mode and compute sqrt(9) = ۳
        composeRule.onNodeWithTag("toggle_scientific_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_sqrt").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("btn_9").performClick()
        composeRule.onNodeWithTag("btn_close_paren").performClick()
        composeRule.onNodeWithTag("btn_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("display_result").assertTextContains("۳", substring = true)

        // Memory M+ and MR and MC
        composeRule.onNodeWithTag("btn_m_plus").performClick()
        composeRule.waitForIdle()
        assertTrue(repo.currentSettings().hasMemory)
        assertEquals(3.0, repo.currentSettings().memoryValue, 1e-6)
        composeRule.onNodeWithTag("display_memory_badge").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_clear").performClick()
        composeRule.onNodeWithTag("btn_mr").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("display_expression").assertTextContains("۳", substring = true)

        composeRule.onNodeWithTag("btn_mc").performClick()
        composeRule.waitForIdle()
        assertFalse(repo.currentSettings().hasMemory)
    }

    @Test
    fun `settings and about screens update preferences and show version`() {
        val repo = FakeCalculatorRepository()
        val vm = CalculatorViewModel(repo)
        composeRule.setContent {
            NavoraCalculatorApp(repository = repo, calculatorViewModel = vm)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_digits_english").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_haptic_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_grouping_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_angle_rad").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(NumberFormatMode.ENGLISH, repo.currentSettings().numberFormatMode)
        assertFalse(repo.currentSettings().hapticEnabled)
        assertFalse(repo.currentSettings().useGrouping)
        assertEquals(AngleUnit.RAD, repo.currentSettings().angleUnit)

        composeRule.onNodeWithTag("settings_about_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("about_version_text").assertTextContains(BuildConfig.VERSION_NAME)
    }
}
