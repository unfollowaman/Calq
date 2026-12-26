package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.audio.SoundKeyType
import com.example.math.AngleUnit
import com.example.math.GraphEvaluator
import com.example.ui.components.CalqEmptyState
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.GraphTracePoint
import com.example.viewmodel.GraphViewport
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.PlottedFunction
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GraphingScreen(
    viewModel: GraphingViewModel,
    onOpenMenu: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    val hasActiveCurves = uiState.functions.any { it.isEnabled && it.compiled != null }
    val outerScrollState = rememberScrollState()
    val inputBringIntoViewRequester = remember { BringIntoViewRequester() }
    var isInputFocused by remember { mutableStateOf(false) }
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val isImeVisible = imeBottomPx > 0

    var isExportingShare by remember { mutableStateOf(false) }
    var shareFeedbackMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(shareFeedbackMessage) {
        if (shareFeedbackMessage != null) {
            delay(2600)
            shareFeedbackMessage = null
        }
    }

    LaunchedEffect(isInputFocused, imeBottomPx) {
        if (isInputFocused) {
            if (imeBottomPx > 0) {
                delay(80)
            }
            inputBringIntoViewRequester.bringIntoView()
        }
    }

    var lastHandledAddSuccessEventId by rememberSaveable { mutableLongStateOf(uiState.addSuccessEventId) }
    var lastHandledErrorEventId by rememberSaveable { mutableLongStateOf(uiState.errorEventId) }
    var lastInputError by remember { mutableStateOf(uiState.inputError.orEmpty()) }
    if (uiState.inputError != null) {
        lastInputError = uiState.inputError!!
    }

    LaunchedEffect(uiState.addSuccessEventId) {
        if (uiState.addSuccessEventId > lastHandledAddSuccessEventId) {
            lastHandledAddSuccessEventId = uiState.addSuccessEventId
            tactile?.performHaptic(view, HapticType.CONFIRM)
        }
    }

    LaunchedEffect(uiState.errorEventId) {
        if (uiState.errorEventId > lastHandledErrorEventId) {
            lastHandledErrorEventId = uiState.errorEventId
            tactile?.performHaptic(view, HapticType.REJECT)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .imePadding()
            .testTag("graphing_screen")
    ) {
        CalqSectionTopBar(
            title = "Graphing",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true,
            actions = {
                IconButton(
                    onClick = {
                        if (isExportingShare) return@IconButton
                        if (!hasActiveCurves) {
                            tactile?.performHaptic(view, HapticType.REJECT)
                            shareFeedbackMessage = "Show at least one curve to share"
                            return@IconButton
                        }
                        isExportingShare = true
                        tactile?.performHaptic(view, HapticType.TICK)
                        val exportPalette = GraphExportPalette.fromCalqColors(colors)
                        val snapshotFunctions = uiState.functions
                        val snapshotViewport = uiState.viewport
                        val snapshotAngle = uiState.angleUnit
                        coroutineScope.launch {
                            val result = withContext(Dispatchers.IO) {
                                GraphPngExporter.exportToCachePng(
                                    context = context,
                                    functions = snapshotFunctions,
                                    viewport = snapshotViewport,
                                    angleUnit = snapshotAngle,
                                    palette = exportPalette
                                )
                            }
                            isExportingShare = false
                            result.onSuccess { pngFile ->
                                runCatching {
                                    val shareIntent = GraphPngExporter.createShareIntent(context, pngFile)
                                    context.startActivity(shareIntent)
                                }.onFailure {
                                    shareFeedbackMessage = "Unable to open share sheet"
                                }
                            }.onFailure {
                                tactile?.performHaptic(view, HapticType.REJECT)
                                shareFeedbackMessage = "Unable to export graph image"
                            }
                        }
                    },
                    enabled = !isExportingShare,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("graph_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share Graph as PNG",
                        tint = if (hasActiveCurves && !isExportingShare) colors.onSurface else colors.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }

                val isRad = uiState.angleUnit == AngleUnit.RAD
                val angleColorSpec: AnimationSpec<Color> = if (reducedMotion) {
                    snap()
                } else {
                    tween(
                        durationMillis = CalqMotion.microDurationMs,
                        easing = FastOutSlowInEasing
                    )
                }
                val angleBg by animateColorAsState(
                    targetValue = if (isRad) colors.primaryContainer else colors.surfaceContainerLow,
                    animationSpec = angleColorSpec,
                    label = "graphAngleBg"
                )
                val angleBorder by animateColorAsState(
                    targetValue = if (isRad) colors.primary else colors.outlineVariant,
                    animationSpec = angleColorSpec,
                    label = "graphAngleBorder"
                )
                val angleTextColor by animateColorAsState(
                    targetValue = if (isRad) colors.onPrimaryContainer else colors.onSurface,
                    animationSpec = angleColorSpec,
                    label = "graphAngleTextColor"
                )

                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                        .clip(CalqShapes.default)
                        .clickable(role = Role.Button) {
                            tactile?.performHaptic(view, HapticType.TOGGLE)
                            viewModel.toggleAngleUnit()
                        }
                        .testTag("graph_angle_toggle")
                        .semantics {
                            contentDescription = if (isRad) {
                                "Angle unit Radians, tap to switch to Degrees"
                            } else {
                                "Angle unit Degrees, tap to switch to Radians"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CalqShapes.default,
                        color = angleBg,
                        border = BorderStroke(CalqSpacing.divider, angleBorder)
                    ) {
                        AnimatedContent(
                            targetState = uiState.angleUnit.name,
                            transitionSpec = {
                                val transition = if (reducedMotion) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(tween(CalqMotion.labelSwapDurationMs)) togetherWith
                                        fadeOut(tween(CalqMotion.labelSwapDurationMs))
                                }
                                transition using SizeTransform(clip = false)
                            },
                            label = "graphAngleLabel"
                        ) { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = angleTextColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val availableHeight = maxHeight
            val isTightHeight = isImeVisible || availableHeight < 480.dp
            val canvasHeight = if (isTightHeight) {
                (availableHeight * 0.34f).coerceIn(104.dp, 168.dp)
            } else {
                ((availableHeight - CalqSpacing.divider) * 0.525f).coerceAtLeast(180.dp)
            }
            val functionsPanelHeight = (availableHeight - canvasHeight - CalqSpacing.divider)
                .coerceAtLeast(0.dp)

            LaunchedEffect(isTightHeight) {
                if (!isTightHeight && outerScrollState.value != 0) {
                    outerScrollState.scrollTo(0)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .elasticOverscroll(Orientation.Vertical, enabled = isTightHeight)
                    .verticalScroll(outerScrollState, enabled = isTightHeight)
                    .testTag("graph_body_scroll_container")
            ) {
                // Full-width Stitch Cartesian Graph Canvas (strictly clipped to its plot rectangle)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(canvasHeight)
                        .clipToBounds()
                        .background(colors.surfaceContainerLowest)
                        .testTag("graph_canvas_container")
                ) {
            CartesianGraphCanvas(
                functions = uiState.functions,
                viewport = uiState.viewport,
                angleUnit = uiState.angleUnit,
                tracePoint = uiState.tracePoint,
                onPan = { dx, dy -> viewModel.pan(dx, dy) },
                onZoomAt = { factor, anchorX, anchorY -> viewModel.zoomAt(factor, anchorX, anchorY) },
                onTapTrace = { worldX, worldY, unitsPerPx, maxSnapPx ->
                    viewModel.traceAt(worldX, worldY, unitsPerPx, maxSnapPx)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = !hasActiveCurves,
                enter = if (reducedMotion) EnterTransition.None else fadeIn(tween(CalqMotion.enterDurationMs)),
                exit = if (reducedMotion) ExitTransition.None else fadeOut(tween(CalqMotion.exitDurationMs))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    CalqEmptyState(
                        icon = Icons.AutoMirrored.Outlined.ShowChart,
                        title = "No active curves",
                        subtitle = "Enter an expression like sin(x) or x^2 - 2 below to plot on the Cartesian grid."
                    )
                }
            }

            uiState.tracePoint?.let { trace ->
                val traceFormatter = remember { DecimalFormat("#.###") }
                Surface(
                    shape = CalqShapes.default,
                    color = if (colors.isDark) colors.surfaceContainerLow.copy(alpha = 0.95f) else colors.surfaceContainerLowest.copy(alpha = 0.95f),
                    border = BorderStroke(CalqSpacing.divider, Color(trace.colorArgb)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .testTag("graph_trace_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(trace.colorArgb))
                        )
                        Column(
                            modifier = Modifier.semantics(mergeDescendants = true) {}
                        ) {
                            Text(
                                text = "f(x) = ${trace.expression}",
                                style = CalqMonoTypography.monoSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "x = ${formatTick(trace.x, traceFormatter)}, y = ${formatTick(trace.y, traceFormatter)}",
                                style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.onSurface,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearTrace() },
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("graph_trace_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear trace",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (shareFeedbackMessage != null) {
                Surface(
                    shape = CalqShapes.default,
                    color = colors.inverseSurface,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                        .testTag("graph_share_feedback")
                ) {
                    Text(
                        text = shareFeedbackMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Stitch Floating Bottom-Right Zoom & Reset Control Bar
            Surface(
                shape = CalqShapes.default,
                color = if (colors.isDark) colors.surfaceContainerLow.copy(alpha = 0.94f) else colors.surfaceContainerLowest.copy(alpha = 0.94f),
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(CalqSpacing.touchTarget)
                ) {
                    IconButton(
                        onClick = {
                            tactile?.performHaptic(view, HapticType.TICK)
                            viewModel.zoom(0.7)
                        },
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("graph_zoom_in")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = "Zoom In",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    VerticalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                    IconButton(
                        onClick = {
                            tactile?.performHaptic(view, HapticType.TICK)
                            viewModel.zoom(1.4)
                        },
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("graph_zoom_out")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomOut,
                            contentDescription = "Zoom Out",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    VerticalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                    IconButton(
                        onClick = {
                            tactile?.performHaptic(view, HapticType.TICK)
                            viewModel.resetViewport()
                        },
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("graph_reset_view")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = "Reset Viewport",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)

        // Stitch Functions Panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isTightHeight) Modifier
                    else Modifier.height(functionsPanelHeight)
                )
                .padding(horizontal = CalqSpacing.pageMargin, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Functions",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Text(
                    text = "${uiState.functions.size} plotted",
                    style = CalqMonoTypography.monoSmall,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick math helper chips (>= 48dp accessible touch targets, cursor-aware)
            val snippets = listOf("x", "^2", "sin(", "cos(", "tan(", "sqrt(", "ln(", "abs(", "pi")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .elasticOverscroll(Orientation.Horizontal, maxStretch = 40.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                snippets.forEach { snippet ->
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = CalqSpacing.touchTarget)
                            .clip(CalqShapes.default)
                            .clickable(role = Role.Button) {
                                tactile?.playClickSound(SoundKeyType.UTILITY)
                                tactile?.performHaptic(view, HapticType.KEY_PRESS)
                                viewModel.insertSnippet(snippet)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CalqShapes.default,
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(CalqSpacing.divider, colors.outlineVariant)
                        ) {
                            Text(
                                text = snippet,
                                style = CalqMonoTypography.monoSmall,
                                color = colors.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Equation input row (cursor-synced, supports IME Done, and switches to Save when editing)
            val isEditing = uiState.editingFunctionId != null
            var inputComposition by remember { mutableStateOf<TextRange?>(null) }
            val clampedStart = uiState.inputSelectionStart.coerceIn(0, uiState.inputExpression.length)
            val clampedEnd = uiState.inputSelectionEnd.coerceIn(clampedStart, uiState.inputExpression.length)
            val activeComposition = inputComposition?.takeIf {
                it.start >= 0 && it.end <= uiState.inputExpression.length
            }
            val inputFieldValue = TextFieldValue(
                text = uiState.inputExpression,
                selection = TextRange(clampedStart, clampedEnd),
                composition = activeComposition
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(inputBringIntoViewRequester)
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputFieldValue,
                    onValueChange = { next ->
                        inputComposition = next.composition
                        viewModel.onInputChanged(
                            text = next.text,
                            selectionStart = next.selection.start,
                            selectionEnd = next.selection.end
                        )
                    },
                    prefix = {
                        Text(
                            text = "f(x) = ",
                            style = CalqMonoTypography.monoMedium,
                            color = colors.onSurfaceVariant
                        )
                    },
                    placeholder = {
                        Text(
                            text = "x^2 - 3x + 1, sin(x)",
                            style = CalqMonoTypography.monoMedium
                        )
                    },
                    trailingIcon = if (uiState.inputExpression.isNotEmpty() || isEditing) {
                        {
                            IconButton(
                                onClick = {
                                    inputComposition = null
                                    viewModel.cancelEditingOrClearInput()
                                },
                                modifier = Modifier
                                    .size(CalqSpacing.touchTarget)
                                    .testTag("graph_clear_input_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isEditing) "Cancel edit" else "Clear expression",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { viewModel.addFunction() }
                    ),
                    textStyle = CalqMonoTypography.monoMedium.copy(color = colors.onSurface),
                    singleLine = true,
                    isError = uiState.inputError != null,
                    shape = CalqShapes.default,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            isInputFocused = focusState.isFocused
                        }
                        .testTag("graph_function_input")
                )

                CalqPrimaryButton(
                    text = if (isEditing) "Save" else "Add",
                    icon = if (isEditing) Icons.Default.Check else Icons.Default.Add,
                    onClick = { viewModel.addFunction() },
                    testTag = "graph_add_function_button",
                    modifier = Modifier.height(54.dp)
                )
            }

            AnimatedVisibility(
                visible = uiState.inputError != null,
                enter = if (reducedMotion) EnterTransition.None
                else expandVertically(tween(180)) + fadeIn(tween(180)),
                exit = if (reducedMotion) ExitTransition.None
                else shrinkVertically(tween(140)) + fadeOut(tween(140))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = CalqShapes.default,
                        color = colors.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .testTag("graph_error_text")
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
                                text = lastInputError,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onErrorContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

            // Hairline-divided plotted functions list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isTightHeight) Modifier.heightIn(max = 220.dp)
                        else Modifier.weight(1f)
                    )
                    .elasticOverscroll(Orientation.Vertical, enabled = !isTightHeight)
                    .testTag("graph_function_list"),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                itemsIndexed(uiState.functions, key = { _, fn -> fn.id }) { index, fn ->
                    Column(modifier = Modifier.animateItem()) {
                        PlottedFunctionRow(
                            fn = fn,
                            isEditing = fn.id == uiState.editingFunctionId,
                            reducedMotion = reducedMotion,
                            onEdit = {
                                tactile?.performHaptic(view, HapticType.TICK)
                                viewModel.startEditingFunction(fn.id)
                            },
                            onToggle = {
                                tactile?.performHaptic(view, HapticType.TOGGLE)
                                viewModel.toggleFunctionEnabled(fn.id)
                            },
                            onRemove = { viewModel.removeFunction(fn.id) }
                        )
                        if (index < uiState.functions.lastIndex) {
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                        }
                    }
                }
            }
        }
            }
        }
    }
}

@Composable
private fun PlottedFunctionRow(
    fn: PlottedFunction,
    isEditing: Boolean,
    reducedMotion: Boolean,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = LocalCalqColors.current
    val duration = if (reducedMotion) 0 else CalqMotion.exitDurationMs
    val baseCurveColor = Color(fn.colorArgb)
    val barColor by animateColorAsState(
        targetValue = if (fn.isEnabled) baseCurveColor else baseCurveColor.copy(alpha = 0.3f),
        animationSpec = tween(durationMillis = duration),
        label = "curveBarColor"
    )
    val expressionColor by animateColorAsState(
        targetValue = when {
            isEditing -> colors.primary
            fn.isEnabled -> colors.onSurface
            else -> colors.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = duration),
        label = "curveExpressionColor"
    )
    val eyeTint by animateColorAsState(
        targetValue = if (fn.isEnabled) colors.onSurface else colors.onSurfaceVariant,
        animationSpec = tween(durationMillis = duration),
        label = "curveEyeTint"
    )
    val rowBgColor by animateColorAsState(
        targetValue = if (isEditing) colors.primaryContainer.copy(alpha = 0.25f) else Color.Transparent,
        animationSpec = tween(durationMillis = duration),
        label = "curveRowBg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .background(rowBgColor)
            .clickable(role = Role.Button, onClick = onEdit)
            .padding(vertical = 4.dp)
            .testTag("graph_function_row_${fn.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(barColor)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "f(x) = ",
            style = CalqMonoTypography.monoMedium,
            color = colors.onSurfaceVariant
        )
        Text(
            text = fn.expression,
            style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.Medium),
            color = expressionColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isEditing) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Editing expression",
                tint = colors.primary,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(16.dp)
            )
        }
        IconButton(
            onClick = onToggle,
            modifier = Modifier.size(CalqSpacing.touchTarget)
        ) {
            Icon(
                imageVector = if (fn.isEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = if (fn.isEnabled) "Hide curve" else "Show curve",
                tint = eyeTint,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(CalqSpacing.touchTarget)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove function",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CartesianGraphCanvas(
    functions: List<PlottedFunction>,
    viewport: GraphViewport,
    angleUnit: AngleUnit,
    tracePoint: GraphTracePoint?,
    onPan: (dxUnits: Double, dyUnits: Double) -> Unit,
    onZoomAt: (factor: Double, anchorWorldX: Double, anchorWorldY: Double) -> Unit,
    onTapTrace: (worldX: Double, worldY: Double, unitsPerPx: Double, maxSnapPx: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val currentViewport by rememberUpdatedState(viewport)
    val labelFormatter = remember { DecimalFormat("#.##") }

    val textPaint = remember(colors.onSurfaceVariant) {
        Paint().apply {
            isAntiAlias = true
            textSize = 24f
            typeface = Typeface.MONOSPACE
            color = colors.onSurfaceVariant.toArgb()
        }
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val widthPx = size.width.toFloat().coerceAtLeast(1f)
                    val heightPx = size.height.toFloat().coerceAtLeast(1f)
                    val vp = currentViewport
                    val unitsPerPx = vp.xSpan / widthPx.toDouble()
                    if (zoom != 1f && zoom > 0f) {
                        val ySpan = unitsPerPx * heightPx.toDouble()
                        val xMin = vp.centerX - vp.xSpan / 2.0
                        val yMax = vp.centerY + ySpan / 2.0
                        val anchorWorldX = xMin + centroid.x * unitsPerPx
                        val anchorWorldY = yMax - centroid.y * unitsPerPx
                        onZoomAt((1f / zoom).toDouble(), anchorWorldX, anchorWorldY)
                    }
                    if (pan != Offset.Zero) {
                        onPan(pan.x * unitsPerPx, pan.y * unitsPerPx)
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val heightPx = size.height.toFloat().coerceAtLeast(1f)
                        val vp = currentViewport
                        val unitsPerPx = vp.xSpan / widthPx.toDouble()
                        val ySpan = unitsPerPx * heightPx.toDouble()
                        val xMin = vp.centerX - vp.xSpan / 2.0
                        val yMax = vp.centerY + ySpan / 2.0
                        val worldX = xMin + tapOffset.x * unitsPerPx
                        val worldY = yMax - tapOffset.y * unitsPerPx
                        onTapTrace(worldX, worldY, unitsPerPx, 56.dp.toPx())
                    }
                )
            }
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val xSpan = viewport.xSpan
        val unitsPerPx = xSpan / w.toDouble()
        val ySpan = unitsPerPx * h.toDouble()

        val xMin = viewport.centerX - xSpan / 2.0
        val xMax = viewport.centerX + xSpan / 2.0
        val yMin = viewport.centerY - ySpan / 2.0
        val yMax = viewport.centerY + ySpan / 2.0

        fun toScreenX(x: Double): Float = ((x - xMin) / xSpan * w).toFloat()
        fun toScreenY(y: Double): Float = ((yMax - y) / ySpan * h).toFloat()

        val gridStep = niceGridStep(xSpan / 7.0)
        val gridColor = colors.outlineVariant
        val axisColor = colors.outline

        // Strictly clip all grid, axis, tick labels, and function curves to the exact plot rectangle
        clipRect(left = 0f, top = 0f, right = w, bottom = h) {
            // Vertical grid lines & X ticks
            val firstX = ceil(xMin / gridStep) * gridStep
            val axisYScreen = toScreenY(0.0).coerceIn(28f, h - 22f)
            var gx = firstX
            var guard = 0
            while (gx <= xMax && guard < 100) {
                val sx = toScreenX(gx)
                drawLine(gridColor, Offset(sx, 0f), Offset(sx, h), strokeWidth = 1f)
                if (abs(gx) > gridStep * 0.01) {
                    drawContext.canvas.nativeCanvas.drawText(
                        formatTick(gx, labelFormatter),
                        sx + 4f,
                        axisYScreen - 6f,
                        textPaint
                    )
                }
                gx += gridStep
                guard++
            }

            // Horizontal grid lines & Y ticks
            val firstY = ceil(yMin / gridStep) * gridStep
            val axisXScreen = toScreenX(0.0).coerceIn(8f, w - 54f)
            var gy = firstY
            guard = 0
            while (gy <= yMax && guard < 100) {
                val sy = toScreenY(gy)
                drawLine(gridColor, Offset(0f, sy), Offset(w, sy), strokeWidth = 1f)
                if (abs(gy) > gridStep * 0.01) {
                    drawContext.canvas.nativeCanvas.drawText(
                        formatTick(gy, labelFormatter),
                        axisXScreen + 6f,
                        sy - 4f,
                        textPaint
                    )
                }
                gy += gridStep
                guard++
            }

            // Primary Coordinate Axes
            if (yMin <= 0.0 && yMax >= 0.0) {
                val sy0 = toScreenY(0.0)
                drawLine(axisColor, Offset(0f, sy0), Offset(w, sy0), strokeWidth = 2.2f)
            }
            if (xMin <= 0.0 && xMax >= 0.0) {
                val sx0 = toScreenX(0.0)
                drawLine(axisColor, Offset(sx0, 0f), Offset(sx0, h), strokeWidth = 2.2f)
            }

            // Plot each enabled function strictly inside the clipped plot rectangle
            val samples = (w / 2f).toInt().coerceIn(240, 640)
            val dx = xSpan / samples.toDouble()
            val yRenderLimit = ySpan * 4.0

            for (fn in functions) {
                if (!fn.isEnabled) continue
                val compiled = fn.compiled ?: continue
                val path = Path()
                var hasActiveSegment = false
                var prevMathX = 0.0
                var prevMathY = 0.0

                for (i in 0..samples) {
                    val x = xMin + i * dx
                    val y = compiled.evaluateAt(x, angleUnit)
                    if (!y.isFinite() || abs(y - viewport.centerY) > yRenderLimit.coerceAtLeast(1e6)) {
                        hasActiveSegment = false
                        continue
                    }

                    val sx = toScreenX(x)
                    val sy = toScreenY(y)
                    if (!sx.isFinite() || !sy.isFinite()) {
                        hasActiveSegment = false
                        continue
                    }

                    if (!hasActiveSegment) {
                        path.moveTo(sx, sy)
                        hasActiveSegment = true
                    } else if (GraphEvaluator.hasDiscontinuityBetween(
                            compiled = compiled,
                            xPrev = prevMathX,
                            yPrev = prevMathY,
                            xCurr = x,
                            yCurr = y,
                            ySpan = ySpan,
                            angleUnit = angleUnit
                        )
                    ) {
                        path.moveTo(sx, sy)
                    } else {
                        path.lineTo(sx, sy)
                    }
                    prevMathX = x
                    prevMathY = y
                }

                drawPath(
                    path = path,
                    color = Color(fn.colorArgb),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Trace crosshair + coordinate dot
            if (tracePoint != null && tracePoint.x in xMin..xMax && tracePoint.y in yMin..yMax) {
                val sx = toScreenX(tracePoint.x)
                val sy = toScreenY(tracePoint.y)
                if (sx.isFinite() && sy.isFinite()) {
                    val traceColor = Color(tracePoint.colorArgb)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    drawLine(
                        color = traceColor.copy(alpha = 0.45f),
                        start = Offset(sx, 0f),
                        end = Offset(sx, h),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = traceColor.copy(alpha = 0.45f),
                        start = Offset(0f, sy),
                        end = Offset(w, sy),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawCircle(
                        color = colors.surfaceContainerLowest,
                        radius = 11f,
                        center = Offset(sx, sy)
                    )
                    drawCircle(
                        color = traceColor,
                        radius = 7.5f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }
    }
}

internal fun niceGridStep(rawStep: Double): Double {
    if (rawStep <= 0.0 || !rawStep.isFinite()) return 1.0
    val exponent = floor(log10(rawStep))
    val base = 10.0.pow(exponent)
    val fraction = rawStep / base
    val niceFraction = when {
        fraction <= 1.5 -> 1.0
        fraction <= 3.5 -> 2.0
        fraction <= 7.5 -> 5.0
        else -> 10.0
    }
    return niceFraction * base
}

internal fun formatTick(value: Double, formatter: DecimalFormat): String {
    val cleaned = if (abs(value) < 1e-9) 0.0 else value
    return if (abs(cleaned) >= 10000 || (abs(cleaned) > 0 && abs(cleaned) < 0.01)) {
        String.format(java.util.Locale.US, "%.1e", cleaned)
    } else {
        formatter.format(cleaned)
    }
}
