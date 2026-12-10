package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundKeyType
import com.example.audio.TactileFeedbackManager
import com.example.math.SaveValidationResult
import com.example.ui.components.CalqDisplay
import com.example.ui.components.CalqKeycap
import com.example.ui.components.CalqTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorUiState
import com.example.viewmodel.CalculatorViewModel

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    soundManager: TactileFeedbackManager,
    onOpenMenu: () -> Unit,
    onSaveCalculation: (expression: String, result: String, title: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current

    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    val canSave = uiState.canSaveCalculation

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Control Bar (Hamburger Menu + Mode, Angle, Save, Sound, Haptics, Theme)
            CalqTopBar(
                isDarkTheme = uiState.isDarkTheme,
                mode = uiState.mode,
                angleUnit = uiState.angleUnit,
                soundEnabled = uiState.isSoundEnabled,
                hapticsEnabled = uiState.isHapticsEnabled,
                canSaveCalculation = canSave,
                onOpenMenu = onOpenMenu,
                onToggleTheme = { viewModel.toggleTheme() },
                onToggleMode = { viewModel.toggleMode() },
                onToggleAngleUnit = { viewModel.toggleAngleUnit() },
                onToggleSound = { viewModel.toggleSound() },
                onToggleHaptics = { viewModel.toggleHaptics() },
                onSaveCalculation = {
                    saveTitle = ""
                    showSaveDialog = true
                }
            )

            // 2. LCD Display Screen Window (presentation formatting decoupled from internal state)
            CalqDisplay(
                expression = uiState.expression,
                displayValue = uiState.formattedDisplayValue,
                livePreview = uiState.formattedLivePreview,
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

                StandardKeypad(
                    uiState = uiState,
                    soundManager = soundManager,
                    viewModel = viewModel
                )
            }
        }
    }

    if (showSaveDialog) {
        val validation = uiState.saveValidation
        val validPayload = validation as? SaveValidationResult.Valid
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = colors.chassisBg,
            titleContentColor = colors.onChassis,
            textContentColor = colors.onChassis,
            title = {
                Text(
                    text = "Save Calculation",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (validPayload != null) {
                        Text(
                            text = "${validPayload.expression} = ${validPayload.canonicalResult}",
                            fontFamily = ChakraPetchFontFamily,
                            fontSize = 14.sp,
                            color = colors.keyOpBg
                        )
                    } else if (validation is SaveValidationResult.Invalid) {
                        Text(
                            text = validation.reason,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = colors.keyNumBg
                        )
                    }
                    OutlinedTextField(
                        value = saveTitle,
                        onValueChange = { saveTitle = it },
                        label = { Text("Custom Title (Optional)", fontFamily = InterFontFamily) },
                        singleLine = true,
                        colors = calqChassisTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_calculation_title_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = validPayload != null,
                    onClick = {
                        if (validPayload != null) {
                            onSaveCalculation(validPayload.expression, validPayload.canonicalResult, saveTitle)
                            showSaveDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_save_calculation_button")
                ) {
                    Text("Save", fontFamily = InterFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", fontFamily = InterFontFamily, color = colors.onChassis)
                }
            }
        )
    }
}

/**
 * Standard Keypad Grid preserving tactile industrial design:
 * Row 1: AC/C, +/-, %, ÷
 * Row 2: 7, 8, 9, ×
 * Row 3: 4, 5, 6, -
 * Row 4: 1, 2, 3, +
 * Row 5: 0 (double-width), ., =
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
