package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.math.ConversionCategory
import com.example.math.ConversionResult
import com.example.math.ConversionUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.UnitConverterEngine
import com.example.ui.components.CalqChip
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqScreenTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.UnitConverterViewModel
import java.math.BigDecimal

@Composable
fun UnitConverterScreen(
    viewModel: UnitConverterViewModel,
    numberFormat: NumberFormatStyle,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val inputFocusRequester = remember { FocusRequester() }
    var inputFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = uiState.inputText,
                selection = TextRange(uiState.inputText.length)
            )
        )
    }

    // Keep TextFieldValue text synchronized with ViewModel state without clobbering explicit cursor placement
    if (inputFieldValue.text != uiState.inputText) {
        val clampedCursor = inputFieldValue.selection.end.coerceIn(0, uiState.inputText.length)
        inputFieldValue = TextFieldValue(
            text = uiState.inputText,
            selection = TextRange(clampedCursor)
        )
    }

    var lastHandledErrorEventId by rememberSaveable { mutableLongStateOf(uiState.errorEventId) }
    var lastErrorMessage by remember { mutableStateOf(uiState.errorMessage.orEmpty()) }
    if (uiState.errorMessage != null) {
        lastErrorMessage = uiState.errorMessage!!
    }

    LaunchedEffect(uiState.errorEventId) {
        if (uiState.errorEventId > lastHandledErrorEventId) {
            lastHandledErrorEventId = uiState.errorEventId
            tactile?.performHaptic(view, HapticType.REJECT)
        }
    }

    var swapCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else swapCount * 180f,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 0 else 200,
            easing = FastOutSlowInEasing
        ),
        label = "converterSwapRotation"
    )
    val sourceBorderColor by animateColorAsState(
        targetValue = if (uiState.errorMessage != null) colors.error else colors.outlineVariant,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.exitDurationMs),
        label = "converterSourceBorder"
    )

    val formattedOutput = remember(uiState.outputRaw, numberFormat) {
        if (uiState.outputRaw.isEmpty()) "—"
        else NumberFormatter.formatRawString(uiState.outputRaw, numberFormat)
    }

    val referenceFactorText = remember(uiState.sourceUnit, uiState.targetUnit, numberFormat) {
        if (uiState.selectedCategory == ConversionCategory.TEMPERATURE) {
            val zeroCheck = UnitConverterEngine.convert(BigDecimal.ZERO, uiState.sourceUnit, uiState.targetUnit)
            val oneCheck = UnitConverterEngine.convert(BigDecimal.ONE, uiState.sourceUnit, uiState.targetUnit)
            when {
                zeroCheck is ConversionResult.Success && uiState.sourceUnit.id != "k" ->
                    "0 ${uiState.sourceUnit.symbol} = ${NumberFormatter.formatRawString(zeroCheck.rawCanonical, numberFormat)} ${uiState.targetUnit.symbol}"
                oneCheck is ConversionResult.Success ->
                    "1 ${uiState.sourceUnit.symbol} = ${NumberFormatter.formatRawString(oneCheck.rawCanonical, numberFormat)} ${uiState.targetUnit.symbol}"
                else -> "Exact thermodynamic conversion"
            }
        } else {
            when (val res = UnitConverterEngine.convert(BigDecimal.ONE, uiState.sourceUnit, uiState.targetUnit)) {
                is ConversionResult.Success ->
                    "1 ${uiState.sourceUnit.symbol} = ${NumberFormatter.formatRawString(res.rawCanonical, numberFormat)} ${uiState.targetUnit.symbol}"
                else -> "—"
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("unit_converter_screen")
    ) {
        CalqSectionTopBar(
            title = "Conversions",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        // Category selector chips (all 7 categories, horizontal scroll, >= 48dp touch targets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = CalqSpacing.pageMargin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConversionCategory.entries.forEach { category ->
                CalqChip(
                    label = category.displayName,
                    selected = uiState.selectedCategory == category,
                    onClick = { viewModel.selectCategory(category) },
                    testTag = "converter_category_${category.name}"
                )
            }
        }

        HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(CalqSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Source Input Card (Stitch surfaceContainerLow, 12dp, 1dp outlineVariant)
            item {
                Surface(
                    shape = CalqShapes.md,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, sourceBorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "From",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant
                            )
                            UnitDropdownSelector(
                                selectedUnit = uiState.sourceUnit,
                                units = uiState.availableUnits,
                                onSelect = { viewModel.selectSourceUnit(it) },
                                testTag = "converter_source_unit_dropdown"
                            )
                        }

                        OutlinedTextField(
                            value = inputFieldValue,
                            onValueChange = { updated ->
                                val normalized = updated.text.trim().replace('−', '-')
                                val clampedStart = updated.selection.start.coerceIn(0, normalized.length)
                                val clampedEnd = updated.selection.end.coerceIn(0, normalized.length)
                                inputFieldValue = updated.copy(
                                    text = normalized,
                                    selection = TextRange(clampedStart, clampedEnd)
                                )
                                viewModel.onInputChanged(normalized)
                            },
                            placeholder = {
                                Text(
                                    text = "Enter value",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.onSurfaceVariant
                                )
                            },
                            singleLine = true,
                            isError = uiState.errorMessage != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            textStyle = MaterialTheme.typography.headlineLarge.copy(
                                color = colors.onSurface,
                                fontFeatureSettings = "tnum"
                            ),
                            shape = CalqShapes.default,
                            colors = calqScreenTextFieldColors(),
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (uiState.selectedCategory == ConversionCategory.TEMPERATURE) {
                                        TextButton(
                                            onClick = {
                                                val previous = inputFieldValue
                                                viewModel.toggleSign()
                                                val nextText = viewModel.uiState.value.inputText
                                                inputFieldValue = computeSignToggleTextFieldValue(
                                                    previous = previous,
                                                    nextText = nextText
                                                )
                                                tactile?.performHaptic(view, HapticType.TICK)
                                                try {
                                                    inputFocusRequester.requestFocus()
                                                } catch (_: Exception) {
                                                    // Focus requester not yet attached
                                                }
                                            },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                                                .testTag("converter_toggle_sign_button")
                                        ) {
                                            Text(
                                                text = "+/−",
                                                style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = colors.secondary
                                            )
                                        }
                                    }
                                    if (uiState.inputText.isNotEmpty()) {
                                        TextButton(
                                            onClick = {
                                                viewModel.clearInput()
                                                inputFieldValue = TextFieldValue(text = "", selection = TextRange(0))
                                            },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                                                .testTag("converter_clear_button")
                                        ) {
                                            Text(
                                                text = "CLR",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.primary
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(inputFocusRequester)
                                .testTag("converter_input_field")
                        )

                        AnimatedVisibility(
                            visible = uiState.errorMessage != null,
                            enter = if (reducedMotion) EnterTransition.None
                            else expandVertically(tween(180)) + fadeIn(tween(180)),
                            exit = if (reducedMotion) ExitTransition.None
                            else shrinkVertically(tween(140)) + fadeOut(tween(140))
                        ) {
                            Surface(
                                shape = CalqShapes.default,
                                color = colors.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { liveRegion = LiveRegionMode.Polite }
                                    .testTag("converter_error_text")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        tint = colors.onErrorContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = lastErrorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Centered Circular Stitch Swap Button (48dp touch target)
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = {
                            swapCount += 1
                            tactile?.performHaptic(view, HapticType.TOGGLE)
                            viewModel.swapUnits()
                        },
                        shape = CalqShapes.full,
                        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
                        border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("converter_swap_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Swap Source and Target Units",
                                tint = colors.onSurface,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { rotationZ = swapRotation }
                            )
                        }
                    }
                }
            }

            // Destination Output Card (Stitch surfaceContainerLowest, 12dp, 1dp gridBorder/outlineVariant)
            item {
                val hasValidResult = uiState.outputRaw.isNotEmpty()
                Surface(
                    shape = CalqShapes.md,
                    color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "To",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant
                            )
                            UnitDropdownSelector(
                                selectedUnit = uiState.targetUnit,
                                units = uiState.availableUnits,
                                onSelect = { viewModel.selectTargetUnit(it) },
                                testTag = "converter_target_unit_dropdown"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (hasValidResult) "$formattedOutput ${uiState.targetUnit.symbol}" else "—",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (hasValidResult) colors.onSurface else colors.onSurfaceVariant,
                                modifier = Modifier.testTag("converter_output_text")
                            )
                            Text(
                                text = when {
                                    hasValidResult -> "${uiState.inputText} ${uiState.sourceUnit.name} = $formattedOutput ${uiState.targetUnit.name}"
                                    uiState.errorMessage != null -> "Adjust the input value to convert"
                                    else -> "Enter a numeric value above to convert"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.testTag("converter_summary_text")
                            )
                        }
                    }
                }
            }

            // Stitch Conversion Factor Reference Footer
            item {
                Surface(
                    shape = CalqShapes.default,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Conversion factor",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = referenceFactorText,
                            style = CalqMonoTypography.monoSmall,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("converter_factor_text")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitDropdownSelector(
    selectedUnit: ConversionUnit,
    units: List<ConversionUnit>,
    onSelect: (ConversionUnit) -> Unit,
    testTag: String
) {
    val colors = LocalCalqColors.current
    val reducedMotion = rememberReducedMotion()
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(
                durationMillis = CalqMotion.dropdownChevronDurationMs,
                easing = FastOutSlowInEasing
            )
        },
        label = "unitDropdownChevronRotation"
    )

    Box {
        Surface(
            onClick = { expanded = true },
            shape = CalqShapes.default,
            color = if (colors.isDark) colors.surfaceContainer else colors.surfaceContainerLowest,
            border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
            modifier = Modifier
                .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${selectedUnit.name} (${selectedUnit.symbol})",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select unit",
                    tint = colors.onSurface,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest)
                .border(CalqSpacing.divider, colors.outlineVariant, CalqShapes.default)
        ) {
            units.forEach { unit ->
                val isCurrent = unit.id == selectedUnit.id
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${unit.name} (${unit.symbol})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isCurrent) colors.primary else colors.onSurface
                        )
                    },
                    onClick = {
                        onSelect(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Computes deterministic cursor placement after tapping the Temperature +/− toggle:
 * - When inserting a leading minus sign (`"" -> "-"`, `"25" -> "-25"`), immediately positions
 *   the cursor right after the minus sign (`TextRange(1)`, e.g. `-|` or `-|25`) so digits can
 *   be typed immediately without ever landing before the sign.
 * - When removing a leading minus sign (`"-" -> ""`, `"-25" -> "25"`), shifts cursor cleanly
 *   back within bounds (`(prevEnd - 1).coerceIn(0, nextText.length)`).
 */
internal fun computeSignToggleTextFieldValue(
    previous: TextFieldValue,
    nextText: String
): TextFieldValue {
    val addedMinus = nextText.startsWith("-") && !previous.text.startsWith("-")
    val removedMinus = !nextText.startsWith("-") && previous.text.startsWith("-")
    val cursorIndex = when {
        addedMinus -> 1.coerceAtMost(nextText.length)
        removedMinus -> (previous.selection.end - 1).coerceIn(0, nextText.length)
        else -> nextText.length
    }
    return TextFieldValue(
        text = nextText,
        selection = TextRange(cursorIndex)
    )
}
