package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FormulaCategory
import com.example.data.FormulaEntry
import com.example.ui.components.CalqChip
import com.example.ui.components.CalqEmptyState
import com.example.ui.components.CalqOutlinedButton
import com.example.ui.components.CalqPrimaryButton
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.viewmodel.FormulaLibraryViewModel
import kotlinx.coroutines.launch

@Composable
fun FormulaLibraryScreen(
    viewModel: FormulaLibraryViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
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
        containerColor = colors.background,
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
                    onOpenMenu = onOpenMenu,
                    onNavigateBack = onNavigateBack,
                    strongDivider = true,
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleBookmarkedOnly() },
                            modifier = Modifier
                                .size(CalqSpacing.touchTarget)
                                .testTag("formula_bookmark_filter_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.showBookmarkedOnly) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (uiState.showBookmarkedOnly) "Show all formulas" else "Show bookmarked only",
                                tint = if (uiState.showBookmarkedOnly) colors.primary else colors.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                )

                // Stitch Search Field (12dp rounded, surfaceContainerLowest, 1dp outlineVariant)
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = {
                        Text(
                            text = "Search formulas by name or symbol...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = colors.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.onSearchQueryChanged("") },
                                modifier = Modifier.size(CalqSpacing.touchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    tint = colors.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CalqShapes.md,
                    colors = calqChassisTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CalqSpacing.pageMargin, vertical = 12.dp)
                        .testTag("formula_search_input")
                )

                // Stitch Category Filter Chips (>= 48dp touch targets)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = CalqSpacing.pageMargin),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalqChip(
                        label = "All",
                        selected = uiState.selectedCategory == null,
                        testTag = "formula_category_ALL",
                        onClick = { viewModel.selectCategory(null) }
                    )
                    FormulaCategory.entries.forEach { category ->
                        CalqChip(
                            label = category.displayName,
                            selected = uiState.selectedCategory == category,
                            testTag = "formula_category_${category.name}",
                            onClick = { viewModel.selectCategory(category) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

                if (uiState.filteredFormulas.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CalqEmptyState(
                            icon = Icons.AutoMirrored.Outlined.MenuBook,
                            title = if (uiState.showBookmarkedOnly) "No bookmarked formulas" else "No matching formulas",
                            subtitle = if (uiState.showBookmarkedOnly) {
                                "Tap the bookmark icon on any formula to pin it for quick access."
                            } else {
                                "Try a different keyword or select another category."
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
                            .testTag("formula_list"),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(uiState.filteredFormulas, key = { _, entry -> entry.id }) { index, entry ->
                            val bookmarked = entry.id in uiState.bookmarkedIds
                            FormulaListRow(
                                entry = entry,
                                isBookmarked = bookmarked,
                                onClick = { viewModel.openFormulaDetail(entry) },
                                onToggleBookmark = { viewModel.toggleBookmark(entry.id) }
                            )
                            if (index < uiState.filteredFormulas.lastIndex) {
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
}

@Composable
private fun FormulaListRow(
    entry: FormulaEntry,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalCalqColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = CalqSpacing.pageMargin, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("formula_card_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.category.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = entry.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.expression,
                style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier
                .size(CalqSpacing.touchTarget)
                .testTag("formula_bookmark_btn_${entry.id}")
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark formula",
                tint = if (isBookmarked) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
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
            .background(colors.background)
            .testTag("formula_detail_screen")
    ) {
        CalqSectionTopBar(
            title = "${formula.category.displayName} · Detail",
            onOpenMenu = null,
            onNavigateBack = onBack,
            strongDivider = true
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(CalqSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = formula.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface
                )
            }

            // Stitch Monospace Equation Box
            item {
                Surface(
                    shape = CalqShapes.md,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formula.expression,
                        style = CalqMonoTypography.monoLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }

            // Variables Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "VARIABLES",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Surface(
                        shape = CalqShapes.md,
                        color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            formula.variables.forEachIndexed { idx, v ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = v.symbol,
                                        style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primary,
                                        modifier = Modifier.width(84.dp)
                                    )
                                    Text(
                                        text = v.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (idx < formula.variables.lastIndex) {
                                    HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Explanation & Units Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "EXPLANATION",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = formula.explanation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface
                    )

                    if (!formula.units.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = CalqShapes.default,
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Typical units",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant
                                )
                                Text(
                                    text = formula.units,
                                    style = CalqMonoTypography.monoSmall,
                                    color = colors.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Action Row: Copy Formula + Bookmark
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CalqPrimaryButton(
                        text = "Copy formula",
                        icon = Icons.Outlined.ContentCopy,
                        onClick = onCopy,
                        testTag = "formula_copy_button",
                        modifier = Modifier.weight(1f)
                    )
                    CalqOutlinedButton(
                        text = if (isBookmarked) "Saved" else "Bookmark",
                        icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        onClick = onToggleBookmark,
                        borderColor = if (isBookmarked) colors.primary else colors.gridBorder,
                        contentColor = if (isBookmarked) colors.primary else colors.onSurface,
                        testTag = "formula_detail_bookmark_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
