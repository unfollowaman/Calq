package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.History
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
import com.example.data.CalculationEntity
import com.example.math.NumberFormatStyle
import com.example.math.NumberFormatter
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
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

@Composable
fun HistoryScreen(
    calculatorViewModel: CalculatorViewModel,
    onOpenMenu: () -> Unit,
    onRecallCalculation: (CalculationEntity) -> Unit,
    onSaveCalculation: (expression: String, result: String, title: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val dateGroups = remember(uiState.persistedHistory) {
        groupHistoryByDate(uiState.persistedHistory)
    }

    var showClearConfirm by remember { mutableStateOf(false) }
    var itemToBookmark by remember { mutableStateOf<CalculationEntity?>(null) }
    var bookmarkTitle by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.chassisBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("history_screen")
    ) {
        CalqSectionTopBar(
            title = "History",
            subtitle = "${uiState.persistedHistory.size} recorded calculations",
            onOpenMenu = onOpenMenu,
            actions = {
                if (uiState.persistedHistory.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("history_clear_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear All History",
                            tint = colors.keyNumBg
                        )
                    }
                }
            }
        )

        HorizontalDivider(color = colors.chassisBorder)

        if (dateGroups.isEmpty()) {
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
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = colors.onChassisSubtext,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Calculation History",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.onChassis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Completed calculations are stored automatically and persist across restarts.",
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
                    .testTag("history_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                dateGroups.forEach { group ->
                    item(key = "header_${group.dateLabel}") {
                        Text(
                            text = group.dateLabel.uppercase(),
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.keyOpBg,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }

                    items(group.items, key = { it.id }) { item ->
                        HistoryEntryCard(
                            item = item,
                            numberFormat = uiState.numberFormat,
                            timeText = timeFormatter.format(Date(item.timestamp)),
                            onRecall = { onRecallCalculation(item) },
                            onSave = {
                                itemToBookmark = item
                                bookmarkTitle = ""
                            },
                            onDelete = { calculatorViewModel.deleteHistoryItem(item.id) }
                        )
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = colors.chassisBg,
            titleContentColor = colors.onChassis,
            textContentColor = colors.onChassis,
            title = {
                Text("Clear Calculation History?", fontFamily = ChakraPetchFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "This removes all entries from History. Saved Calculations will not be affected.",
                    fontFamily = InterFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        calculatorViewModel.clearHistory()
                        showClearConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text("Clear All", fontFamily = InterFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", fontFamily = InterFontFamily, color = colors.onChassis)
                }
            }
        )
    }

    itemToBookmark?.let { entry ->
        AlertDialog(
            onDismissRequest = { itemToBookmark = null },
            containerColor = colors.chassisBg,
            titleContentColor = colors.onChassis,
            textContentColor = colors.onChassis,
            title = {
                Text("Save to Saved Calculations", fontFamily = ChakraPetchFontFamily, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${entry.expression} = ${entry.result}",
                        fontFamily = ChakraPetchFontFamily,
                        fontSize = 14.sp,
                        color = colors.keyOpBg
                    )
                    OutlinedTextField(
                        value = bookmarkTitle,
                        onValueChange = { bookmarkTitle = it },
                        label = { Text("Custom Title (Optional)", fontFamily = InterFontFamily) },
                        singleLine = true,
                        colors = calqChassisTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCalculation(entry.expression, entry.result, bookmarkTitle)
                    itemToBookmark = null
                }) {
                    Text("Save", fontFamily = InterFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToBookmark = null }) {
                    Text("Cancel", fontFamily = InterFontFamily, color = colors.onChassis)
                }
            }
        )
    }
}

@Composable
private fun HistoryEntryCard(
    item: CalculationEntity,
    numberFormat: NumberFormatStyle,
    timeText: String,
    onRecall: () -> Unit,
    onSave: () -> Unit,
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
            .testTag("history_item_${item.id}")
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
                        text = item.expression,
                        fontFamily = ChakraPetchFontFamily,
                        fontSize = 14.sp,
                        color = colors.screenSubtext,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = timeText,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = colors.screenSubtext.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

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

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onSave,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("save_history_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Save calculation",
                    tint = colors.keyOpBg,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_history_item_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete history entry",
                    tint = colors.screenSubtext,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
