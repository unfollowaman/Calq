package com.example.ui.formula

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.elasticOverscroll
import com.example.data.catalog.AngleUnit
import com.example.data.catalog.FormulaEntry
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.UnitDimension
import com.example.data.catalog.VariableDataType
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaUnitSupport
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import com.example.math.MathEngine
import com.example.ui.components.CalqChip
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.FormulaCalculatorState
import kotlinx.coroutines.delay

@Composable
fun ReferenceOnlyFormulaBanner(
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    Surface(
        shape = CalqShapes.md,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("formula_reference_only_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Reference Formula",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface
                )
                Text(
                    text = "Symbolic identity or mathematical definition — displayed for reference without numeric inputs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FormulaCalculatorPanel(
    formula: FormulaEntry,
    state: FormulaCalculatorState,
    onSelectMode: (String) -> Unit,
    onSelectAngleUnit: (AngleUnit) -> Unit,
    onScalarChange: (String, String) -> Unit,
    onInputUnitChange: (String, String) -> Unit,
    onOutputUnitChange: (String, String) -> Unit,
    onListRowChange: (String, Int, String) -> Unit,
    onListAddRow: (String) -> Unit,
    onListRemoveRow: (String, Int) -> Unit,
    onListPasteBulk: (String, String) -> String?,
    onPairedRowChange: (String, Int, String, String) -> Unit,
    onPairedAddRow: (String) -> Unit,
    onPairedRemoveRow: (String, Int) -> Unit,
    onPairedPasteBulk: (String, String) -> String?,
    onCalculate: () -> Unit,
    onClear: () -> Unit,
    onSendToCalculator: ((String) -> Unit)? = null,
    onSendToConverter: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val spec = state.spec ?: return
    val activeMode = state.activeMode ?: return
    val colors = LocalCalqColors.current
    val errorFieldId = (state.result as? FormulaCalculationResult.ValidationError)?.fieldId

    val readOnlyConstants = remember(formula.constants) {
        formula.constants.filter { !it.isUserEditable }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("formula_calculator_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Calculate,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "CALCULATE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
            if (activeMode.requiresAngleUnit) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AngleUnit.entries.forEach { unit ->
                        CalqChip(
                            label = unit.label,
                            selected = state.angleUnit == unit,
                            testTag = "formula_angle_${unit.name}",
                            onClick = { onSelectAngleUnit(unit) }
                        )
                    }
                }
            }
        }

        Surface(
            shape = CalqShapes.md,
            color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
            border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (spec.modes.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .elasticOverscroll(Orientation.Horizontal, maxStretch = 36.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spec.modes.forEach { mode ->
                            CalqChip(
                                label = mode.label,
                                selected = mode.modeId == activeMode.modeId,
                                testTag = "formula_mode_${mode.modeId}",
                                onClick = { onSelectMode(mode.modeId) }
                            )
                        }
                    }
                }

                // Dynamic typed input fields
                activeMode.inputs.forEach { input ->
                    when (input) {
                        is FormulaInputSchema.Scalar -> {
                            ScalarInputRow(
                                input = input,
                                value = state.scalarInputs[input.variableId].orEmpty(),
                                selectedUnitId = state.inputUnits[input.variableId],
                                supportsUnitConversion = spec.supportsUnitConversion,
                                angleUnit = state.angleUnit,
                                isError = errorFieldId == input.variableId,
                                onValueChange = { onScalarChange(input.variableId, it) },
                                onSelectUnit = { onInputUnitChange(input.variableId, it) }
                            )
                        }
                        is FormulaInputSchema.CoordinatePoint -> {
                            CoordinatePointInputCard(
                                schema = input,
                                values = state.scalarInputs,
                                errorFieldId = errorFieldId,
                                onValueChange = onScalarChange
                            )
                        }
                        is FormulaInputSchema.NumberList -> {
                            NumberListInputCard(
                                schema = input,
                                rows = state.listInputs[input.variableId].orEmpty(),
                                isError = errorFieldId == input.variableId,
                                onRowChange = { idx, v -> onListRowChange(input.variableId, idx, v) },
                                onAddRow = { onListAddRow(input.variableId) },
                                onRemoveRow = { idx -> onListRemoveRow(input.variableId, idx) },
                                onPasteBulk = { bulk -> onListPasteBulk(input.variableId, bulk) }
                            )
                        }
                        is FormulaInputSchema.PairedList -> {
                            PairedListInputCard(
                                schema = input,
                                rows = state.pairedInputs[input.variableId].orEmpty(),
                                isError = errorFieldId == input.variableId,
                                onRowChange = { idx, x, y -> onPairedRowChange(input.variableId, idx, x, y) },
                                onAddRow = { onPairedAddRow(input.variableId) },
                                onRemoveRow = { idx -> onPairedRemoveRow(input.variableId, idx) },
                                onPasteBulk = { bulk -> onPairedPasteBulk(input.variableId, bulk) }
                            )
                        }
                    }
                }

                // Read-only constants summary (e.g. G, e, π)
                if (readOnlyConstants.isNotEmpty()) {
                    Surface(
                        shape = CalqShapes.default,
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            readOnlyConstants.forEach { c ->
                                Text(
                                    text = "${c.symbol} = ${FormulaMathHelpers.formatDouble(c.value)}${c.unit?.let { " $it" } ?: ""} (constant)",
                                    style = CalqMonoTypography.monoSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Primary Calculate + Clear controls (>= 48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onCalculate,
                        shape = CalqShapes.default,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("formula_calculate_button")
                    ) {
                        Text(
                            text = "Calculate",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = onClear,
                        shape = CalqShapes.default,
                        border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("formula_clear_button")
                    ) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Typed Result / Error Display
                state.result?.let { result ->
                    FormulaResultSection(
                        formula = formula,
                        result = result,
                        supportsUnitConversion = spec.supportsUnitConversion,
                        outputUnits = state.outputUnits,
                        onSelectOutputUnit = onOutputUnitChange,
                        onSendToCalculator = onSendToCalculator,
                        onSendToConverter = onSendToConverter
                    )
                }
            }
        }
    }
}

@Composable
private fun ScalarInputRow(
    input: FormulaInputSchema.Scalar,
    value: String,
    selectedUnitId: String?,
    supportsUnitConversion: Boolean,
    angleUnit: AngleUnit,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onSelectUnit: (String) -> Unit
) {
    val colors = LocalCalqColors.current
    val unitSuffix = when {
        input.requiresAngleUnit -> angleUnit.symbol
        !supportsUnitConversion -> input.unitLabel
        else -> null
    }
    val hasUnitMenu = supportsUnitConversion &&
        !input.requiresAngleUnit &&
        input.dimension != UnitDimension.NONE &&
        FormulaUnitSupport.unitsFor(input.dimension).size > 1

    val keyboardType = when (input.type) {
        VariableDataType.POSITIVE_INTEGER,
        VariableDataType.NON_NEGATIVE_INTEGER -> KeyboardType.Number
        VariableDataType.POSITIVE_REAL,
        VariableDataType.NON_NEGATIVE_REAL,
        VariableDataType.PROBABILITY -> KeyboardType.Decimal
        VariableDataType.INTEGER,
        VariableDataType.REAL,
        VariableDataType.ANGLE,
        VariableDataType.FUNCTION,
        VariableDataType.COORDINATE_POINT,
        VariableDataType.EXPRESSION,
        VariableDataType.NUMBER_LIST,
        VariableDataType.PAIRED_NUMBER_LIST,
        VariableDataType.COMPLEX -> KeyboardType.Text
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = {
                    Text(
                        text = "${input.symbol} · ${input.label}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )
                },
                suffix = unitSuffix?.let { s -> { Text(s, style = CalqMonoTypography.monoSmall) } },
                singleLine = true,
                isError = isError,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                textStyle = CalqMonoTypography.monoMedium,
                shape = CalqShapes.default,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("formula_input_${input.variableId}")
            )
            if (hasUnitMenu) {
                UnitSelectorChip(
                    dimension = input.dimension,
                    selectedUnitId = selectedUnitId,
                    onSelectUnit = onSelectUnit,
                    testTag = "formula_unit_${input.variableId}"
                )
            }
        }
        input.helperText?.let { helper ->
            Text(
                text = helper,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
private fun FormulaResultSection(
    formula: FormulaEntry,
    result: FormulaCalculationResult,
    supportsUnitConversion: Boolean,
    outputUnits: Map<String, String>,
    onSelectOutputUnit: (String, String) -> Unit,
    onSendToCalculator: ((String) -> Unit)? = null,
    onSendToConverter: ((String) -> Unit)? = null
) {
    val colors = LocalCalqColors.current
    val clipboard = LocalClipboardManager.current
    var copied by remember(result) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    when (result) {
        is FormulaCalculationResult.Success -> {
            val varDimMap = remember(formula.variables) {
                formula.variables.associate { it.id to it.dimension }
            }
            Surface(
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("formula_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RESULT",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary
                        )
                        IconButton(
                            onClick = {
                                val text = result.outputs.joinToString("\n") { item ->
                                    "${item.symbol} = ${item.value.toDisplayString()}${item.unit?.let { " $it" } ?: ""}"
                                }
                                clipboard.setText(AnnotatedString(text))
                                copied = true
                            },
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("formula_copy_result_button")
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                contentDescription = "Copy result",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    result.outputs.forEachIndexed { idx, item ->
                        OutputItemRow(
                            item = item,
                            dimension = varDimMap[item.variableId] ?: UnitDimension.NONE,
                            supportsUnitConversion = supportsUnitConversion,
                            selectedUnitId = outputUnits[item.variableId],
                            onSelectUnit = { onSelectOutputUnit(item.variableId, it) }
                        )
                        if (idx < result.outputs.lastIndex) {
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                        }
                    }

                    result.warnings.forEach { warning ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = warning,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    val primaryNumericRaw = remember(result) {
                        when (val value = result.primaryOutput.value) {
                            is SolverValue.Scalar -> if (value.value.isFinite()) {
                                MathEngine.formatDisplayNumber(MathEngine.cleanupDouble(value.value))
                            } else {
                                null
                            }
                            is SolverValue.ExactInteger -> value.value.toString().takeIf { it.length <= 24 }
                                ?: value.approxDouble?.takeIf { it.isFinite() }?.let { MathEngine.formatDisplayNumber(it) }
                            else -> null
                        }
                    }

                    if (primaryNumericRaw != null && (onSendToCalculator != null || onSendToConverter != null)) {
                        HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onSendToCalculator != null) {
                                OutlinedButton(
                                    onClick = { onSendToCalculator(primaryNumericRaw) },
                                    shape = CalqShapes.default,
                                    border = BorderStroke(CalqSpacing.divider, colors.primary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                        .testTag("formula_send_to_calc_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Calculate,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Use in Calc",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (onSendToConverter != null) {
                                OutlinedButton(
                                    onClick = { onSendToConverter(primaryNumericRaw) },
                                    shape = CalqShapes.default,
                                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                        .testTag("formula_send_to_converter_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Convert",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        is FormulaCalculationResult.ValidationError -> ErrorBanner(
            title = "Check Input",
            message = result.message,
            testTag = "formula_error_banner"
        )
        is FormulaCalculationResult.DomainError -> ErrorBanner(
            title = "Outside Valid Domain",
            message = result.message,
            testTag = "formula_error_banner"
        )
        is FormulaCalculationResult.OverflowError -> ErrorBanner(
            title = "Numeric Range Exceeded",
            message = result.message,
            testTag = "formula_error_banner"
        )
        is FormulaCalculationResult.UnsupportedError -> ErrorBanner(
            title = "Not Available",
            message = result.message,
            testTag = "formula_error_banner"
        )
        is FormulaCalculationResult.ImplementationError -> ErrorBanner(
            title = "Calculation Error",
            message = result.message,
            testTag = "formula_error_banner"
        )
    }
}

@Composable
private fun OutputItemRow(
    item: OutputItem,
    dimension: UnitDimension,
    supportsUnitConversion: Boolean,
    selectedUnitId: String?,
    onSelectUnit: (String) -> Unit
) {
    val colors = LocalCalqColors.current
    val hasUnitMenu = supportsUnitConversion &&
        dimension != UnitDimension.NONE &&
        FormulaUnitSupport.unitsFor(dimension).size > 1

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${item.label} (${item.symbol})",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = buildString {
                    append(item.value.toDisplayString())
                    if (!item.unit.isNullOrBlank()) append(" ${item.unit}")
                },
                style = CalqMonoTypography.monoLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                modifier = Modifier.testTag("formula_output_${item.variableId}")
            )
            item.note?.let { note ->
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        if (hasUnitMenu) {
            Spacer(modifier = Modifier.width(8.dp))
            UnitSelectorChip(
                dimension = dimension,
                selectedUnitId = selectedUnitId,
                onSelectUnit = onSelectUnit,
                testTag = "formula_output_unit_${item.variableId}"
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    title: String,
    message: String,
    testTag: String
) {
    val colors = LocalCalqColors.current
    Surface(
        shape = CalqShapes.default,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, colors.error),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = colors.error,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.error
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface
                )
            }
        }
    }
}
