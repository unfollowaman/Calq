package com.example.ui.formula

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.UnitDimension
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaUnitSupport
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.PairedInputRow

@Composable
fun CoordinatePointInputCard(
    schema: FormulaInputSchema.CoordinatePoint,
    values: Map<String, String>,
    errorFieldId: String?,
    onValueChange: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = schema.symbol,
                style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primary
            )
            Text(
                text = schema.label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            schema.components.forEach { comp ->
                OutlinedTextField(
                    value = values[comp.variableId].orEmpty(),
                    onValueChange = { onValueChange(comp.variableId, it) },
                    label = { Text(comp.symbol, style = CalqMonoTypography.monoSmall) },
                    singleLine = true,
                    isError = errorFieldId == comp.variableId,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    textStyle = CalqMonoTypography.monoMedium,
                    shape = CalqShapes.default,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("formula_input_${comp.variableId}")
                )
            }
        }
    }
}

@Composable
fun NumberListInputCard(
    schema: FormulaInputSchema.NumberList,
    rows: List<String>,
    isError: Boolean,
    onRowChange: (Int, String) -> Unit,
    onAddRow: () -> Unit,
    onRemoveRow: (Int) -> Unit,
    onPasteBulk: (String) -> String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    var showPaste by remember(schema.variableId) { mutableStateOf(false) }
    var pasteText by remember(schema.variableId) { mutableStateOf("") }
    var pasteError by remember(schema.variableId) { mutableStateOf<String?>(null) }

    val validCount = remember(rows) {
        rows.count { FormulaMathHelpers.parseStrictNumber(it) != null }
    }

    Surface(
        shape = CalqShapes.md,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, if (isError) colors.error else colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = schema.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = "$validCount valid value(s) · min ${schema.minSize}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (validCount >= schema.minSize) colors.onSurfaceVariant else colors.primary,
                        modifier = Modifier.testTag("formula_list_count_${schema.variableId}")
                    )
                }
                TextButton(
                    onClick = {
                        showPaste = !showPaste
                        pasteError = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = CalqSpacing.touchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentPaste,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showPaste) "Hide paste" else "Paste list")
                }
            }

            if (showPaste) {
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = {
                        pasteText = it
                        pasteError = null
                    },
                    placeholder = { Text("e.g. 12, 15, 18, 21", style = CalqMonoTypography.monoSmall) },
                    isError = pasteError != null,
                    supportingText = pasteError?.let { msg -> { Text(msg) } },
                    maxLines = 4,
                    shape = CalqShapes.default,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("formula_bulk_paste_${schema.variableId}")
                )
                OutlinedButton(
                    onClick = {
                        val err = onPasteBulk(pasteText)
                        if (err == null) {
                            pasteText = ""
                            showPaste = false
                        } else {
                            pasteError = err
                        }
                    },
                    shape = CalqShapes.default,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                        .testTag("formula_bulk_apply_${schema.variableId}")
                ) {
                    Text("Apply values")
                }
            }

            rows.forEachIndexed { index, value ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${index + 1}",
                        style = CalqMonoTypography.monoSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.width(28.dp)
                    )
                    OutlinedTextField(
                        value = value,
                        onValueChange = { onRowChange(index, it) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        textStyle = CalqMonoTypography.monoMedium,
                        shape = CalqShapes.default,
                        colors = calqChassisTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("formula_list_item_${schema.variableId}_$index")
                    )
                    if (rows.size > 1) {
                        IconButton(
                            onClick = { onRemoveRow(index) },
                            modifier = Modifier.size(CalqSpacing.touchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove value ${index + 1}",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onAddRow,
                shape = CalqShapes.default,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                    .testTag("formula_list_add_${schema.variableId}")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add value")
            }
        }
    }
}

@Composable
fun PairedListInputCard(
    schema: FormulaInputSchema.PairedList,
    rows: List<PairedInputRow>,
    isError: Boolean,
    onRowChange: (Int, String, String) -> Unit,
    onAddRow: () -> Unit,
    onRemoveRow: (Int) -> Unit,
    onPasteBulk: (String) -> String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    var showPaste by remember(schema.variableId) { mutableStateOf(false) }
    var pasteText by remember(schema.variableId) { mutableStateOf("") }
    var pasteError by remember(schema.variableId) { mutableStateOf<String?>(null) }

    val validPairs = remember(rows) {
        rows.count {
            FormulaMathHelpers.parseStrictNumber(it.xText) != null &&
                FormulaMathHelpers.parseStrictNumber(it.yText) != null
        }
    }

    Surface(
        shape = CalqShapes.md,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, if (isError) colors.error else colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = schema.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = "$validPairs valid pair(s) · min ${schema.minSize}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (validPairs >= schema.minSize) colors.onSurfaceVariant else colors.primary,
                        modifier = Modifier.testTag("formula_paired_count_${schema.variableId}")
                    )
                }
                TextButton(
                    onClick = {
                        showPaste = !showPaste
                        pasteError = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = CalqSpacing.touchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentPaste,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showPaste) "Hide paste" else "Paste pairs")
                }
            }

            if (showPaste) {
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = {
                        pasteText = it
                        pasteError = null
                    },
                    placeholder = { Text("One pair per line:\n1, 2\n3, 4", style = CalqMonoTypography.monoSmall) },
                    isError = pasteError != null,
                    supportingText = pasteError?.let { msg -> { Text(msg) } },
                    maxLines = 5,
                    shape = CalqShapes.default,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("formula_paired_paste_${schema.variableId}")
                )
                OutlinedButton(
                    onClick = {
                        val err = onPasteBulk(pasteText)
                        if (err == null) {
                            pasteText = ""
                            showPaste = false
                        } else {
                            pasteError = err
                        }
                    },
                    shape = CalqShapes.default,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                ) {
                    Text("Apply pairs")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = schema.xLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = schema.yLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(CalqSpacing.touchTarget))
            }

            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = row.xText,
                        onValueChange = { onRowChange(index, it, row.yText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        textStyle = CalqMonoTypography.monoMedium,
                        shape = CalqShapes.default,
                        colors = calqChassisTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("formula_pair_x_${schema.variableId}_$index")
                    )
                    OutlinedTextField(
                        value = row.yText,
                        onValueChange = { onRowChange(index, row.xText, it) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        textStyle = CalqMonoTypography.monoMedium,
                        shape = CalqShapes.default,
                        colors = calqChassisTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("formula_pair_y_${schema.variableId}_$index")
                    )
                    if (rows.size > 1) {
                        IconButton(
                            onClick = { onRemoveRow(index) },
                            modifier = Modifier.size(CalqSpacing.touchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove pair ${index + 1}",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(CalqSpacing.touchTarget))
                    }
                }
            }

            schema.helperText?.let { helper ->
                Text(
                    text = helper,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onAddRow,
                shape = CalqShapes.default,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                    .testTag("formula_paired_add_${schema.variableId}")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add pair")
            }
        }
    }
}

@Composable
fun UnitSelectorChip(
    dimension: UnitDimension,
    selectedUnitId: String?,
    onSelectUnit: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val units = remember(dimension) { FormulaUnitSupport.unitsFor(dimension) }
    if (units.size <= 1) return

    val colors = LocalCalqColors.current
    var expanded by remember { mutableStateOf(false) }
    val selected = units.firstOrNull { it.id == selectedUnitId }
        ?: units.firstOrNull { it.id == FormulaUnitSupport.baseUnitId(dimension) }
        ?: units.first()

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = CalqShapes.default,
            color = colors.surfaceContainerLow,
            border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
            modifier = Modifier
                .defaultMinSize(minHeight = CalqSpacing.touchTarget, minWidth = CalqSpacing.touchTarget)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = selected.symbol,
                    style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Select unit",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${unit.symbol}  ·  ${unit.label}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onSelectUnit(unit.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
