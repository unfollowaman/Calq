package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.data.CalculationEntity
import com.example.ui.components.CalqDisplay
import com.example.ui.components.CalqKeycap
import com.example.ui.components.CalqTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorUiState
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val colors = LocalCalqColors.current

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val soundManager = remember { TactileFeedbackManager(context) }
    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }

    // Keep sound and haptic preferences updated
    LaunchedEffect(uiState.isSoundEnabled, uiState.isHapticsEnabled) {
        soundManager.isSoundEnabled = uiState.isSoundEnabled
        soundManager.isHapticsEnabled = uiState.isHapticsEnabled
    }

    // Intercept back button when slide-out drawer is open
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = colors.chassisBg,
                drawerContentColor = colors.screenText,
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxHeight()
                    .testTag("history_drawer")
            ) {
                HistoryDrawerContent(
                    history = uiState.persistedHistory,
                    onSelect = { entity ->
                        soundManager.playClickSound(SoundKeyType.EQUALS)
                        soundManager.performHaptic()
                        viewModel.recallCalculation(entity)
                        scope.launch { drawerState.close() }
                    },
                    onDelete = { id ->
                        soundManager.playClickSound(SoundKeyType.UTILITY)
                        soundManager.performHaptic()
                        viewModel.deleteHistoryItem(id)
                    },
                    onClear = {
                        soundManager.playClickSound(SoundKeyType.UTILITY)
                        soundManager.performHaptic()
                        viewModel.clearHistory()
                    },
                    onClose = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.chassisBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            // Handheld Chassis Enclosure
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Top Control Bar (Pills for mode, deg/rad, sound, theme, history drawer toggle)
                CalqTopBar(
                    isDarkTheme = uiState.isDarkTheme,
                    mode = uiState.mode,
                    angleUnit = uiState.angleUnit,
                    soundEnabled = uiState.isSoundEnabled,
                    hapticsEnabled = uiState.isHapticsEnabled,
                    onToggleTheme = { viewModel.toggleTheme() },
                    onToggleMode = { viewModel.toggleMode() },
                    onToggleAngleUnit = { viewModel.toggleAngleUnit() },
                    onToggleSound = { viewModel.toggleSound() },
                    onToggleHaptics = { viewModel.toggleHaptics() },
                    onOpenHistory = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                    }
                )

                // 2. LCD Display Screen Window
                CalqDisplay(
                    expression = uiState.expression,
                    displayValue = uiState.displayValue,
                    livePreview = uiState.liveResultPreview,
                    hasError = uiState.hasError,
                    errorMessage = uiState.errorMessage,
                    angleUnit = uiState.angleUnit,
                    mode = uiState.mode,
                    isInverse = uiState.isInverse,
                    soundEnabled = uiState.isSoundEnabled,
                    onBackspace = { viewModel.onBackspace() },
                    modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 3. Keypad Enclosure
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Animated Scientific Section (Visible when mode is SCIENTIFIC)
                    AnimatedVisibility(
                        visible = uiState.mode == CalculatorMode.SCIENTIFIC,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        ScientificKeypad(
                            uiState = uiState,
                            soundManager = soundManager,
                            viewModel = viewModel
                        )
                    }

                    // Standard Keypad (Matching the reference design)
                    StandardKeypad(
                        uiState = uiState,
                        soundManager = soundManager,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

/**
 * Slide-Out Drawer Content displaying the last 10 calculations from the Room database
 */
@Composable
fun HistoryDrawerContent(
    history: List<CalculationEntity>,
    onSelect: (CalculationEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Drawer Header with vintage memory label & controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "MEMORY LOG",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp,
                    color = colors.screenText
                )
                Text(
                    text = "ROOM PERSISTENCE [LAST 10]",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp,
                    color = colors.keyOpBg
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (history.isNotEmpty()) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("drawer_clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear all calculations",
                            tint = colors.keyNumBg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("drawer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Drawer",
                        tint = colors.screenSubtext,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = colors.chassisBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = colors.screenSubtext.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "NO CALCULATIONS IN LOG",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp,
                        color = colors.screenSubtext
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Press = on any calculation to record it in local Room storage.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = colors.screenSubtext.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("history_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        formattedTime = timeFormatter.format(Date(item.timestamp)),
                        onSelect = { onSelect(item) },
                        onDelete = { onDelete(item.id) }
                    )
                }
            }
        }

        // Drawer Footer Status
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = colors.chassisBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ENTRIES: ${history.size}/10",
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = colors.screenSubtext
            )
            Text(
                text = "TAP TO RECALL",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = colors.keyOpBg
            )
        }
    }
}

/**
 * Individual Calculation Card in the History Drawer
 */
@Composable
fun HistoryItemCard(
    item: CalculationEntity,
    formattedTime: String,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val cardShape = RoundedCornerShape(14.dp)

    Surface(
        onClick = onSelect,
        shape = cardShape,
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("history_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.expression,
                        fontFamily = ChakraPetchFontFamily,
                        fontSize = 13.sp,
                        color = colors.screenSubtext,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formattedTime,
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        color = colors.screenSubtext.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "= ${item.result}",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.screenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("delete_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete entry",
                    tint = colors.screenSubtext.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Standard Keypad Grid strictly following the layout from the design image:
 * Row 1: AC, +/-, %, ÷ (Utility keys in warm gray, operator in slate blue)
 * Row 2: 7, 8, 9, × (Coral red numbers, slate blue operator)
 * Row 3: 4, 5, 6, - (Coral red numbers, slate blue operator)
 * Row 4: 1, 2, 3, + (Coral red numbers, slate blue operator)
 * Row 5: 0 (double-width), ., = (Coral red 0 and ., slate blue =)
 */
@Composable
fun StandardKeypad(
    uiState: CalculatorUiState,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Row 1: AC, +/-, %, ÷
        Row(modifier = Modifier.fillMaxWidth().height(68.dp)) {
            CalqKeycap(
                text = if (uiState.expression.isEmpty() && uiState.displayValue == "0") "AC" else "C",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyUtilBg,
                contentColor = colors.keyUtilText,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_clear",
                onClick = { viewModel.onClear() }
            )
            CalqKeycap(
                text = "+/-",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyUtilBg,
                contentColor = colors.keyUtilText,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_negate",
                onClick = { viewModel.onNegate() }
            )
            CalqKeycap(
                text = "%",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyUtilBg,
                contentColor = colors.keyUtilText,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_percent",
                onClick = { viewModel.onPercentage() }
            )
            CalqKeycap(
                text = "÷",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyOpBg,
                contentColor = colors.keyOpText,
                fontSize = 30.sp,
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_divide",
                onClick = { viewModel.onOperator("÷") }
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(modifier = Modifier.fillMaxWidth().height(68.dp)) {
            CalqKeycap(
                text = "7",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_7",
                onClick = { viewModel.onDigit("7") }
            )
            CalqKeycap(
                text = "8",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_8",
                onClick = { viewModel.onDigit("8") }
            )
            CalqKeycap(
                text = "9",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_9",
                onClick = { viewModel.onDigit("9") }
            )
            CalqKeycap(
                text = "×",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyOpBg,
                contentColor = colors.keyOpText,
                fontSize = 28.sp,
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_multiply",
                onClick = { viewModel.onOperator("×") }
            )
        }

        // Row 3: 4, 5, 6, -
        Row(modifier = Modifier.fillMaxWidth().height(68.dp)) {
            CalqKeycap(
                text = "4",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_4",
                onClick = { viewModel.onDigit("4") }
            )
            CalqKeycap(
                text = "5",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_5",
                onClick = { viewModel.onDigit("5") }
            )
            CalqKeycap(
                text = "6",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_6",
                onClick = { viewModel.onDigit("6") }
            )
            CalqKeycap(
                text = "-",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyOpBg,
                contentColor = colors.keyOpText,
                fontSize = 32.sp,
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_subtract",
                onClick = { viewModel.onOperator("-") }
            )
        }

        // Row 4: 1, 2, 3, +
        Row(modifier = Modifier.fillMaxWidth().height(68.dp)) {
            CalqKeycap(
                text = "1",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_1",
                onClick = { viewModel.onDigit("1") }
            )
            CalqKeycap(
                text = "2",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_2",
                onClick = { viewModel.onDigit("2") }
            )
            CalqKeycap(
                text = "3",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_3",
                onClick = { viewModel.onDigit("3") }
            )
            CalqKeycap(
                text = "+",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyOpBg,
                contentColor = colors.keyOpText,
                fontSize = 28.sp,
                keyType = SoundKeyType.OPERATOR,
                soundManager = soundManager,
                testTag = "key_add",
                onClick = { viewModel.onOperator("+") }
            )
        }

        // Row 5: 0 (double width keycap), ., =
        Row(modifier = Modifier.fillMaxWidth().height(68.dp)) {
            // Double width 0 keycap
            CalqKeycap(
                text = "0",
                modifier = Modifier.weight(2f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_0",
                onClick = { viewModel.onDigit("0") }
            )
            CalqKeycap(
                text = ".",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyNumBg,
                contentColor = colors.keyNumText,
                fontSize = 32.sp,
                keyType = SoundKeyType.NUMBER,
                soundManager = soundManager,
                testTag = "key_decimal",
                onClick = { viewModel.onDecimal() }
            )
            CalqKeycap(
                text = "=",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = colors.keyOpBg,
                contentColor = colors.keyOpText,
                fontSize = 28.sp,
                keyType = SoundKeyType.EQUALS,
                soundManager = soundManager,
                testTag = "key_equals",
                onClick = { viewModel.onEquals() }
            )
        }
    }
}

/**
 * Scientific Functions grid that unfolds when Scientific mode is toggled on.
 */
@Composable
fun ScientificKeypad(
    uiState: CalculatorUiState,
    soundManager: TactileFeedbackManager,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val sciBg = if (colors.isDark) Color(0xFF262A2E) else Color(0xFFD6CBC0)
    val sciText = if (colors.isDark) Color(0xFFE5DDD3) else Color(0xFF2C2F33)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Scientific Row 1: INV, sin, cos, tan, π
        Row(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            CalqKeycap(
                text = "INV",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = if (uiState.isInverse) colors.keyNumBg else sciBg,
                contentColor = if (uiState.isInverse) colors.keyNumText else sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_inverse",
                onClick = { viewModel.toggleInverse() }
            )
            CalqKeycap(
                text = if (uiState.isInverse) "sin⁻¹" else "sin",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_sin",
                onClick = { viewModel.onScientificFunction("sin") }
            )
            CalqKeycap(
                text = if (uiState.isInverse) "cos⁻¹" else "cos",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_cos",
                onClick = { viewModel.onScientificFunction("cos") }
            )
            CalqKeycap(
                text = if (uiState.isInverse) "tan⁻¹" else "tan",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_tan",
                onClick = { viewModel.onScientificFunction("tan") }
            )
            CalqKeycap(
                text = "π",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 16.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_pi",
                onClick = { viewModel.onConstant("π") }
            )
        }

        // Scientific Row 2: ln, log, √, x^y, e
        Row(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            CalqKeycap(
                text = if (uiState.isInverse) "eˣ" else "ln",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_ln",
                onClick = { viewModel.onScientificFunction("ln") }
            )
            CalqKeycap(
                text = if (uiState.isInverse) "10ˣ" else "log",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_log",
                onClick = { viewModel.onScientificFunction("log") }
            )
            CalqKeycap(
                text = "√",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 16.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_sqrt",
                onClick = { viewModel.onScientificFunction("sqrt") }
            )
            CalqKeycap(
                text = "xʸ",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_power",
                onClick = { viewModel.onScientificFunction("pow") }
            )
            CalqKeycap(
                text = "e",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 16.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_e",
                onClick = { viewModel.onConstant("e") }
            )
        }

        // Scientific Row 3: (, ), x!, x², ⌫ (Backspace)
        Row(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            CalqKeycap(
                text = "(",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 16.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_paren_open",
                onClick = { viewModel.onParenthesis(true) }
            )
            CalqKeycap(
                text = ")",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 16.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_paren_close",
                onClick = { viewModel.onParenthesis(false) }
            )
            CalqKeycap(
                text = "x!",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_factorial",
                onClick = { viewModel.onScientificFunction("fact") }
            )
            CalqKeycap(
                text = "x²",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = sciText,
                fontSize = 14.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_square",
                onClick = { viewModel.onScientificFunction("sqr") }
            )
            CalqKeycap(
                text = "⌫",
                modifier = Modifier.weight(1f).fillMaxHeight(),
                backgroundColor = sciBg,
                contentColor = colors.keyNumBg,
                fontSize = 16.sp,
                keyType = SoundKeyType.UTILITY,
                soundManager = soundManager,
                testTag = "key_backspace",
                onClick = { viewModel.onBackspace() }
            )
        }
    }
}
