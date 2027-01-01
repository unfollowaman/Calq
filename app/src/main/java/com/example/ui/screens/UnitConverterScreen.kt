package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.math.ConversionCategory
import com.example.math.ConversionResult
import com.example.math.ConversionUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.UnitConverterEngine
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.LocalIsDrawerOpen
import com.example.ui.components.UnitConverterKeypad
import com.example.ui.components.elasticOverscroll
import com.example.ui.components.deleteConverterCharBefore
import com.example.ui.components.insertConverterDecimalAt
import com.example.ui.components.insertConverterDigitAt
import com.example.ui.components.insertConverterDoubleZeroAt
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.UnitConverterUiState
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.delay
import java.math.BigDecimal

@Composable
fun UnitConverterScreen(
    viewModel: UnitConverterViewModel,
    numberFormat: NumberFormatStyle,
    onOpenMenu: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    onSendToCalculator: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val clipboard = LocalClipboardManager.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val inputFocusRequester = remember { FocusRequester() }
    var isInputFocused by remember { mutableStateOf(true) }

    var cursorIndex by rememberSaveable { mutableIntStateOf(uiState.inputText.length) }
    var lastKeypadExpectedText by remember { mutableStateOf(uiState.inputText) }
    LaunchedEffect(uiState.inputText) {
        cursorIndex = if (uiState.inputText != lastKeypadExpectedText) {
            lastKeypadExpectedText = uiState.inputText
            uiState.inputText.length
        } else {
            cursorIndex.coerceIn(0, uiState.inputText.length)
        }
    }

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
        val (next, nextCursor) = insertConverterDigitAt(viewModel.uiState.value.inputText, cursorIndex, digit)
        lastKeypadExpectedText = next
        cursorIndex = nextCursor
        viewModel.onInputChanged(next)
    }
    val handleDoubleZero: () -> Unit = {
        val (next, nextCursor) = insertConverterDoubleZeroAt(viewModel.uiState.value.inputText, cursorIndex)
        lastKeypadExpectedText = next
        cursorIndex = nextCursor
        viewModel.onInputChanged(next)
    }
    val handleDecimal: () -> Unit = {
        val (next, nextCursor) = insertConverterDecimalAt(viewModel.uiState.value.inputText, cursorIndex)
        lastKeypadExpectedText = next
        cursorIndex = nextCursor
        viewModel.onInputChanged(next)
    }
    val handleBackspace: () -> Unit = {
        val (next, nextCursor) = deleteConverterCharBefore(viewModel.uiState.value.inputText, cursorIndex)
        lastKeypadExpectedText = next
        cursorIndex = nextCursor
        viewModel.onInputChanged(next)
    }
    val handleClear: () -> Unit = {
        lastKeypadExpectedText = ""
        cursorIndex = 0
        viewModel.clearInput()
    }
    val handleToggleSign: () -> Unit = {
        val prev = viewModel.uiState.value.inputText
        viewModel.toggleSign()
        val next = viewModel.uiState.value.inputText
        lastKeypadExpectedText = next
        cursorIndex = computeConverterSignToggleCursor(prev, cursorIndex, next)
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
                            .elasticOverscroll(Orientation.Vertical)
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
                            cursorIndex = cursorIndex,
                            reducedMotion = reducedMotion,
                            compact = true,
                            inputFocusRequester = inputFocusRequester,
                            onInputFocusChanged = { isInputFocused = it },
                            onCursorChange = { cursorIndex = it },
                            onCopyOutput = {
                                if (uiState.outputRaw.isNotEmpty()) {
                                    clipboard.setText(AnnotatedString(formattedOutput))
                                    tactile?.performHaptic(view, HapticType.CONFIRM)
                                }
                            },
                            onSendToCalculator = if (onSendToCalculator != null) {
                                {
                                    if (uiState.outputRaw.isNotEmpty()) {
                                        tactile?.performHaptic(view, HapticType.TICK)
                                        onSendToCalculator(uiState.outputRaw)
                                    }
                                }
                            } else {
                                null
                            },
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
                            .elasticOverscroll(Orientation.Vertical)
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
                            cursorIndex = cursorIndex,
                            reducedMotion = reducedMotion,
                            compact = isCompactHeight,
                            inputFocusRequester = inputFocusRequester,
                            onInputFocusChanged = { isInputFocused = it },
                            onCursorChange = { cursorIndex = it },
                            onCopyOutput = {
                                if (uiState.outputRaw.isNotEmpty()) {
                                    clipboard.setText(AnnotatedString(formattedOutput))
                                    tactile?.performHaptic(view, HapticType.CONFIRM)
                                }
                            },
                            onSendToCalculator = if (onSendToCalculator != null) {
                                {
                                    if (uiState.outputRaw.isNotEmpty()) {
                                        tactile?.performHaptic(view, HapticType.TICK)
                                        onSendToCalculator(uiState.outputRaw)
                                    }
                                }
                            } else {
                                null
                            },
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
    cursorIndex: Int,
    reducedMotion: Boolean,
    compact: Boolean,
    inputFocusRequester: FocusRequester,
    onInputFocusChanged: (Boolean) -> Unit,
    onCursorChange: (Int) -> Unit,
    onCopyOutput: () -> Unit,
    onSendToCalculator: (() -> Unit)? = null,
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
    var outputCopied by remember(uiState.outputRaw, uiState.targetUnit) { mutableStateOf(false) }

    LaunchedEffect(outputCopied) {
        if (outputCopied) {
            delay(1500)
            outputCopied = false
        }
    }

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
                cursorIndex = cursorIndex,
                reducedMotion = reducedMotion,
                showSignToggle = uiState.selectedCategory == ConversionCategory.TEMPERATURE,
                compact = compact,
                focusRequester = inputFocusRequester,
                onFocusChanged = onInputFocusChanged,
                onCursorChange = onCursorChange,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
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
                            outputCopied -> "Copied to clipboard"
                            hasValidResult -> "${uiState.inputText} ${uiState.sourceUnit.name} = $formattedOutput ${uiState.targetUnit.name}"
                            uiState.errorMessage != null -> "Adjust the input value to convert"
                            else -> "Use the keypad below to enter a value"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (outputCopied) colors.primary else colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("converter_summary_text")
                    )
                }

                if (onSendToCalculator != null) {
                    IconButton(
                        onClick = onSendToCalculator,
                        enabled = hasValidResult,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("converter_send_to_calc_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = "Use result in Calculator",
                            tint = if (hasValidResult) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        onCopyOutput()
                        outputCopied = true
                    },
                    enabled = hasValidResult,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("converter_copy_output_button")
                ) {
                    Icon(
                        imageVector = if (outputCopied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy converted result",
                        tint = when {
                            outputCopied -> colors.primary
                            hasValidResult -> colors.onSurfaceVariant
                            else -> colors.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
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
    cursorIndex: Int,
    reducedMotion: Boolean,
    showSignToggle: Boolean,
    compact: Boolean,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit,
    onCursorChange: (Int) -> Unit,
    onToggleSign: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val scrollState = rememberScrollState()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val clampedCursor = cursorIndex.coerceIn(0, value.length)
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

    LaunchedEffect(value, clampedCursor) {
        if (clampedCursor == value.length) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val isDrawerOpen = LocalIsDrawerOpen.current
    val caretAlphaAnim = remember { Animatable(if (isFocused) 1f else 0f) }
    var caretActivityNonce by remember { mutableLongStateOf(0L) }
    LaunchedEffect(
        isFocused,
        reducedMotion,
        isDrawerOpen,
        value,
        clampedCursor,
        sourceUnitName,
        caretActivityNonce
    ) {
        if (!isFocused) {
            caretAlphaAnim.snapTo(0f)
            return@LaunchedEffect
        }
        if (reducedMotion || isDrawerOpen) {
            caretAlphaAnim.snapTo(1f)
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            caretAlphaAnim.snapTo(1f)
            repeat(CalqMotion.caretBlinkCycleCount) {
                caretAlphaAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = CalqMotion.caretBlinkPeriodMs, easing = LinearEasing)
                )
                caretAlphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = CalqMotion.caretBlinkPeriodMs, easing = LinearEasing)
                )
            }
            caretAlphaAnim.snapTo(1f)
        }
    }

    val textStyle = MaterialTheme.typography.headlineLarge.copy(
        fontSize = if (compact) 24.sp else 28.sp,
        lineHeight = if (compact) 28.sp else 34.sp,
        color = colors.onSurface,
        fontFeatureSettings = "tnum"
    )
    val caretColor = colors.primary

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
                caretActivityNonce += 1L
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
                .elasticOverscroll(
                    orientation = Orientation.Horizontal,
                    enabled = scrollState.maxValue > 0,
                    maxStretch = 28.dp
                )
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (value.isEmpty()) {
                if (isFocused) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(if (compact) 24.dp else 28.dp)
                            .graphicsLayer { alpha = caretAlphaAnim.value }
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
                    softWrap = false,
                    onTextLayout = { textLayoutResult = it },
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .pointerInput(value) {
                            detectTapGestures(
                                onTap = { tapOffset ->
                                    caretActivityNonce += 1L
                                    val layout = textLayoutResult
                                    if (layout != null) {
                                        val nextOffset = layout.getOffsetForPosition(tapOffset)
                                        onCursorChange(nextOffset.coerceIn(0, value.length))
                                    }
                                    try {
                                        focusRequester.requestFocus()
                                    } catch (_: Exception) {
                                        // Focus requester not yet attached
                                    }
                                }
                            )
                        }
                        .drawWithContent {
                            drawContent()
                            val currentCaretAlpha = caretAlphaAnim.value
                            if (isFocused && currentCaretAlpha > 0.01f) {
                                val layout = textLayoutResult
                                val caretRect = layout?.getCursorRect(clampedCursor.coerceIn(0, value.length))
                                if (caretRect != null) {
                                    val strokeWidthPx = 2.dp.toPx()
                                    val x = caretRect.left.coerceIn(strokeWidthPx / 2f, size.width - strokeWidthPx / 2f)
                                    drawLine(
                                        color = caretColor.copy(alpha = currentCaretAlpha),
                                        start = Offset(x, caretRect.top),
                                        end = Offset(x, caretRect.bottom),
                                        strokeWidth = strokeWidthPx
                                    )
                                }
                            }
                        }
                        .semantics(mergeDescendants = true) {}
                        .testTag("converter_input_value_text")
                )
                Spacer(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp)
                        .height(if (compact) 28.dp else 34.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            caretActivityNonce += 1L
                            onCursorChange(value.length)
                            try {
                                focusRequester.requestFocus()
                            } catch (_: Exception) {
                                // Focus requester not yet attached
                            }
                        }
                )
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

internal fun computeConverterSignToggleCursor(
    previousText: String,
    previousCursor: Int,
    nextText: String
): Int = when {
    nextText.startsWith("-") && !previousText.startsWith("-") ->
        (previousCursor + 1).coerceIn(1, nextText.length)
    !nextText.startsWith("-") && previousText.startsWith("-") ->
        (previousCursor - 1).coerceIn(0, nextText.length)
    else -> nextText.length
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
