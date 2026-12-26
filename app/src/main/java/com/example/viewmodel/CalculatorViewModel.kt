package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationEntity
import com.example.data.CalculationRepository
import com.example.data.SavedCalculationEntity
import com.example.data.preferences.AccentColorPreset
import com.example.data.preferences.PreferencesRepository
import com.example.math.AngleUnit
import com.example.math.MathEngine
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.SaveValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CalculatorMode {
    STANDARD,
    SCIENTIFIC
}

data class CalculatorUiState(
    val expression: String = "",
    val displayValue: String = "0",
    val liveResultPreview: String? = null,
    val livePreviewError: String? = null,
    val livePreviewErrorDetail: String? = null,
    val mode: CalculatorMode = CalculatorMode.STANDARD,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val numberFormat: NumberFormatStyle = NumberFormatStyle.STANDARD,
    val accentColor: AccentColorPreset = AccentColorPreset.CORAL_SLATE,
    val isInverse: Boolean = false,
    val isDarkTheme: Boolean = false,
    val isSoundEnabled: Boolean = false,
    val isHapticsEnabled: Boolean = true,
    val isNewCalculation: Boolean = true,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val evaluationEventId: Long = 0L,
    val errorEventId: Long = 0L,
    val clearEventId: Long = 0L,
    val lastClearHadContent: Boolean = false,
    val cursorIndex: Int = 0,
    val persistedHistory: List<CalculationEntity> = emptyList()
) {
    /** Presentation-only formatted display text; internal state always stays raw/unformatted. */
    val formattedDisplayValue: String
        get() = if (hasError) {
            displayValue.ifBlank { "Error" }
        } else {
            NumberFormatter.formatRawString(
                rawValue = displayValue,
                style = numberFormat,
                isTypingInProgress = !isNewCalculation
            )
        }

    /** Presentation-only formatted live preview text. */
    val formattedLivePreview: String?
        get() = liveResultPreview?.let { raw ->
            NumberFormatter.formatRawString(
                rawValue = raw,
                style = numberFormat,
                isTypingInProgress = false
            )
        }

    /** True when the primary result slot is presenting an error or undefined mathematical state. */
    val isResultErrorState: Boolean
        get() = hasError || (!isNewCalculation && livePreviewError != null)

    /**
     * Authoritative 2-row primary result output:
     * - Committed error (after `=`) -> concise error label (e.g. "Undefined", "Domain error", "Error")
     * - Committed / initial / recalled calculation -> formatted result value
     * - Active valid expression -> formatted live evaluation result (never the last operand!)
     * - Active invalid math expression (e.g. "5 ÷ 0") -> concise error label ("Undefined")
     * - Single plain number without operators -> formatted number
     * - Incomplete expression (e.g. "25 × ", "sin(") -> blank neutral preview
     */
    val primaryResultText: String
        get() = when {
            hasError -> displayValue.ifBlank { "Error" }
            isNewCalculation -> formattedDisplayValue
            liveResultPreview != null -> formattedLivePreview ?: ""
            livePreviewError != null -> livePreviewError
            expression.isBlank() -> formattedDisplayValue
            !hasExpressionOperatorOrFunction(expression) -> formattedDisplayValue
            else -> ""
        }

    /** Optional restrained supporting caption for error/undefined states (e.g. "Not defined in real arithmetic"). */
    val primaryResultSupportingText: String?
        get() {
            val detail = when {
                hasError -> errorMessage
                !isNewCalculation && livePreviewError != null -> livePreviewErrorDetail
                else -> null
            }
            return detail?.takeIf { it.isNotBlank() && !it.equals(primaryResultText, ignoreCase = true) }
        }

    /**
     * Fresh mathematical validation of the current calculator expression/result for saving.
     * Never trusts stale preview values and rejects incomplete/invalid/error states.
     */
    val saveValidation: SaveValidationResult
        get() {
            if (hasError) {
                return SaveValidationResult.Invalid(errorMessage ?: "Cannot save an error state.")
            }
            val candidateExpr = expression.ifBlank {
                if (displayValue.isNotBlank() && displayValue != "0") displayValue else ""
            }
            return MathEngine.validateForSaving(candidateExpr, angleUnit)
        }

    val canSaveCalculation: Boolean
        get() = saveValidation is SaveValidationResult.Valid

    companion object {
        internal fun hasExpressionOperatorOrFunction(expr: String): Boolean {
            val trimmed = expr.trim()
            if (trimmed.isEmpty()) return false
            val body = if (trimmed.startsWith("-")) trimmed.drop(1) else trimmed
            return body.any {
                it == '+' || it == '-' || it == '×' || it == '÷' ||
                    it == '^' || it == '%' || it == '!' || it == '√' ||
                    it == '(' || it == ')' || it == 'π' || it.isLetter()
            }
        }
    }
}

class CalculatorViewModel(
    private val repository: CalculationRepository? = null,
    private val preferencesRepository: PreferencesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        repository?.let { repo ->
            viewModelScope.launch {
                repo.recentCalculations.collect { list ->
                    _uiState.update { it.copy(persistedHistory = list) }
                }
            }
        }
        preferencesRepository?.let { prefsRepo ->
            viewModelScope.launch {
                prefsRepo.userPreferences.collect { prefs ->
                    _uiState.update { state ->
                        val recomputedLive = if (state.expression.isNotEmpty() && !state.isNewCalculation) {
                            computeLiveEvaluation(state.expression, prefs.angleUnit)
                        } else {
                            LiveEvaluation(
                                preview = state.liveResultPreview,
                                error = state.livePreviewError,
                                errorDetail = state.livePreviewErrorDetail
                            )
                        }
                        state.copy(
                            isDarkTheme = prefs.isDarkTheme,
                            mode = if (prefs.isScientificMode) CalculatorMode.SCIENTIFIC else CalculatorMode.STANDARD,
                            angleUnit = prefs.angleUnit,
                            numberFormat = prefs.numberFormat,
                            isHapticsEnabled = prefs.isHapticsEnabled,
                            isSoundEnabled = prefs.isSoundEnabled,
                            accentColor = prefs.accentColor,
                            liveResultPreview = recomputedLive.preview,
                            livePreviewError = recomputedLive.error,
                            livePreviewErrorDetail = recomputedLive.errorDetail
                        )
                    }
                }
            }
        }
    }

    fun setCursorIndex(index: Int) {
        _uiState.update { state ->
            if (state.hasError || state.expression.isEmpty()) {
                return@update state.copy(cursorIndex = 0)
            }
            val clamped = index.coerceIn(0, state.expression.length)
            if (state.isNewCalculation) {
                val live = computeLiveEvaluation(state.expression, state.angleUnit)
                state.copy(
                    cursorIndex = clamped,
                    isNewCalculation = false,
                    displayValue = getCurrentNumberSegment(state.expression.substring(0, clamped)),
                    liveResultPreview = live.preview,
                    livePreviewError = live.error,
                    livePreviewErrorDetail = live.errorDetail
                )
            } else if (state.cursorIndex == clamped) {
                state
            } else {
                state.copy(cursorIndex = clamped)
            }
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val newIsNewCalc = false
            val newExpr: String
            val newCursor: Int
            val newDisplay: String

            if (state.hasError || state.isNewCalculation) {
                newExpr = digit
                newCursor = digit.length
                newDisplay = digit
            } else if (state.expression == "0") {
                newExpr = digit
                newCursor = digit.length
                newDisplay = digit
            } else {
                val cursor = state.cursorIndex.coerceIn(0, state.expression.length)
                val before = state.expression.substring(0, cursor)
                val after = state.expression.substring(cursor)
                newExpr = before + digit + after
                newCursor = cursor + digit.length
                newDisplay = getCurrentNumberSegment(newExpr.substring(0, newCursor))
            }

            val live = computeLiveEvaluation(newExpr, state.angleUnit)
            state.copy(
                expression = newExpr,
                cursorIndex = newCursor,
                displayValue = newDisplay,
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                isNewCalculation = newIsNewCalc,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            if (state.hasError || state.isNewCalculation) {
                val newExpr = "0."
                state.copy(
                    expression = newExpr,
                    cursorIndex = newExpr.length,
                    displayValue = newExpr,
                    liveResultPreview = null,
                    livePreviewError = null,
                    livePreviewErrorDetail = null,
                    isNewCalculation = false,
                    hasError = false,
                    errorMessage = null
                )
            } else {
                val cursor = state.cursorIndex.coerceIn(0, state.expression.length)
                val currentSegment = getNumberSegmentAroundCursor(state.expression, cursor)
                if (!currentSegment.contains(".")) {
                    val before = state.expression.substring(0, cursor)
                    val after = state.expression.substring(cursor)
                    val toInsert = if (
                        before.isEmpty() ||
                        before.endsWith(" ") ||
                        before.endsWith("(") ||
                        isLastCharOperator(before)
                    ) {
                        "0."
                    } else {
                        "."
                    }
                    val newExpr = before + toInsert + after
                    val newCursor = cursor + toInsert.length
                    val newDisplay = getCurrentNumberSegment(newExpr.substring(0, newCursor))
                    val live = computeLiveEvaluation(newExpr, state.angleUnit)
                    state.copy(
                        expression = newExpr,
                        cursorIndex = newCursor,
                        displayValue = newDisplay,
                        liveResultPreview = live.preview,
                        livePreviewError = live.error,
                        livePreviewErrorDetail = live.errorDetail
                    )
                } else {
                    state
                }
            }
        }
    }

    fun onOperator(op: String) {
        val opSymbol = when (op) {
            "+", "-" -> op
            "×", "*" -> "×"
            "÷", "/" -> "÷"
            "^" -> "^"
            else -> op
        }

        _uiState.update { state ->
            if (state.hasError) return@update state

            val isFresh = state.isNewCalculation || state.expression.isEmpty()
            val expr = if (isFresh) state.displayValue else state.expression
            val cursor = if (isFresh) expr.length else state.cursorIndex.coerceIn(0, expr.length)

            val (newExpr, newCursor) = if (cursor == expr.length) {
                val updated = if (
                    expr.isNotEmpty() &&
                    (expr.endsWith(" + ") || expr.endsWith(" - ") || expr.endsWith(" × ") || expr.endsWith(" ÷ ") || expr.endsWith("^"))
                ) {
                    if (expr.endsWith("^")) {
                        expr.dropLast(1) + " $opSymbol "
                    } else {
                        expr.dropLast(3) + " $opSymbol "
                    }
                } else {
                    "$expr $opSymbol "
                }
                updated to updated.length
            } else {
                val before = expr.substring(0, cursor)
                val after = expr.substring(cursor)
                val replacedOp = SPACED_OPERATORS.firstOrNull { before.endsWith(it) }
                when {
                    replacedOp != null -> {
                        val nextBefore = before.dropLast(replacedOp.length) + " $opSymbol "
                        (nextBefore + after) to nextBefore.length
                    }
                    before.endsWith("^") -> {
                        val nextBefore = before.dropLast(1) + " $opSymbol "
                        (nextBefore + after) to nextBefore.length
                    }
                    opSymbol == "^" -> {
                        val nextBefore = "$before^"
                        (nextBefore + after) to nextBefore.length
                    }
                    else -> {
                        val leadingSpace = if (before.isEmpty() || before.endsWith(" ") || before.endsWith("(")) "" else " "
                        val trailingSpace = if (after.isEmpty() || after.startsWith(" ")) "" else " "
                        val inserted = "$leadingSpace$opSymbol$trailingSpace"
                        (before + inserted + after) to (before.length + inserted.length)
                    }
                }
            }

            val live = computeLiveEvaluation(newExpr, state.angleUnit)
            state.copy(
                expression = newExpr,
                cursorIndex = newCursor,
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                isNewCalculation = false,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun onPercentage() {
        _uiState.update { state ->
            if (state.hasError || state.expression.isEmpty()) return@update state
            val cursor = if (state.isNewCalculation) {
                state.expression.length
            } else {
                state.cursorIndex.coerceIn(0, state.expression.length)
            }
            val newExpr = state.expression.substring(0, cursor) + "%" + state.expression.substring(cursor)
            val newCursor = cursor + 1
            val live = computeLiveEvaluation(newExpr, state.angleUnit)
            state.copy(
                expression = newExpr,
                cursorIndex = newCursor,
                isNewCalculation = false,
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                displayValue = live.preview ?: state.displayValue
            )
        }
    }

    fun onNegate() {
        _uiState.update { state ->
            if (state.hasError) return@update state
            val expr = state.expression
            if (expr.isEmpty() || state.isNewCalculation) {
                val v = state.displayValue
                if (v == "0") return@update state
                val toggled = if (v.startsWith("-")) v.removePrefix("-") else "-$v"
                val live = computeLiveEvaluation(toggled, state.angleUnit)
                state.copy(
                    displayValue = toggled,
                    expression = toggled,
                    cursorIndex = toggled.length,
                    liveResultPreview = live.preview,
                    livePreviewError = live.error,
                    livePreviewErrorDetail = live.errorDetail,
                    isNewCalculation = false
                )
            } else {
                val cursor = state.cursorIndex.coerceIn(0, expr.length)
                val (newExpr, newCursor) = if (cursor == expr.length) {
                    val toggled = toggleLastOperandSign(expr)
                    toggled to toggled.length
                } else {
                    var targetEnd = cursor
                    while (targetEnd < expr.length && (expr[targetEnd].isDigit() || expr[targetEnd] == '.')) {
                        targetEnd++
                    }
                    val beforeTarget = expr.substring(0, targetEnd)
                    val afterTarget = expr.substring(targetEnd)
                    val toggledBefore = toggleLastOperandSign(beforeTarget)
                    val delta = toggledBefore.length - beforeTarget.length
                    (toggledBefore + afterTarget) to (cursor + delta).coerceIn(0, toggledBefore.length + afterTarget.length)
                }
                val live = computeLiveEvaluation(newExpr, state.angleUnit)
                state.copy(
                    expression = newExpr,
                    cursorIndex = newCursor,
                    displayValue = getCurrentNumberSegment(newExpr.substring(0, newCursor)),
                    liveResultPreview = live.preview,
                    livePreviewError = live.error,
                    livePreviewErrorDetail = live.errorDetail
                )
            }
        }
    }

    private fun toggleLastOperandSign(expr: String): String {
        val negParenSuffix = NEG_PAREN_SUFFIX_REGEX.find(expr)
        if (negParenSuffix != null) {
            return expr.substring(0, negParenSuffix.range.first) + negParenSuffix.groupValues[1]
        }

        if (expr.endsWith(")")) {
            val openIdx = findMatchingOpenParenIndex(expr, expr.lastIndex)
            if (openIdx >= 0) {
                if (openIdx + 1 < expr.length && expr[openIdx + 1] == '-') {
                    val unwrapped = expr.substring(openIdx + 2, expr.length - 1)
                    if (unwrapped.isNotEmpty()) {
                        return expr.substring(0, openIdx) + unwrapped
                    }
                }
                var groupStart = openIdx
                while (groupStart > 0 && (expr[groupStart - 1].isLetter() || expr[groupStart - 1] == '√')) {
                    groupStart--
                }
                val group = expr.substring(groupStart)
                return when {
                    groupStart == 0 -> "-$group"
                    groupStart == 1 && expr[0] == '-' -> group
                    else -> expr.substring(0, groupStart) + "(-$group)"
                }
            }
        }

        val lastOpIndex = expr.lastIndexOfAny(charArrayOf('+', '-', '×', '÷', '^', '('))
        if (lastOpIndex == -1) {
            return if (expr.startsWith("-")) expr.removePrefix("-") else "-$expr"
        }
        if (lastOpIndex == 0 && expr.startsWith("-")) {
            return expr.removePrefix("-")
        }

        if (expr[lastOpIndex] == '-') {
            val beforeMinus = expr.substring(0, lastOpIndex).trimEnd()
            if (beforeMinus.endsWith("(")) {
                return expr.substring(0, lastOpIndex) + expr.substring(lastOpIndex + 1)
            }
        }

        val prefix = expr.substring(0, lastOpIndex + 1)
        val suffix = expr.substring(lastOpIndex + 1).trim()
        if (suffix.isEmpty()) return expr

        return when {
            expr[lastOpIndex] == '(' -> "$prefix-$suffix"
            expr[lastOpIndex] == '^' && !prefix.endsWith(" ") -> "$prefix(-$suffix)"
            else -> prefix.trimEnd() + " (-$suffix)"
        }
    }

    private fun findMatchingOpenParenIndex(expr: String, closeIdx: Int): Int {
        var depth = 0
        for (i in closeIdx downTo 0) {
            when (expr[i]) {
                ')' -> depth++
                '(' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    fun onParenthesis(open: Boolean) {
        _uiState.update { state ->
            val paren = if (open) "(" else ")"
            val (newExpr, newCursor) = if (state.isNewCalculation || state.hasError) {
                paren to paren.length
            } else {
                val cursor = state.cursorIndex.coerceIn(0, state.expression.length)
                (state.expression.substring(0, cursor) + paren + state.expression.substring(cursor)) to (cursor + paren.length)
            }
            val live = computeLiveEvaluation(newExpr, state.angleUnit)
            state.copy(
                expression = newExpr,
                cursorIndex = newCursor,
                displayValue = if (open) paren else (live.preview ?: state.displayValue),
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                isNewCalculation = false,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun onScientificFunction(fnName: String) {
        _uiState.update { state ->
            val resolvedFn = when {
                state.isInverse && fnName == "sin" -> "asin"
                state.isInverse && fnName == "cos" -> "acos"
                state.isInverse && fnName == "tan" -> "atan"
                state.isInverse && fnName == "ln" -> "e^"
                state.isInverse && fnName == "log" -> "10^"
                else -> fnName
            }

            val toAppend = when (resolvedFn) {
                "sqrt", "√" -> "√("
                "cbrt" -> "cbrt("
                "sqr" -> "^2"
                "pow" -> "^"
                "fact" -> "!"
                "inv" -> ""
                "reciprocal" -> "^(-1)"
                "e^" -> "e^("
                "10^" -> "10^("
                else -> "$resolvedFn("
            }

            val isPostfixOp = resolvedFn == "sqr" || resolvedFn == "pow" || resolvedFn == "fact" || resolvedFn == "reciprocal"

            val (newExpr, newCursor) = when {
                state.hasError -> {
                    val v = if (isPostfixOp) "0$toAppend" else toAppend
                    v to v.length
                }
                state.isNewCalculation -> {
                    val v = if (isPostfixOp) state.displayValue + toAppend else toAppend
                    v to v.length
                }
                else -> {
                    val cursor = state.cursorIndex.coerceIn(0, state.expression.length)
                    val v = state.expression.substring(0, cursor) + toAppend + state.expression.substring(cursor)
                    v to (cursor + toAppend.length)
                }
            }

            val live = computeLiveEvaluation(newExpr, state.angleUnit)
            state.copy(
                expression = newExpr,
                cursorIndex = newCursor,
                displayValue = getCurrentNumberSegment(newExpr.substring(0, newCursor)),
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                isNewCalculation = false,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun onConstant(constant: String) {
        _uiState.update { state ->
            val (newExpr, newCursor) = if (state.isNewCalculation || state.hasError) {
                constant to constant.length
            } else {
                val cursor = state.cursorIndex.coerceIn(0, state.expression.length)
                val v = state.expression.substring(0, cursor) + constant + state.expression.substring(cursor)
                v to (cursor + constant.length)
            }
            val live = computeLiveEvaluation(newExpr, state.angleUnit)
            state.copy(
                expression = newExpr,
                cursorIndex = newCursor,
                displayValue = constant,
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                isNewCalculation = false,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun onEquals() {
        var pendingSave: Pair<String, String>? = null
        _uiState.update { state ->
            pendingSave = null
            val exprToEval = if (state.expression.isEmpty()) state.displayValue else state.expression
            if (exprToEval.isEmpty() || exprToEval == "0") return@update state

            val result = MathEngine.evaluate(exprToEval, state.angleUnit)
            if (result.isError) {
                state.copy(
                    hasError = true,
                    errorMessage = result.errorMessage ?: "Error",
                    displayValue = result.formatted.ifBlank { "Error" },
                    liveResultPreview = null,
                    livePreviewError = null,
                    livePreviewErrorDetail = null,
                    errorEventId = state.errorEventId + 1L
                )
            } else {
                pendingSave = exprToEval to result.formatted
                state.copy(
                    expression = exprToEval,
                    cursorIndex = exprToEval.length,
                    displayValue = result.formatted,
                    liveResultPreview = null,
                    livePreviewError = null,
                    livePreviewErrorDetail = null,
                    isNewCalculation = true,
                    hasError = false,
                    errorMessage = null,
                    evaluationEventId = state.evaluationEventId + 1L
                )
            }
        }
        pendingSave?.let { (expr, formatted) ->
            repository?.let { repo ->
                viewModelScope.launch {
                    repo.saveCalculation(expr, formatted)
                }
            }
        }
    }

    fun onClear() {
        _uiState.update { state ->
            val hadContent = state.expression.isNotEmpty() ||
                state.displayValue != "0" ||
                state.hasError ||
                state.livePreviewError != null
            state.copy(
                displayValue = "0",
                expression = "",
                cursorIndex = 0,
                liveResultPreview = null,
                livePreviewError = null,
                livePreviewErrorDetail = null,
                isNewCalculation = true,
                hasError = false,
                errorMessage = null,
                clearEventId = state.clearEventId + 1L,
                lastClearHadContent = hadContent
            )
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.hasError || state.expression.isEmpty()) {
                return@update state.copy(
                    displayValue = "0",
                    expression = "",
                    cursorIndex = 0,
                    liveResultPreview = null,
                    livePreviewError = null,
                    livePreviewErrorDetail = null,
                    isNewCalculation = true,
                    hasError = false,
                    errorMessage = null
                )
            }

            val cursor = state.cursorIndex.coerceIn(0, state.expression.length)
            if (cursor == 0) return@update state

            val before = state.expression.substring(0, cursor)
            val after = state.expression.substring(cursor)
            val multiCharSuffix = MULTI_CHAR_BACKSPACE_TOKENS.firstOrNull { before.endsWith(it) }
            val spacedOp = SPACED_OPERATORS.firstOrNull { before.endsWith(it) }
            val newBefore = when {
                multiCharSuffix != null -> before.dropLast(multiCharSuffix.length)
                spacedOp != null -> before.dropLast(spacedOp.length)
                else -> before.dropLast(1)
            }
            val cleanedAfter = if (newBefore.endsWith(" ") && after.startsWith(" ")) {
                after.drop(1)
            } else {
                after
            }
            val expr = newBefore + cleanedAfter
            val newCursor = newBefore.length.coerceIn(0, expr.length)

            val newDisplay = if (expr.isEmpty()) "0" else getCurrentNumberSegment(expr.substring(0, newCursor))
            val live = if (expr.isEmpty()) LiveEvaluation() else computeLiveEvaluation(expr, state.angleUnit)

            state.copy(
                expression = expr,
                cursorIndex = newCursor,
                displayValue = newDisplay,
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail,
                isNewCalculation = expr.isEmpty(),
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun toggleTheme() {
        val next = !_uiState.value.isDarkTheme
        _uiState.update { it.copy(isDarkTheme = next) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setDarkTheme(next) }
        }
    }

    fun setMode(mode: CalculatorMode) {
        _uiState.update { it.copy(mode = mode) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setScientificMode(mode == CalculatorMode.SCIENTIFIC) }
        }
    }

    fun toggleMode() {
        val next = if (_uiState.value.mode == CalculatorMode.STANDARD) {
            CalculatorMode.SCIENTIFIC
        } else {
            CalculatorMode.STANDARD
        }
        _uiState.update { it.copy(mode = next) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setScientificMode(next == CalculatorMode.SCIENTIFIC) }
        }
    }

    fun toggleAngleUnit() {
        val nextUnit = if (_uiState.value.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
        _uiState.update { state ->
            val live = if (state.expression.isNotEmpty() && !state.isNewCalculation) {
                computeLiveEvaluation(state.expression, nextUnit)
            } else {
                LiveEvaluation()
            }
            state.copy(
                angleUnit = nextUnit,
                liveResultPreview = live.preview,
                livePreviewError = live.error,
                livePreviewErrorDetail = live.errorDetail
            )
        }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setAngleUnit(nextUnit) }
        }
    }

    fun toggleInverse() {
        _uiState.update { it.copy(isInverse = !it.isInverse) }
    }

    fun toggleSound() {
        val next = !_uiState.value.isSoundEnabled
        _uiState.update { it.copy(isSoundEnabled = next) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setSoundEnabled(next) }
        }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.isHapticsEnabled
        _uiState.update { it.copy(isHapticsEnabled = next) }
        preferencesRepository?.let { repo ->
            viewModelScope.launch { repo.setHapticsEnabled(next) }
        }
    }

    fun recallCalculation(entity: CalculationEntity) {
        _uiState.update {
            it.copy(
                expression = entity.expression,
                cursorIndex = entity.expression.length,
                displayValue = entity.result,
                liveResultPreview = null,
                livePreviewError = null,
                livePreviewErrorDetail = null,
                isNewCalculation = true,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun recallSavedCalculation(entity: SavedCalculationEntity) {
        _uiState.update {
            it.copy(
                expression = entity.expression,
                cursorIndex = entity.expression.length,
                displayValue = entity.result,
                liveResultPreview = null,
                livePreviewError = null,
                livePreviewErrorDetail = null,
                isNewCalculation = true,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun clearHistory() {
        repository?.let { repo ->
            viewModelScope.launch {
                repo.clearHistory()
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        repository?.let { repo ->
            viewModelScope.launch {
                repo.deleteCalculation(id)
            }
        }
    }

    fun restoreHistoryItems(items: List<CalculationEntity>) {
        if (items.isEmpty()) return
        repository?.let { repo ->
            viewModelScope.launch {
                repo.restoreCalculations(items)
            }
        }
    }

    private fun getCurrentNumberSegment(expr: String): String {
        if (expr.isEmpty()) return "0"
        val trimmed = expr.trimEnd()
        val lastSpace = trimmed.lastIndexOf(' ')
        val lastToken = if (lastSpace != -1) trimmed.substring(lastSpace + 1) else trimmed
        return if (lastToken.isEmpty()) "0" else lastToken
    }

    private fun getNumberSegmentAroundCursor(expr: String, cursor: Int): String {
        if (expr.isEmpty()) return ""
        val clamped = cursor.coerceIn(0, expr.length)
        var start = clamped
        while (start > 0 && (expr[start - 1].isDigit() || expr[start - 1] == '.')) {
            start--
        }
        var end = clamped
        while (end < expr.length && (expr[end].isDigit() || expr[end] == '.')) {
            end++
        }
        return expr.substring(start, end)
    }

    private fun isLastCharOperator(expr: String): Boolean {
        val t = expr.trimEnd()
        return t.endsWith("+") || t.endsWith("-") || t.endsWith("×") || t.endsWith("÷") || t.endsWith("^")
    }

    private data class LiveEvaluation(
        val preview: String? = null,
        val error: String? = null,
        val errorDetail: String? = null
    )

    private fun computeLiveEvaluation(expr: String, angleUnit: AngleUnit): LiveEvaluation {
        val trimmed = expr.trim()
        if (trimmed.isEmpty()) return LiveEvaluation()

        val lastChar = trimmed.last()
        if (lastChar == '+' || lastChar == '-' || lastChar == '×' || lastChar == '÷' || lastChar == '^' || lastChar == '(') {
            return LiveEvaluation()
        }

        if (!CalculatorUiState.hasExpressionOperatorOrFunction(trimmed)) {
            return LiveEvaluation()
        }

        val res = MathEngine.evaluate(trimmed, angleUnit)
        return if (!res.isError) {
            LiveEvaluation(preview = res.formatted)
        } else if (
            res.formatted == "Undefined" ||
            res.formatted == "Domain error" ||
            res.errorMessage == "Result overflow"
        ) {
            LiveEvaluation(
                preview = null,
                error = res.formatted,
                errorDetail = res.errorMessage
            )
        } else {
            LiveEvaluation()
        }
    }

    companion object {
        private val NEG_PAREN_SUFFIX_REGEX = Regex("""\(-([^()]+)\)$""")
        private val SPACED_OPERATORS = listOf(" + ", " - ", " × ", " ÷ ")

        private val MULTI_CHAR_BACKSPACE_TOKENS = listOf(
            "asin(", "acos(", "atan(", "cbrt(", "sqrt(",
            "sin(", "cos(", "tan(", "log(", "10^(",
            "ln(", "e^(",
            "√("
        )
    }
}
