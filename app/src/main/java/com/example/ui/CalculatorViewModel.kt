package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CalculationEntity
import com.example.data.preferences.UserSettings
import com.example.data.repository.CalculatorRepository
import com.example.domain.math.AngleUnit
import com.example.domain.math.CalcError
import com.example.domain.math.EvalResult
import com.example.domain.math.ExpressionEditor
import com.example.domain.math.MathEngine
import com.example.domain.math.NumberFormatMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val finalResult: String = "",
    val error: CalcError? = null,
    val justEvaluated: Boolean = false,
    val isScientificMode: Boolean = false,
    val isInverseScientific: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val history: List<CalculationEntity> = emptyList(),
)

private data class WorkingCalcState(
    val expression: String = "",
    val livePreview: String = "",
    val finalResult: String = "",
    val error: CalcError? = null,
    val justEvaluated: Boolean = false,
    val isScientificMode: Boolean = false,
    val isInverseScientific: Boolean = false,
)

class CalculatorViewModel(
    private val repository: CalculatorRepository,
) : ViewModel() {

    private val workingState = MutableStateFlow(WorkingCalcState())

    val uiState: StateFlow<CalculatorUiState> = combine(
        workingState,
        repository.settings,
        repository.history,
    ) { work, settings, history ->
        CalculatorUiState(
            expression = work.expression,
            livePreview = work.livePreview,
            finalResult = work.finalResult,
            error = work.error,
            justEvaluated = work.justEvaluated,
            isScientificMode = work.isScientificMode,
            isInverseScientific = work.isInverseScientific,
            settings = settings,
            history = history,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalculatorUiState(),
    )

    fun onDigit(digit: Char) {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendDigit(base, digit)
        }
    }

    fun onDecimal() {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendDecimal(base)
        }
    }

    fun onOperator(op: Char) {
        updateExpression { state ->
            val base = if (state.justEvaluated && state.finalResult.isNotEmpty() && state.error == null) {
                state.finalResult
            } else {
                state.expression
            }
            ExpressionEditor.appendOperator(base, op)
        }
    }

    fun onOpenParen() {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendOpenParen(base)
        }
    }

    fun onCloseParen() {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendCloseParen(base)
        }
    }

    fun onSmartParen() {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendSmartParenthesis(base)
        }
    }

    fun onPercent() {
        updateExpression { state ->
            val base = if (state.justEvaluated && state.finalResult.isNotEmpty() && state.error == null) {
                state.finalResult
            } else {
                state.expression
            }
            ExpressionEditor.appendPostfix(base, '%')
        }
    }

    fun onFactorial() {
        updateExpression { state ->
            val base = if (state.justEvaluated && state.finalResult.isNotEmpty() && state.error == null) {
                state.finalResult
            } else {
                state.expression
            }
            ExpressionEditor.appendPostfix(base, '!')
        }
    }

    fun onSquare() {
        updateExpression { state ->
            val base = if (state.justEvaluated && state.finalResult.isNotEmpty() && state.error == null) {
                state.finalResult
            } else {
                state.expression
            }
            if (base.isEmpty()) "" else "$base^2"
        }
    }

    fun onPowerTen() {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            "${base}10^"
        }
    }

    fun onToggleSign() {
        updateExpression { state ->
            val base = if (state.justEvaluated && state.finalResult.isNotEmpty() && state.error == null) {
                state.finalResult
            } else {
                state.expression
            }
            ExpressionEditor.toggleSign(base)
        }
    }

    fun onScientificFunction(funcCall: String) {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendFunction(base, funcCall)
        }
    }

    fun onConstant(constant: String) {
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            ExpressionEditor.appendConstant(base, constant)
        }
    }

    fun onBackspace() {
        workingState.update { state ->
            if (state.justEvaluated || state.error != null) {
                val trimmed = ExpressionEditor.backspace(state.expression)
                recomputeWorking(state.copy(expression = trimmed, justEvaluated = false, error = null, finalResult = ""))
            } else {
                val trimmed = ExpressionEditor.backspace(state.expression)
                recomputeWorking(state.copy(expression = trimmed))
            }
        }
    }

    fun onClearAll() {
        workingState.update {
            it.copy(
                expression = "",
                livePreview = "",
                finalResult = "",
                error = null,
                justEvaluated = false,
            )
        }
    }

    fun onEquals() {
        val current = workingState.value
        val expr = current.expression
        if (expr.isBlank()) return

        val angleUnit = uiState.value.settings.angleUnit
        when (val result = MathEngine.evaluate(expr, angleUnit = angleUnit, autoCloseParentheses = true)) {
            is EvalResult.Success -> {
                workingState.update {
                    it.copy(
                        finalResult = result.canonicalText,
                        livePreview = "",
                        error = null,
                        justEvaluated = true,
                    )
                }
                if (expr != result.canonicalText) {
                    viewModelScope.launch {
                        repository.addHistoryEntry(expr, result.canonicalText)
                    }
                }
            }
            is EvalResult.Error -> {
                workingState.update {
                    it.copy(
                        error = result.error,
                        finalResult = "",
                        livePreview = "",
                        justEvaluated = false,
                    )
                }
            }
        }
    }

    fun onToggleScientificMode() {
        workingState.update { it.copy(isScientificMode = !it.isScientificMode) }
    }

    fun onToggleInverseScientific() {
        workingState.update { it.copy(isInverseScientific = !it.isInverseScientific) }
    }

    fun onMemoryClear() {
        viewModelScope.launch {
            repository.setMemory(0.0, false)
        }
    }

    fun onMemoryRecall() {
        val settings = uiState.value.settings
        if (!settings.hasMemory) return
        val memStr = MathEngine.formatCanonical(settings.memoryValue)
        updateExpression { state ->
            val base = if (state.justEvaluated) "" else state.expression
            if (base.isEmpty()) memStr else "$base$memStr"
        }
    }

    fun onMemoryAdd() {
        val valueToAdd = resolveCurrentNumericValue() ?: return
        val currentMem = uiState.value.settings.memoryValue
        viewModelScope.launch {
            repository.setMemory(currentMem + valueToAdd, true)
        }
    }

    fun onMemorySubtract() {
        val valueToSub = resolveCurrentNumericValue() ?: return
        val currentMem = uiState.value.settings.memoryValue
        viewModelScope.launch {
            repository.setMemory(currentMem - valueToSub, true)
        }
    }

    fun onUseHistoryEntry(entry: CalculationEntity) {
        workingState.update {
            recomputeWorking(
                it.copy(
                    expression = entry.result,
                    finalResult = entry.result,
                    error = null,
                    justEvaluated = true,
                ),
            )
        }
    }

    fun onDeleteHistoryEntry(id: Long) {
        viewModelScope.launch { repository.deleteHistoryEntry(id) }
    }

    fun onClearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun onToggleTheme() {
        val current = uiState.value.settings.isDarkTheme
        viewModelScope.launch { repository.setDarkTheme(!current) }
    }

    fun onSetDarkTheme(isDark: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(isDark) }
    }

    fun onSetHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticEnabled(enabled) }
    }

    fun onSetNumberFormatMode(mode: NumberFormatMode) {
        viewModelScope.launch { repository.setNumberFormatMode(mode) }
    }

    fun onSetUseGrouping(enabled: Boolean) {
        viewModelScope.launch { repository.setUseGrouping(enabled) }
    }

    fun onSetAngleUnit(unit: AngleUnit) {
        viewModelScope.launch {
            repository.setAngleUnit(unit)
            workingState.update { recomputeWorking(it, overrideAngleUnit = unit) }
        }
    }

    private fun resolveCurrentNumericValue(): Double? {
        val work = workingState.value
        val angleUnit = uiState.value.settings.angleUnit
        if (work.justEvaluated && work.finalResult.isNotEmpty()) {
            return work.finalResult.toDoubleOrNull()
        }
        if (work.expression.isBlank()) return null
        return when (val res = MathEngine.evaluate(work.expression, angleUnit, autoCloseParentheses = true)) {
            is EvalResult.Success -> res.value
            is EvalResult.Error -> null
        }
    }

    private fun updateExpression(transform: (WorkingCalcState) -> String) {
        workingState.update { state ->
            val nextExpr = transform(state)
            recomputeWorking(
                state.copy(
                    expression = nextExpr,
                    justEvaluated = false,
                    finalResult = "",
                    error = null,
                ),
            )
        }
    }

    private fun recomputeWorking(
        state: WorkingCalcState,
        overrideAngleUnit: AngleUnit? = null,
    ): WorkingCalcState {
        val expr = state.expression
        if (expr.isBlank()) {
            return state.copy(livePreview = "")
        }
        val angleUnit = overrideAngleUnit ?: uiState.value.settings.angleUnit
        val eval = MathEngine.evaluate(expr, angleUnit = angleUnit, autoCloseParentheses = true)
        val preview = when (eval) {
            is EvalResult.Success -> {
                if (eval.canonicalText == MathEngine.normalizeInput(expr)) "" else eval.canonicalText
            }
            is EvalResult.Error -> ""
        }
        return state.copy(livePreview = preview)
    }

    class Factory(private val repository: CalculatorRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(repository) as T
        }
    }
}
