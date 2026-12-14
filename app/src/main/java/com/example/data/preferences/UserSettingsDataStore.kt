package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.math.AngleUnit
import com.example.domain.math.NumberFormatMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calculatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "navora_calculator_settings",
)

data class UserSettings(
    val isDarkTheme: Boolean = true,
    val hapticEnabled: Boolean = true,
    val numberFormatMode: NumberFormatMode = NumberFormatMode.PERSIAN,
    val useGrouping: Boolean = true,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
)

class UserSettingsDataStore(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val NUMBER_FORMAT_MODE = stringPreferencesKey("number_format_mode")
        val USE_GROUPING = booleanPreferencesKey("use_grouping")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val MEMORY_VALUE = doublePreferencesKey("memory_value")
        val HAS_MEMORY = booleanPreferencesKey("has_memory")
    }

    val settingsFlow: Flow<UserSettings> = context.calculatorDataStore.data.map { prefs ->
        UserSettings(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            numberFormatMode = prefs[Keys.NUMBER_FORMAT_MODE]?.let { raw ->
                runCatching { NumberFormatMode.valueOf(raw) }.getOrNull()
            } ?: NumberFormatMode.PERSIAN,
            useGrouping = prefs[Keys.USE_GROUPING] ?: true,
            angleUnit = prefs[Keys.ANGLE_UNIT]?.let { raw ->
                runCatching { AngleUnit.valueOf(raw) }.getOrNull()
            } ?: AngleUnit.DEG,
            memoryValue = prefs[Keys.MEMORY_VALUE] ?: 0.0,
            hasMemory = prefs[Keys.HAS_MEMORY] ?: false,
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.calculatorDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.calculatorDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setNumberFormatMode(mode: NumberFormatMode) {
        context.calculatorDataStore.edit { it[Keys.NUMBER_FORMAT_MODE] = mode.name }
    }

    suspend fun setUseGrouping(enabled: Boolean) {
        context.calculatorDataStore.edit { it[Keys.USE_GROUPING] = enabled }
    }

    suspend fun setAngleUnit(unit: AngleUnit) {
        context.calculatorDataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun setMemory(value: Double, hasMemory: Boolean) {
        context.calculatorDataStore.edit {
            it[Keys.MEMORY_VALUE] = value
            it[Keys.HAS_MEMORY] = hasMemory
        }
    }
}
