package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.math.ConversionCategory
import com.example.math.ConversionResult
import com.example.math.ConversionUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.UnitConverterEngine
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.UnitConverterKeypad
import com.example.ui.components.appendConverterDecimal
import com.example.ui.components.appendConverterDigit
import com.example.ui.components.appendConverterDoubleZero
import com.example.ui.components.dropLastConverterChar
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.UnitConverterUiState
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
    var isInputFocused by remember { mutableStateOf(true) }

    var lastHandledErrorEventId by rememberSaveable { mutableLongStateOf(uiState.errorEventId) }
    var lastErrorMessage by remember { mutableStateOf(uiState.errorMessage.orEmpty()) }
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            lastErrorMessage = uiState.errorMessage!!
        }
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

    val handleDigit: (String) -> Unit = { digit ->
        viewModel.onInputChanged(appendConverterDigit(viewModel.uiState.value.inputText, digit))
    }
    val handleDoubleZero: () -> Unit = {
        viewModel.onInputChanged(appendConverterDoubleZero(viewModel.uiState.value.inputText))
    }
    val handleDecimal: () -> Unit = {
        viewModel.onInputChanged(appendConverterDecimal(viewModel.uiState.value.inputText))
    }
    val handleBackspace: () -> Unit = {
        viewModel.onInputChanged(dropLastConverterChar(viewModel.uiState.value.inputText))
    }
    val handleClear: () -> Unit = {
        viewModel.clearInput()
    }
    val handleToggleSign: () -> Unit = {
        viewModel.toggleSign()
        tactile?.performHaptic(view, HapticType.TICK)
        try {
            inputFocusRequester.requestFocus()
        } catch (_: Exception) {
            // Focus requester not yet attached
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("unit_converter_screen")
    ) {
        CalqSectionTopBar(
            title = uiState.selectedCategory.displayName,
            subtitle = "Unit Converter",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp
            val isCompactHeight = maxHeight < 680.dp

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = CalqSpacing.pageMargin, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                    ) {
                        ConverterCardsContent(
                            uiState = uiState,
                            formattedOutput = formattedOutput,
                            referenceFactorText = referenceFactorText,
                            lastErrorMessage = lastErrorMessage,
                            sourceBorderColor = sourceBorderColor,
                            swapRotation = swapRotation,
                            isInputFocused = isInputFocused,
                            reducedMotion = reducedMotion,
                            compact = true,
                            inputFocusRequester = inputFocusRequester,
                            onInputFocusChanged = { isInputFocused = it },
                            onSelectSourceUnit = viewModel::selectSourceUnit,
                            onSelectTargetUnit = viewModel::selectTargetUnit,
                            onToggleSign = handleToggleSign,
                            onSwapUnits = {
                                swapCount += 1
                                tactile?.performHaptic(view, HapticType.TOGGLE)
                                viewModel.swapUnits()
                            }
                        )
                    }

                    UnitConverterKeypad(
                        onDigit = handleDigit,
                        onDoubleZero = handleDoubleZero,
                        onDecimal = handleDecimal,
                        onBackspace = handleBackspace,
                        onClear = handleClear,
                        rowHeight = 50.dp,
                        fillHeight = true,
                        keySpacing = 6.dp,
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                    )
                }
            } else {
                val keypadRowHeight = when {
                    maxHeight < 600.dp -> 48.dp
                    maxHeight < 680.dp -> 52.dp
                    maxHeight < 760.dp -> 58.dp
                    else -> 64.dp
                }
                val keypadSpacing = if (isCompactHeight) 6.dp else 8.dp
                val sectionPadV = if (isCompactHeight) 10.dp else 12.dp

                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .padding(horizontal = CalqSpacing.pageMargin),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(top = sectionPadV, bottom = if (isCompactHeight) 8.dp else 12.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
                    ) {
                        ConverterCardsContent(
                            uiState = uiState,
                            formattedOutput = formattedOutput,
                            referenceFactorText = referenceFactorText,
                            lastErrorMessage = lastErrorMessage,
                            sourceBorderColor = sourceBorderColor,
                            swapRotation = swapRotation,
                            isInputFocused = isInputFocused,
                            reducedMotion = reducedMotion,
                            compact = isCompactHeight,
                            inputFocusRequester = inputFocusRequester,
                            onInputFocusChanged = { isInputFocused = it },
                            onSelectSourceUnit = viewModel::selectSourceUnit,
                            onSelectTargetUnit = viewModel::selectTargetUnit,
                            onToggleSign = handleToggleSign,
                            onSwapUnits = {
                                swapCount += 1
                                tactile?.performHaptic(view, HapticType.TOGGLE)
                                viewModel.swapUnits()
                            }
                        )
                    }

                    UnitConverterKeypad(
                        onDigit = handleDigit,
                        onDoubleZero = handleDoubleZero,
                        onDecimal = handleDecimal,
                        onBackspace = handleBackspace,
                        onClear = handleClear,
                        rowHeight = keypadRowHeight,
                        fillHeight = false,
                        keySpacing = keypadSpacing,
                        modifier = Modifier.padding(bottom = if (isCompactHeight) 8.dp else 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterCardsContent(
    uiState: UnitConverterUiState,
    formattedOutput: String,
    referenceFactorText: String,
    lastErrorMessage: String,
    sourceBorderColor: androidx.compose.ui.graphics.Color,
    swapRotation: Float,
    isInputFocused: Boolean,
    reducedMotion: Boolean,
    compact: Boolean,
    inputFocusRequester: FocusRequester,
    onInputFocusChanged: (Boolean) -> Unit,
    onSelectSourceUnit: (ConversionUnit) -> Unit,
    onSelectTargetUnit: (ConversionUnit) -> Unit,
    onToggleSign: () -> Unit,
    onSwapUnits: () -> Unit
) {
    val colors = LocalCalqColors.current
    val cardPadding = if (compact) 12.dp else 16.dp
    val cardGap = if (compact) 8.dp else 10.dp
    val inputHeight = if (compact) 54.dp else 62.dp
    val hasValidResult = uiState.outputRaw.isNotEmpty()

    // Source Input Card (Stitch surfaceContainerLow, 12dp, 1dp outlineVariant)
    Surface(
        shape = CalqShapes.md,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, sourceBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(cardGap)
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
                    onSelect = onSelectSourceUnit,
                    testTag = "converter_source_unit_dropdown"
                )
            }

            ConverterNoImeInputBox(
                value = uiState.inputText,
                sourceUnitName = uiState.sourceUnit.name,
                hasError = uiState.errorMessage != null,
                isFocused = isInputFocused,
                reducedMotion = reducedMotion,
                showSignToggle = uiState.selectedCategory == ConversionCategory.TEMPERATURE,
                compact = compact,
                focusRequester = inputFocusRequester,
                onFocusChanged = onInputFocusChanged,
                onToggleSign = onToggleSign,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = inputHeight)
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

    // Centered Circular Stitch Swap Button (48dp touch target)
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onSwapUnits,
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

    // Destination Output Card (Stitch surfaceContainerLowest, 12dp, 1dp gridBorder)
    Surface(
        shape = CalqShapes.md,
        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(cardPadding),
            verticalArrangement = Arrangement.spacedBy(cardGap)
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
                    onSelect = onSelectTargetUnit,
                    testTag = "converter_target_unit_dropdown"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val outputFontSize = when {
                    compact && formattedOutput.length > 12 -> 22.sp
                    compact -> 26.sp
                    formattedOutput.length > 14 -> 24.sp
                    formattedOutput.length > 10 -> 28.sp
                    else -> 32.sp
                }
                Text(
                    text = if (hasValidResult) "$formattedOutput ${uiState.targetUnit.symbol}" else "—",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = outputFontSize,
                        lineHeight = (outputFontSize.value + 6f).sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (hasValidResult) colors.onSurface else colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("converter_output_text")
                )
                Text(
                    text = when {
                        hasValidResult -> "${uiState.inputText} ${uiState.sourceUnit.name} = $formattedOutput ${uiState.targetUnit.name}"
                        uiState.errorMessage != null -> "Adjust the input value to convert"
                        else -> "Use the keypad below to enter a value"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("converter_summary_text")
                )
            }
        }
    }

    // Stitch Conversion Factor Reference Footer
    Surface(
        shape = CalqShapes.default,
        color = colors.surfaceContainerLow,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 10.dp),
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

/**
 * Custom non-IME numeric display box for the Unit Converter.
 * Never binds to Android's TextInputService so tapping it never opens the system keyboard,
 * while preserving focus state, subtle caret indication, horizontal scrolling, and accessibility.
 */
@Composable
private fun ConverterNoImeInputBox(
    value: String,
    sourceUnitName: String,
    hasError: Boolean,
    isFocused: Boolean,
    reducedMotion: Boolean,
    showSignToggle: Boolean,
    compact: Boolean,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit,
    onToggleSign: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val scrollState = rememberScrollState()
    val containerColor = if (hasError) {
        colors.errorContainer.copy(alpha = 0.25f)
    } else if (colors.isDark) {
        colors.surfaceContainer
    } else {
        colors.surfaceContainerLowest
    }
    val borderColor = when {
        hasError -> colors.error
        isFocused -> colors.primary
        else -> colors.outlineVariant
    }

    LaunchedEffect(value) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    val caretAlpha = if (reducedMotion || !isFocused) {
        if (isFocused) 1f else 0f
    } else {
        val transition = rememberInfiniteTransition(label = "converterCaretBlink")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 530, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "converterCaretAlpha"
        ).value
    }

    val textStyle = MaterialTheme.typography.headlineLarge.copy(
        fontSize = if (compact) 24.sp else 28.sp,
        lineHeight = if (compact) 28.sp else 34.sp,
        color = colors.onSurface,
        fontFeatureSettings = "tnum"
    )

    Row(
        modifier = modifier
            .clip(CalqShapes.default)
            .background(containerColor)
            .border(width = 1.5.dp, color = borderColor, shape = CalqShapes.default)
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                try {
                    focusRequester.requestFocus()
                } catch (_: Exception) {
                    // Focus requester not yet attached
                }
            }
            .padding(start = 14.dp, end = if (showSignToggle) 4.dp else 14.dp, top = 8.dp, bottom = 8.dp)
            .semantics {
                contentDescription = "Input value ${value.ifEmpty { "empty" }} $sourceUnitName. Use the numeric keypad below."
            }
            .testTag("converter_input_field"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (value.isEmpty()) {
                if (isFocused) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(if (compact) 24.dp else 28.dp)
                            .alpha(caretAlpha)
                            .background(colors.primary)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = "Enter value",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = if (compact) 20.sp else 22.sp
                    ),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            } else {
                Text(
                    text = value,
                    style = textStyle,
                    maxLines = 1,
                    softWrap = false
                )
                if (isFocused) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(if (compact) 24.dp else 28.dp)
                            .alpha(caretAlpha)
                            .background(colors.primary)
                    )
                }
            }
        }

        if (showSignToggle) {
            TextButton(
                onClick = onToggleSign,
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
