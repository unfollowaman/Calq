package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.FormulaLibraryViewModel
import kotlinx.coroutines.launch

@Composable
fun FormulaLibraryScreen(
    viewModel: FormulaLibraryViewModel,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val selectedFormula = uiState.selectedFormula

    BackHandler(enabled = selectedFormula != null) {
        viewModel.closeFormulaDetail()
    }

    Scaffold(
        containerColor = colors.chassisBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("formula_library_screen")
    ) { innerPadding ->
        if (selectedFormula != null) {
            FormulaDetailContent(
                formula = selectedFormula,
                isBookmarked = selectedFormula.id in uiState.bookmarkedIds,
                onBack = { viewModel.closeFormulaDetail() },
                onToggleBookmark = { viewModel.toggleBookmark(selectedFormula.id) },
                onCopy = {
                    clipboardManager.setText(AnnotatedString(selectedFormula.expression))
                    scope.launch {
                        snackbarHostState.showSnackbar("Copied formula to clipboard")
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                CalqSectionTopBar(
                    title = "Formula Library",
                    subtitle = "${uiState.filteredFormulas.size} formulas available offline",
                    onOpenMenu = onOpenMenu,
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleBookmarkedOnly() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("formula_bookmark_filter_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.showBookmarkedOnly) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (uiState.showBookmarkedOnly) "Show all formulas" else "Show bookmarked only",
                                tint = if (uiState.showBookmarkedOnly) colors.keyNumBg else colors.keyOpBg
                            )
                        }
                    }
                )

                HorizontalDivider(color = colors.chassisBorder)

                // Search field
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = {
                        Text(
                            "Search formulas by name or topic...",
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = colors.onChassisSubtext
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    tint = colors.onChassisSubtext
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("formula_search_input")
                )

                // Category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryChip(
                        label = "All",
                        selected = uiState.selectedCategory == null,
                        testTag = "formula_category_ALL",
                        onClick = { viewModel.selectCategory(null) }
                    )
                    FormulaCategory.entries.forEach { category ->
                        CategoryChip(
                            label = category.displayName,
                            selected = uiState.selectedCategory == category,
                            testTag = "formula_category_${category.name}",
                            onClick = { viewModel.selectCategory(category) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.filteredFormulas.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.showBookmarkedOnly) {
                                "No bookmarked formulas match your filter."
                            } else {
                                "No formulas match \"${uiState.searchQuery}\"."
                            },
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = colors.onChassisSubtext
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .widthIn(max = 600.dp)
                            .align(Alignment.CenterHorizontally)
                            .testTag("formula_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.filteredFormulas, key = { it.id }) { entry ->
                            val bookmarked = entry.id in uiState.bookmarkedIds
                            FormulaListItemCard(
                                entry = entry,
                                isBookmarked = bookmarked,
                                onClick = { viewModel.openFormulaDetail(entry) },
                                onToggleBookmark = { viewModel.toggleBookmark(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.keyOpBg else colors.screenBg,
        border = BorderStroke(1.dp, if (selected) colors.keyOpBg else colors.chassisBorder),
        modifier = Modifier
            .height(34.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (selected) Color.White else colors.screenText
            )
        }
    }
}

@Composable
private fun FormulaListItemCard(
    entry: FormulaEntry,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalCalqColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.screenBg,
        border = BorderStroke(1.dp, colors.chassisBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("formula_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.category.displayName.uppercase(),
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = colors.keyOpBg
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.screenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.expression,
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = colors.keyNumBg,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("formula_bookmark_btn_${entry.id}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark formula",
                    tint = if (isBookmarked) colors.keyNumBg else colors.screenSubtext
                )
            }
        }
    }
}

@Composable
private fun FormulaDetailContent(
    formula: FormulaEntry,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("formula_detail_screen")
    ) {
        CalqSectionTopBar(
            title = formula.name,
            subtitle = formula.category.displayName,
            onOpenMenu = null,
            onNavigateBack = onBack,
            actions = {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("formula_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy formula expression",
                        tint = colors.keyOpBg
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("formula_detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark formula",
                        tint = if (isBookmarked) colors.keyNumBg else colors.screenSubtext
                    )
                }
            }
        )

        HorizontalDivider(color = colors.chassisBorder)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Expression display
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "EXPRESSION",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.keyOpBg
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = formula.expression,
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 30.sp,
                            color = colors.screenText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onCopy,
                            border = BorderStroke(1.dp, colors.keyOpBg)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = colors.keyOpBg,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Copy Expression",
                                fontFamily = InterFontFamily,
                                color = colors.keyOpBg
                            )
                        }
                    }
                }
            }

            // Variable definitions
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "VARIABLES",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.keyOpBg
                        )
                        formula.variables.forEach { v ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = v.symbol,
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = colors.keyNumBg,
                                    modifier = Modifier.width(84.dp)
                                )
                                Text(
                                    text = v.description,
                                    fontFamily = InterFontFamily,
                                    fontSize = 14.sp,
                                    color = colors.screenText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Explanation & Units
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.screenBg,
                    border = BorderStroke(1.dp, colors.chassisBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "EXPLANATION",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.keyOpBg
                        )
                        Text(
                            text = formula.explanation,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = colors.screenText
                        )

                        if (!formula.units.isNullOrBlank()) {
                            HorizontalDivider(color = colors.screenSubtext.copy(alpha = 0.2f))
                            Text(
                                text = "TYPICAL UNITS",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                color = colors.keyOpBg
                            )
                            Text(
                                text = formula.units,
                                fontFamily = ChakraPetchFontFamily,
                                fontSize = 13.sp,
                                color = colors.screenSubtext
                            )
                        }
                    }
                }
            }
        }
    }
}
