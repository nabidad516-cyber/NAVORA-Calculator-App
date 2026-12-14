package com.example.data.repository

import android.content.Context
import com.example.data.local.CalculationDao
import com.example.data.local.CalculationEntity
import com.example.data.local.CalculatorDatabase
import com.example.data.preferences.UserSettings
import com.example.data.preferences.UserSettingsDataStore
import com.example.domain.math.AngleUnit
import com.example.domain.math.NumberFormatMode
import kotlinx.coroutines.flow.Flow

interface CalculatorRepository {
    val settings: Flow<UserSettings>
    val history: Flow<List<CalculationEntity>>

    suspend fun setDarkTheme(isDark: Boolean)
    suspend fun setHapticEnabled(enabled: Boolean)
    suspend fun setNumberFormatMode(mode: NumberFormatMode)
    suspend fun setUseGrouping(enabled: Boolean)
    suspend fun setAngleUnit(unit: AngleUnit)
    suspend fun setMemory(value: Double, hasMemory: Boolean)

    suspend fun addHistoryEntry(expression: String, result: String)
    suspend fun deleteHistoryEntry(id: Long)
    suspend fun clearHistory()
}

class DefaultCalculatorRepository(
    private val dao: CalculationDao,
    private val settingsStore: UserSettingsDataStore,
) : CalculatorRepository {

    override val settings: Flow<UserSettings> = settingsStore.settingsFlow

    override val history: Flow<List<CalculationEntity>> = dao.observeHistory()

    override suspend fun setDarkTheme(isDark: Boolean) = settingsStore.setDarkTheme(isDark)

    override suspend fun setHapticEnabled(enabled: Boolean) = settingsStore.setHapticEnabled(enabled)

    override suspend fun setNumberFormatMode(mode: NumberFormatMode) =
        settingsStore.setNumberFormatMode(mode)

    override suspend fun setUseGrouping(enabled: Boolean) = settingsStore.setUseGrouping(enabled)

    override suspend fun setAngleUnit(unit: AngleUnit) = settingsStore.setAngleUnit(unit)

    override suspend fun setMemory(value: Double, hasMemory: Boolean) =
        settingsStore.setMemory(value, hasMemory)

    override suspend fun addHistoryEntry(expression: String, result: String) {
        dao.insert(CalculationEntity(expression = expression, result = result))
    }

    override suspend fun deleteHistoryEntry(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun clearHistory() {
        dao.clearAll()
    }

    companion object {
        @Volatile
        private var INSTANCE: CalculatorRepository? = null

        fun getInstance(context: Context): CalculatorRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DefaultCalculatorRepository(
                    dao = CalculatorDatabase.getInstance(context).calculationDao(),
                    settingsStore = UserSettingsDataStore(context.applicationContext),
                ).also { INSTANCE = it }
            }
        }
    }
}
