package com.silver.calculator.ui

import androidx.lifecycle.ViewModel
import com.silver.calculator.engine.CalculatorEngine
import com.silver.calculator.engine.EvalResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HistoryItem(
    val expression: String,
    val result: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val isDarkTheme: Boolean = true,
    val showHistory: Boolean = false,
    val history: List<HistoryItem> = emptyList()
)

class CalculatorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val operators = setOf('+', '-', '×', '÷')

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base == "0" && digit == "0") {
                "0"
            } else if (base == "0") {
                digit
            } else {
                base + digit
            }
            updatePreview(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "0" else state.expression
            // Check current number segment for existing decimal point
            val lastOpIndex = base.lastIndexOfAny(operators.toCharArray())
            val currentSegment = if (lastOpIndex == -1) base else base.substring(lastOpIndex + 1)
            if (currentSegment.contains('.')) {
                return@update state
            }
            val next = if (currentSegment.isEmpty()) base + "0." else "$base."
            updatePreview(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                // Allow starting with negative sign
                if (op == "-") {
                    return@update state.copy(expression = "-", justEvaluated = false, errorMessage = null)
                }
                return@update state
            }
            if (expr == "-") return@update state

            val lastChar = expr.last()
            val next = if (lastChar in operators) {
                expr.dropLast(1) + op
            } else {
                expr + op
            }
            state.copy(expression = next, justEvaluated = false, errorMessage = null, previewResult = "")
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty() || expr.last() in operators || expr.last() == '%') {
                return@update state
            }
            val next = "$expr%"
            updatePreview(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update state.copy(expression = "-", justEvaluated = false, errorMessage = null)
            }
            if (expr == "-") {
                return@update state.copy(expression = "", justEvaluated = false, errorMessage = null)
            }

            // Toggle sign of the last number segment
            val lastOpIndex = findLastBinaryOperatorIndex(expr)
            val prefix = if (lastOpIndex == -1) "" else expr.substring(0, lastOpIndex + 1)
            val segment = if (lastOpIndex == -1) expr else expr.substring(lastOpIndex + 1)

            if (segment.isEmpty()) {
                return@update state.copy(expression = "$prefix-", justEvaluated = false)
            }

            val toggled = if (segment.startsWith("-")) {
                segment.drop(1)
            } else {
                "-$segment"
            }
            updatePreview(
                state.copy(
                    expression = prefix + toggled,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                previewResult = "",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun onDelete() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val next = state.expression.dropLast(1)
            updatePreview(
                state.copy(
                    expression = next,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty() || expr == "-") return@update state

            // Trim trailing binary operator before evaluating
            val evalExpr = if (expr.last() in operators) expr.dropLast(1) else expr
            if (evalExpr.isEmpty()) return@update state

            when (val res = CalculatorEngine.evaluate(evalExpr)) {
                is EvalResult.Success -> {
                    val newHistory = if (evalExpr != res.formatted) {
                        listOf(HistoryItem(evalExpr, res.formatted)) + state.history.take(49)
                    } else {
                        state.history
                    }
                    state.copy(
                        expression = res.formatted,
                        previewResult = "",
                        errorMessage = null,
                        justEvaluated = true,
                        history = newHistory
                    )
                }
                is EvalResult.Error -> {
                    state.copy(
                        errorMessage = res.message,
                        previewResult = ""
                    )
                }
            }
        }
    }

    fun onToggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun onSetShowHistory(show: Boolean) {
        _uiState.update { it.copy(showHistory = show) }
    }

    fun onSelectHistoryItem(item: HistoryItem) {
        _uiState.update {
            it.copy(
                expression = item.result,
                previewResult = "",
                errorMessage = null,
                justEvaluated = true,
                showHistory = false
            )
        }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun updatePreview(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression
        if (expr.isEmpty() || expr == "-" || expr.last() in operators) {
            return state.copy(previewResult = "")
        }
        val hasOperatorOrPercent = expr.drop(1).any { it in operators || it == '%' }
        if (!hasOperatorOrPercent) {
            return state.copy(previewResult = "")
        }
        return when (val res = CalculatorEngine.evaluate(expr)) {
            is EvalResult.Success -> state.copy(previewResult = res.formatted)
            is EvalResult.Error -> state.copy(previewResult = "")
        }
    }

    private fun findLastBinaryOperatorIndex(expr: String): Int {
        for (i in expr.length - 1 downTo 1) {
            val ch = expr[i]
            if (ch in operators) {
                // Skip unary minus after another operator (e.g. 5*-3)
                if (ch == '-' && expr[i - 1] in operators) {
                    continue
                }
                return i
            }
        }
        return -1
    }
}
