package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.data.local.SavedCalculationEntity
import com.example.math.AngleUnit
import com.example.math.MathEngine
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.math.SaveValidationResult
import com.example.ui.components.CalqDialog
import com.example.ui.components.CalqEmptyState
import com.example.ui.components.CalqOutlinedButton
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.TypesetMathText
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.SavedCalculationsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun filterSavedCalculations(
    entries: List<SavedCalculationEntity>,
    query: String,
    numberFormat: NumberFormatStyle = NumberFormatStyle.STANDARD
): List<SavedCalculationEntity> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return entries
    return entries.filter { entry ->
        entry.title.contains(trimmed, ignoreCase = true) ||
            entry.expression.contains(trimmed, ignoreCase = true) ||
            entry.result.contains(trimmed, ignoreCase = true) ||
            NumberFormatter.formatRawString(entry.result, numberFormat).contains(trimmed, ignoreCase = true)
    }
}

@Composable
fun SavedCalculationsScreen(
    viewModel: SavedCalculationsViewModel,
    numberFormat: NumberFormatStyle,
    angleUnit: AngleUnit,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onRecallSaved: (SavedCalculationEntity) -> Unit,
    onDeleteSavedItem: ((SavedCalculationEntity) -> Unit)? = null,
    onShowMessage: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val savedList by viewModel.savedCalculations.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredSavedList = remember(savedList, searchQuery, numberFormat) {
        filterSavedCalculations(savedList, searchQuery, numberFormat)
    }

    var editingItem by remember { mutableStateOf<SavedCalculationEntity?>(null) }
    var editTitleText by remember { mutableStateOf("") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newExpression by remember { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("saved_calculations_screen")
    ) {
        CalqSectionTopBar(
            title = "Saved",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true,
            actions = {
                Surface(
                    onClick = {
                        newTitle = ""
                        newExpression = ""
                        createError = null
                        showCreateDialog = true
                    },
                    shape = CalqShapes.default,
                    color = colors.inverseSurface,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("add_saved_calculation_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Saved Calculation",
                            tint = colors.inverseOnSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        if (savedList.isNotEmpty() || searchQuery.isNotBlank()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search titles, expressions, or results...",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search saved calculations",
                        tint = colors.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("saved_search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear saved search",
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = CalqShapes.md,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = CalqSpacing.pageMargin, vertical = 10.dp)
                    .testTag("saved_search_input")
            )
            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
        }

        if (savedList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CalqEmptyState(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "No saved calculations",
                    subtitle = "Bookmark calculations from the Calculator or History, or add one directly with +.",
                    action = {
                        CalqPrimaryButton(
                            text = "Add calculation",
                            icon = Icons.Default.Add,
                            onClick = {
                                newTitle = ""
                                newExpression = ""
                                createError = null
                                showCreateDialog = true
                            }
                        )
                    }
                )
            }
        } else if (filteredSavedList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CalqEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No matching saved items",
                    subtitle = "No saved calculations match \"$searchQuery\".",
                    action = {
                        CalqOutlinedButton(
                            text = "Clear search",
                            onClick = { searchQuery = "" },
                            borderColor = colors.outlineVariant,
                            testTag = "saved_empty_clear_search_button"
                        )
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .elasticOverscroll(Orientation.Vertical)
                    .testTag("saved_calculations_list"),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(filteredSavedList, key = { _, item -> item.id }) { index, item ->
                    Column(modifier = Modifier.animateItem()) {
                        SavedCalculationRow(
                            item = item,
                            numberFormat = numberFormat,
                            dateLabel = dateFormatter.format(Date(item.timestamp)),
                            onRecall = {
                                tactile?.performHaptic(view, HapticType.TICK)
                                onRecallSaved(item)
                            },
                            onEditTitle = {
                                editingItem = item
                                editTitleText = item.title
                            },
                            onDelete = {
                                tactile?.performHaptic(view, HapticType.TICK)
                                if (onDeleteSavedItem != null) {
                                    onDeleteSavedItem(item)
                                } else {
                                    viewModel.deleteSavedCalculation(item.id)
                                }
                            }
                        )
                        if (index < filteredSavedList.lastIndex) {
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)
                        } else {
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                        }
                    }
                }
            }
        }
    }

    // Edit title dialog
    editingItem?.let { item ->
        CalqDialog(
            title = "Edit title",
            onDismissRequest = { editingItem = null },
            dismissAction = {
                CalqOutlinedButton(
                    text = "Cancel",
                    onClick = { editingItem = null },
                    borderColor = colors.outlineVariant
                )
            },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Save",
                    onClick = {
                        viewModel.updateTitle(item.id, editTitleText)
                        tactile?.performHaptic(view, HapticType.CONFIRM)
                        onShowMessage?.invoke("Title updated")
                        editingItem = null
                    },
                    testTag = "confirm_edit_title_button"
                )
            }
        ) {
            OutlinedTextField(
                value = editTitleText,
                onValueChange = { editTitleText = it },
                label = { Text("Calculation title") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        viewModel.updateTitle(item.id, editTitleText)
                        tactile?.performHaptic(view, HapticType.CONFIRM)
                        onShowMessage?.invoke("Title updated")
                        editingItem = null
                    }
                ),
                shape = CalqShapes.default,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_saved_title_input")
            )
        }
    }

    // Add new saved calculation dialog
    if (showCreateDialog) {
        val liveValidation = remember(newExpression, angleUnit) {
            MathEngine.validateForSaving(newExpression, angleUnit)
        }
        val validPayload = liveValidation as? SaveValidationResult.Valid
        val expressionFocusRequester = remember { FocusRequester() }
        val submitCreate: () -> Unit = {
            when (val check = MathEngine.validateForSaving(newExpression, angleUnit)) {
                is SaveValidationResult.Valid -> {
                    viewModel.saveCalculation(check.expression, check.canonicalResult, newTitle)
                    tactile?.performHaptic(view, HapticType.CONFIRM)
                    onShowMessage?.invoke("Saved calculation")
                    showCreateDialog = false
                }
                is SaveValidationResult.Invalid -> {
                    tactile?.performHaptic(view, HapticType.REJECT)
                    createError = check.reason
                }
            }
        }

        CalqDialog(
            title = "New saved calculation",
            onDismissRequest = { showCreateDialog = false },
            dismissAction = {
                CalqOutlinedButton(
                    text = "Cancel",
                    onClick = { showCreateDialog = false },
                    borderColor = colors.outlineVariant
                )
            },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Save",
                    enabled = validPayload != null,
                    onClick = submitCreate,
                    testTag = "confirm_create_saved_button"
                )
            }
        ) {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Title (optional)") },
                placeholder = { Text("e.g., Circle Circumference") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(
                    onNext = { expressionFocusRequester.requestFocus() }
                ),
                shape = CalqShapes.default,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_saved_title_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = newExpression,
                onValueChange = {
                    newExpression = it
                    createError = null
                },
                label = { Text("Expression") },
                placeholder = { Text("e.g. 2*pi*5") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { submitCreate() }
                ),
                isError = createError != null,
                shape = CalqShapes.default,
                textStyle = CalqMonoTypography.monoMedium.copy(color = colors.onSurface),
                colors = calqChassisTextFieldColors(),
                supportingText = {
                    when {
                        createError != null -> Text(createError!!, color = colors.error)
                        validPayload != null -> Text(
                            text = "= ${NumberFormatter.formatRawString(validPayload.canonicalResult, numberFormat)}",
                            style = CalqMonoTypography.monoSmall,
                            color = colors.primary
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(expressionFocusRequester)
                    .testTag("new_saved_expression_input")
            )
        }
    }
}

@Composable
private fun SavedCalculationRow(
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onRecall)
            .padding(start = CalqSpacing.pageMargin, end = 6.dp, top = 8.dp, bottom = 14.dp)
            .testTag("saved_item_${item.id}")
    ) {
        // Metadata header: "• Title · Date" + Edit + Delete + Filled Bookmark indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary
                )
                Text(
                    text = item.title.ifBlank { "Saved Calculation" },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = "· $dateLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onEditTitle,
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .testTag("edit_saved_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit title",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .testTag("delete_saved_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remove saved calculation",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Expression + Result recall row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            TypesetMathText(
                expression = item.expression,
                enableSubscripts = false,
                style = CalqMonoTypography.monoMedium,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            )
            Text(
                text = "= $formattedResult",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
