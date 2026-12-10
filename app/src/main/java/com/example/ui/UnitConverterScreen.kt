package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.math.ConversionCategory
import com.example.math.ConversionUnit
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqScreenTextFieldColors
import com.example.viewmodel.UnitConverterViewModel

@Composable
fun UnitConverterScreen(
    viewModel: UnitConverterViewModel,
    numberFormat: NumberFormatStyle,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current

    val formattedOutput = remember(uiState.outputRaw, numberFormat) {
        if (uiState.outputRaw.isEmpty()) "—"
        else NumberFormatter.formatRawString(uiState.outputRaw, numberFormat)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("unit_converter_screen")
    ) {
        CalqSectionTopBar(
            title = "Conversions",
            subtitle = "${uiState.selectedCategory.displayName} • Offline exact formulas",
            onOpenMenu = onOpenMenu
        )

        HorizontalDivider(color = colors.chassisBorder)

        // Category selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConversionCategory.entries.forEach { category ->
                val selected = uiState.selectedCategory == category
                Surface(
                    onClick = { viewModel.selectCategory(category) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) colors.keyNumBg else colors.screenBg,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.keyNumBg else colors.chassisBorder
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("converter_category_${category.name}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.displayName,
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) colors.keyNumText else colors.screenText
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Source card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "FROM",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.keyOpBg
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        UnitDropdownSelector(
                            selectedUnit = uiState.sourceUnit,
                            units = uiState.availableUnits,
                            onSelect = { viewModel.selectSourceUnit(it) },
                            testTag = "converter_source_unit_dropdown"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = uiState.inputText,
                            onValueChange = { viewModel.onInputChanged(it) },
                            label = {
                                Text(
                                    "Value (${uiState.sourceUnit.symbol})",
                                    fontFamily = InterFontFamily
                                )
                            },
                            singleLine = true,
                            isError = uiState.errorMessage != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            textStyle = LocalTextStyle.current.copy(
                                fontFamily = ChakraPetchFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.screenText
                            ),
                            colors = calqScreenTextFieldColors(),
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (uiState.selectedCategory == ConversionCategory.TEMPERATURE) {
                                        TextButton(
                                            onClick = { viewModel.toggleSign() },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                .testTag("converter_toggle_sign_button")
                                        ) {
                                            Text(
                                                "+/−",
                                                fontFamily = ChakraPetchFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = colors.keyOpBg
                                            )
                                        }
                                    }
                                    if (uiState.inputText.isNotEmpty()) {
                                        TextButton(
                                            onClick = { viewModel.clearInput() },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                .testTag("converter_clear_button")
                                        ) {
                                            Text(
                                                "CLR",
                                                fontFamily = ChakraPetchFontFamily,
                                                fontSize = 12.sp,
                                                color = colors.keyNumBg
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("converter_input_field")
                        )

                        if (uiState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.errorMessage!!,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = colors.keyNumBg,
                                modifier = Modifier.testTag("converter_error_text")
                            )
                        }
                    }
                }
            }

            // Swap button
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    FilledTonalButton(
                        onClick = { viewModel.swapUnits() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.keyOpBg,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("converter_swap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap Units"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SWAP UNITS",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Target card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "TO",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.keyOpBg
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        UnitDropdownSelector(
                            selectedUnit = uiState.targetUnit,
                            units = uiState.availableUnits,
                            onSelect = { viewModel.selectTargetUnit(it) },
                            testTag = "converter_target_unit_dropdown"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.chassisBg.copy(alpha = if (colors.isDark) 0.12f else 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                val hasValidResult = uiState.outputRaw.isNotEmpty()
                                Text(
                                    text = if (hasValidResult) {
                                        "$formattedOutput ${uiState.targetUnit.symbol}"
                                    } else {
                                        "—"
                                    },
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    color = if (hasValidResult) colors.screenText else colors.screenSubtext,
                                    modifier = Modifier.testTag("converter_output_text")
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when {
                                        hasValidResult -> "${uiState.inputText} ${uiState.sourceUnit.name} = $formattedOutput ${uiState.targetUnit.name}"
                                        uiState.errorMessage != null -> "Adjust the input value to convert"
                                        else -> "Enter a value to convert"
                                    },
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.screenSubtext,
                                    modifier = Modifier.testTag("converter_summary_text")
                                )
                            }
                        }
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
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = colors.keyOpBg.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, colors.keyOpBg.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${selectedUnit.name} (${selectedUnit.symbol})",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = colors.screenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Select unit",
                    tint = colors.screenText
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
                            text = "${unit.name} (${unit.symbol})",
                            fontFamily = InterFontFamily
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
