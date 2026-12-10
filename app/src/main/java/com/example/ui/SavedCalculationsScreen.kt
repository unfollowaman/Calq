package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SavedCalculationEntity
import com.example.math.AngleUnit
import com.example.math.MathEngine
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.SaveValidationResult
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.SavedCalculationsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedCalculationsScreen(
    viewModel: SavedCalculationsViewModel,
    numberFormat: NumberFormatStyle,
    angleUnit: AngleUnit,
    onOpenMenu: () -> Unit,
    onRecallSaved: (SavedCalculationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val savedList by viewModel.savedCalculations.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    var editingItem by remember { mutableStateOf<SavedCalculationEntity?>(null) }
    var editTitleText by remember { mutableStateOf("") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newExpression by remember { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("saved_calculations_screen")
    ) {
        CalqSectionTopBar(
            title = "Saved",
            subtitle = "${savedList.size} saved calculations",
            onOpenMenu = onOpenMenu,
            actions = {
                IconButton(
                    onClick = {
                        newTitle = ""
                        newExpression = ""
                        createError = null
                        showCreateDialog = true
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("add_saved_calculation_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Saved Calculation",
                        tint = colors.keyNumBg
                    )
                }
            }
        )

        HorizontalDivider(color = colors.chassisBorder)

        if (savedList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = colors.onChassisSubtext,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Saved Calculations",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.onChassis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bookmark important calculations from the Calculator or History screen, or tap + to add one directly.",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = colors.onChassisSubtext,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .testTag("saved_calculations_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedList, key = { it.id }) { item ->
                    SavedCalculationCard(
                        item = item,
                        numberFormat = numberFormat,
                        dateLabel = dateFormatter.format(Date(item.timestamp)),
                        onRecall = { onRecallSaved(item) },
                        onEditTitle = {
                            editingItem = item
                            editTitleText = item.title
                        },
                        onDelete = { viewModel.deleteSavedCalculation(item.id) }
                    )
                }
            }
        }
    }

    // Edit title dialog
    editingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = colors.chassisBg,
            titleContentColor = colors.onChassis,
            textContentColor = colors.onChassis,
            title = {
                Text("Edit Title", fontFamily = ChakraPetchFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value = editTitleText,
                    onValueChange = { editTitleText = it },
                    label = { Text("Calculation Title", fontFamily = InterFontFamily) },
                    singleLine = true,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_saved_title_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateTitle(item.id, editTitleText)
                        editingItem = null
                    },
                    modifier = Modifier.testTag("confirm_edit_title_button")
                ) {
                    Text("Save", fontFamily = InterFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("Cancel", fontFamily = InterFontFamily, color = colors.onChassis)
                }
            }
        )
    }

    // Add new saved calculation dialog
    if (showCreateDialog) {
        val liveValidation = remember(newExpression, angleUnit) {
            MathEngine.validateForSaving(newExpression, angleUnit)
        }
        val validPayload = liveValidation as? SaveValidationResult.Valid

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = colors.chassisBg,
            titleContentColor = colors.onChassis,
            textContentColor = colors.onChassis,
            title = {
                Text("New Saved Calculation", fontFamily = ChakraPetchFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title (Optional)", fontFamily = InterFontFamily) },
                        singleLine = true,
                        colors = calqChassisTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_saved_title_input")
                    )
                    OutlinedTextField(
                        value = newExpression,
                        onValueChange = {
                            newExpression = it
                            createError = null
                        },
                        label = { Text("Expression (e.g. 2*pi*5)", fontFamily = InterFontFamily) },
                        singleLine = true,
                        isError = createError != null,
                        colors = calqChassisTextFieldColors(),
                        supportingText = {
                            when {
                                createError != null -> Text(createError!!, fontFamily = InterFontFamily)
                                validPayload != null -> Text(
                                    "= ${NumberFormatter.formatRawString(validPayload.canonicalResult, numberFormat)}",
                                    fontFamily = ChakraPetchFontFamily,
                                    color = colors.keyOpBg
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_saved_expression_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = validPayload != null,
                    onClick = {
                        when (val check = MathEngine.validateForSaving(newExpression, angleUnit)) {
                            is SaveValidationResult.Valid -> {
                                viewModel.saveCalculation(check.expression, check.canonicalResult, newTitle)
                                showCreateDialog = false
                            }
                            is SaveValidationResult.Invalid -> {
                                createError = check.reason
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_create_saved_button")
                ) {
                    Text("Save", fontFamily = InterFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", fontFamily = InterFontFamily, color = colors.onChassis)
                }
            }
        )
    }
}

@Composable
private fun SavedCalculationCard(
    item: SavedCalculationEntity,
    numberFormat: NumberFormatStyle,
    dateLabel: String,
    onRecall: () -> Unit,
    onEditTitle: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalCalqColors.current
    val formattedResult = remember(item.result, numberFormat) {
        NumberFormatter.formatRawString(item.result, numberFormat)
    }

    Surface(
        onClick = onRecall,
        shape = RoundedCornerShape(16.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title.ifBlank { "Saved Calculation" },
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.keyNumBg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = dateLabel,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = colors.screenSubtext.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.expression,
                    fontFamily = ChakraPetchFontFamily,
                    fontSize = 14.sp,
                    color = colors.screenSubtext,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "= $formattedResult",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = colors.screenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onEditTitle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("edit_saved_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit title",
                    tint = colors.keyOpBg,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_saved_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove saved calculation",
                    tint = colors.screenSubtext,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
