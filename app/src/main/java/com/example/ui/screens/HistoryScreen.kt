package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.data.local.CalculationEntity
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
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
import com.example.viewmodel.CalculatorViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HistoryDateGroup(
    val dateLabel: String,
    val items: List<CalculationEntity>
)

fun groupHistoryByDate(
    entries: List<CalculationEntity>,
    nowMillis: Long = System.currentTimeMillis()
): List<HistoryDateGroup> {
    if (entries.isEmpty()) return emptyList()

    val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val yesterdayCal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    val grouped = linkedMapOf<String, MutableList<CalculationEntity>>()
    for (entry in entries) {
        val entryCal = Calendar.getInstance().apply { timeInMillis = entry.timestamp }
        val label = when {
            isSameDay(entryCal, todayCal) -> "Today"
            isSameDay(entryCal, yesterdayCal) -> "Yesterday"
            else -> dateFormatter.format(Date(entry.timestamp))
        }
        grouped.getOrPut(label) { mutableListOf() }.add(entry)
    }
    return grouped.map { (label, list) -> HistoryDateGroup(label, list) }
}

private fun isSameDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

fun filterHistoryEntries(
    entries: List<CalculationEntity>,
    query: String
): List<CalculationEntity> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return entries
    return entries.filter { entry ->
        entry.expression.contains(trimmed, ignoreCase = true) ||
            entry.result.contains(trimmed, ignoreCase = true)
    }
}

@Composable
fun HistoryScreen(
    calculatorViewModel: CalculatorViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onRecallCalculation: (CalculationEntity) -> Unit,
    onSaveCalculation: (expression: String, result: String, title: String) -> Unit,
    onDeleteHistoryItem: ((CalculationEntity) -> Unit)? = null,
    onShowMessage: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val historyEntries by calculatorViewModel.historyEntries.collectAsStateWithLifecycle()
    val numberFormat by calculatorViewModel.numberFormat.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredHistory = remember(historyEntries, searchQuery) {
        filterHistoryEntries(historyEntries, searchQuery)
    }
    val dateGroups = remember(filteredHistory) {
        groupHistoryByDate(filteredHistory)
    }

    var showClearConfirm by remember { mutableStateOf(false) }
    var itemToBookmark by remember { mutableStateOf<CalculationEntity?>(null) }
    var bookmarkTitle by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("history_screen")
    ) {
        CalqSectionTopBar(
            title = "History",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true,
            actions = {
                if (historyEntries.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("history_clear_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear All History",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        )

        if (historyEntries.isNotEmpty() || searchQuery.isNotBlank()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search expressions or results...",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search history",
                        tint = colors.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("history_search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear history search",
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
                    .testTag("history_search_input")
            )
            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
        }

        if (historyEntries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CalqEmptyState(
                    icon = Icons.Outlined.History,
                    title = "No calculation history",
                    subtitle = "Completed calculations appear here automatically and stay saved across restarts."
                )
            }
        } else if (dateGroups.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CalqEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No matching history",
                    subtitle = "No history entries match \"$searchQuery\".",
                    action = {
                        CalqOutlinedButton(
                            text = "Clear search",
                            onClick = { searchQuery = "" },
                            borderColor = colors.outlineVariant,
                            testTag = "history_empty_clear_search_button"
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
                    .testTag("history_list"),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                dateGroups.forEach { group ->
                    item(key = "header_${group.dateLabel}") {
                        Column(modifier = Modifier.animateItem()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.surfaceContainerLow)
                                    .padding(horizontal = CalqSpacing.pageMargin, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = group.dateLabel.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = colors.onSurfaceVariant
                                )
                                Text(
                                    text = "${group.items.size}",
                                    style = CalqMonoTypography.monoSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                        }
                    }

                    itemsIndexed(group.items, key = { _, item -> item.id }) { index, item ->
                        Column(modifier = Modifier.animateItem()) {
                            HistoryRedesignedRow(
                                item = item,
                                numberFormat = numberFormat,
                                timeText = timeFormatter.format(Date(item.timestamp)),
                                onRecall = {
                                    if (item.expression.isNotBlank() && item.result.isNotBlank()) {
                                        tactile?.performHaptic(view, HapticType.TICK)
                                        onRecallCalculation(item)
                                    }
                                },
                                onCopy = { formatted ->
                                    clipboard.setText(AnnotatedString(formatted))
                                    tactile?.performHaptic(view, HapticType.CONFIRM)
                                    onShowMessage?.invoke("Copied $formatted")
                                },
                                onSave = {
                                    itemToBookmark = item
                                    bookmarkTitle = ""
                                },
                                onDelete = {
                                    tactile?.performHaptic(view, HapticType.TICK)
                                    if (onDeleteHistoryItem != null) {
                                        onDeleteHistoryItem(item)
                                    } else {
                                        calculatorViewModel.deleteHistoryItem(item.id)
                                    }
                                }
                            )
                            if (index < group.items.lastIndex) {
                                HorizontalDivider(
                                    thickness = CalqSpacing.divider,
                                    color = colors.outlineVariant,
                                    modifier = Modifier.padding(horizontal = CalqSpacing.pageMargin)
                                )
                            } else {
                                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        CalqDialog(
            title = "Clear history?",
            onDismissRequest = { showClearConfirm = false },
            dismissAction = {
                CalqOutlinedButton(
                    text = "Cancel",
                    onClick = { showClearConfirm = false },
                    borderColor = colors.outlineVariant
                )
            },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Clear all",
                    onClick = {
                        calculatorViewModel.clearHistory()
                        showClearConfirm = false
                    },
                    testTag = "confirm_clear_history_button"
                )
            }
        ) {
            Text(
                text = "This removes all recorded entries from History. Saved Calculations will not be affected.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
    }

    itemToBookmark?.let { entry ->
        CalqDialog(
            title = "Save calculation",
            onDismissRequest = { itemToBookmark = null },
            dismissAction = {
                CalqOutlinedButton(
                    text = "Cancel",
                    onClick = { itemToBookmark = null },
                    borderColor = colors.outlineVariant
                )
            },
            confirmAction = {
                CalqPrimaryButton(
                    text = "Save",
                    onClick = {
                        onSaveCalculation(entry.expression, entry.result, bookmarkTitle)
                        itemToBookmark = null
                    }
                )
            }
        ) {
            Surface(
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                TypesetMathText(
                    expression = "${entry.expression} = ${entry.result}",
                    enableSubscripts = false,
                    style = CalqMonoTypography.monoMedium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = bookmarkTitle,
                onValueChange = { bookmarkTitle = it },
                label = { Text("Title (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onSaveCalculation(entry.expression, entry.result, bookmarkTitle)
                        itemToBookmark = null
                    }
                ),
                shape = CalqShapes.default,
                colors = calqChassisTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Stitch Redesigned History Row (history_redesigned/code.html):
 * Stacked monospace expression above right-aligned bold Mulish result with primary `=`,
 * plus accessible 48dp bookmark and delete actions.
 */
@Composable
private fun HistoryRedesignedRow(
    item: CalculationEntity,
    numberFormat: NumberFormatStyle,
    timeText: String,
    onRecall: () -> Unit,
    onCopy: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalCalqColors.current
    val formattedResult = remember(item.result, numberFormat) {
        NumberFormatter.formatRawString(item.result, numberFormat)
    }
    var copied by remember(item.id) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(1400L)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onRecall)
            .padding(start = CalqSpacing.pageMargin, end = 6.dp, top = 12.dp, bottom = 10.dp)
            .testTag("history_item_${item.id}")
    ) {
        // Top row: timestamp + expression + inline utility actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 6.dp, end = 6.dp)
            ) {
                Text(
                    text = timeText,
                    style = CalqMonoTypography.monoSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.75f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                TypesetMathText(
                    expression = item.expression,
                    enableSubscripts = false,
                    style = CalqMonoTypography.monoMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = {
                    if (formattedResult.isNotBlank()) {
                        onCopy(formattedResult)
                        copied = true
                    }
                },
                enabled = formattedResult.isNotBlank(),
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .testTag("copy_history_item_${item.id}")
            ) {
                Icon(
                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    contentDescription = if (copied) "Result copied" else "Copy result",
                    tint = if (copied) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onSave,
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .testTag("save_history_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Save calculation",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(CalqSpacing.touchTarget)
                    .testTag("delete_history_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete history entry",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom row: right-aligned primary '=' + bold Mulish result
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "=",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formattedResult,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = colors.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
