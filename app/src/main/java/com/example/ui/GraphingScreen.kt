package com.example.ui

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.math.AngleUnit
import com.example.math.GraphEvaluator
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.GraphViewport
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.PlottedFunction
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

@Composable
fun GraphingScreen(
    viewModel: GraphingViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("graphing_screen")
    ) {
        CalqSectionTopBar(
            title = "Graphing",
            subtitle = "2D Cartesian Plotter (y = f(x))",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            actions = {
                TextButton(
                    onClick = { viewModel.toggleAngleUnit() },
                    modifier = Modifier.testTag("graph_angle_toggle")
                ) {
                    Text(
                        text = uiState.angleUnit.name,
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.keyOpBg
                    )
                }
            }
        )

        HorizontalDivider(color = colors.chassisBorder)

        // Interactive 2D Coordinate Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.screenBg)
                .testTag("graph_canvas_container")
        ) {
            CartesianGraphCanvas(
                functions = uiState.functions,
                viewport = uiState.viewport,
                angleUnit = uiState.angleUnit,
                onPan = { dx, dy -> viewModel.pan(dx, dy) },
                onZoomAt = { factor, anchorX, anchorY -> viewModel.zoomAt(factor, anchorX, anchorY) },
                modifier = Modifier.fillMaxSize()
            )

            // Floating Zoom & Reset Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GraphControlButton(
                    icon = Icons.Default.ZoomIn,
                    contentDescription = "Zoom In",
                    testTag = "graph_zoom_in",
                    onClick = { viewModel.zoom(0.7) }
                )
                GraphControlButton(
                    icon = Icons.Default.ZoomOut,
                    contentDescription = "Zoom Out",
                    testTag = "graph_zoom_out",
                    onClick = { viewModel.zoom(1.4) }
                )
                GraphControlButton(
                    icon = Icons.Default.CenterFocusStrong,
                    contentDescription = "Reset View",
                    testTag = "graph_reset_view",
                    onClick = { viewModel.resetViewport() }
                )
            }
        }

        // Function Input & Active Curve List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.95f)
                .padding(horizontal = 12.dp)
        ) {
            // Quick math helper chips
            val snippets = listOf("x", "^2", "sin(", "cos(", "tan(", "sqrt(", "ln(", "abs(", "pi")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                snippets.forEach { snippet ->
                    Surface(
                        onClick = { viewModel.appendSnippet(snippet) },
                        shape = RoundedCornerShape(10.dp),
                        color = colors.screenBg,
                        border = BorderStroke(1.dp, colors.chassisBorder),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = snippet,
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = colors.screenText
                            )
                        }
                    }
                }
            }

            // Input row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.inputExpression,
                    onValueChange = { viewModel.onInputChanged(it) },
                    label = { Text("f(x) =", fontFamily = ChakraPetchFontFamily) },
                    placeholder = { Text("e.g. x^2 - 3x + 1, sin(x), 1/x", fontFamily = InterFontFamily, fontSize = 13.sp) },
                    singleLine = true,
                    isError = uiState.inputError != null,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("graph_function_input")
                )

                Button(
                    onClick = { viewModel.addFunction() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("graph_add_function_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Plot function"
                    )
                }
            }

            if (uiState.inputError != null) {
                Text(
                    text = uiState.inputError!!,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = colors.keyNumBg,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .testTag("graph_error_text")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Plotted functions list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("graph_function_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items(uiState.functions, key = { it.id }) { fn ->
                    PlottedFunctionRow(
                        fn = fn,
                        onToggle = { viewModel.toggleFunctionEnabled(fn.id) },
                        onRemove = { viewModel.removeFunction(fn.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GraphControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.chassisBg.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, colors.chassisBorder),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.onChassis,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun PlottedFunctionRow(
    fn: PlottedFunction,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = LocalCalqColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(
                        if (fn.isEnabled) Color(fn.colorArgb)
                        else Color(fn.colorArgb).copy(alpha = 0.3f)
                    )
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "y = ${fn.expression}",
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = if (fn.isEnabled) colors.screenText else colors.screenSubtext,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (fn.isEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = if (fn.isEnabled) "Hide curve" else "Show curve",
                    tint = if (fn.isEnabled) colors.keyOpBg else colors.screenSubtext,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove function",
                    tint = colors.screenSubtext,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CartesianGraphCanvas(
    functions: List<PlottedFunction>,
    viewport: GraphViewport,
    angleUnit: AngleUnit,
    onPan: (dxUnits: Double, dyUnits: Double) -> Unit,
    onZoomAt: (factor: Double, anchorWorldX: Double, anchorWorldY: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val currentViewport by rememberUpdatedState(viewport)
    val labelFormatter = remember { DecimalFormat("#.##") }

    val textPaint = remember(colors.screenSubtext) {
        Paint().apply {
            isAntiAlias = true
            textSize = 26f
            color = colors.screenSubtext.toArgb()
        }
    }

    Canvas(
        modifier = modifier.pointerInput(Unit) {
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
        val gridColor = colors.screenSubtext.copy(alpha = 0.22f)
        val axisColor = colors.screenText.copy(alpha = 0.72f)

        // Vertical grid lines & X labels
        val firstX = ceil(xMin / gridStep) * gridStep
        val axisYScreen = toScreenY(0.0).coerceIn(28f, h - 24f)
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

        // Horizontal grid lines & Y labels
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
            drawLine(axisColor, Offset(0f, sy0), Offset(w, sy0), strokeWidth = 2.5f)
        }
        if (xMin <= 0.0 && xMax >= 0.0) {
            val sx0 = toScreenX(0.0)
            drawLine(axisColor, Offset(sx0, 0f), Offset(sx0, h), strokeWidth = 2.5f)
        }

        // Plot each enabled function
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
                    // Break path across vertical asymptotes / discontinuities (e.g. 1/x, tan(x))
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
    }
}

private fun niceGridStep(rawStep: Double): Double {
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

private fun formatTick(value: Double, formatter: DecimalFormat): String {
    val cleaned = if (abs(value) < 1e-9) 0.0 else value
    return if (abs(cleaned) >= 10000 || (abs(cleaned) > 0 && abs(cleaned) < 0.01)) {
        String.format(java.util.Locale.US, "%.1e", cleaned)
    } else {
        formatter.format(cleaned)
    }
}
