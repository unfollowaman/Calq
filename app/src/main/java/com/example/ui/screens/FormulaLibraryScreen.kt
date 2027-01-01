package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.data.catalog.FormulaCategory
import com.example.data.catalog.FormulaEntry
import com.example.formula.FormulaSolverRegistry
import com.example.ui.components.CalqChip
import com.example.ui.components.CalqEmptyState
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.TypesetMathText
import com.example.ui.components.elasticOverscroll
import com.example.ui.formula.FormulaCalculatorPanel
import com.example.ui.formula.ReferenceOnlyFormulaBanner
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.formula.examples.FormulaWorkedExample
import com.example.formula.examples.WorkedExampleCatalog
import com.example.formula.share.FormulaShareCardData
import com.example.formula.share.FormulaShareDataBuilder
import com.example.ui.formula.FormulaSharePreviewDialog
import com.example.ui.formula.WorkedExamplesSection
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.calqChassisTextFieldColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.FormulaCalculatorState
import com.example.viewmodel.FormulaLibraryViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FormulaLibraryScreen(
    viewModel: FormulaLibraryViewModel,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onSendToCalculator: ((String) -> Unit)? = null,
    onSendToConverter: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalqColors.current
    val clipboardManager = LocalClipboardManager.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    // Hoisted above AnimatedContent and synced to ViewModel so both detail toggles and
    // top-level drawer switches preserve the exact list scroll offset.
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.savedListScrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.savedListScrollOffset
    )
    LaunchedEffect(listState, viewModel) {
        snapshotFlow { listState.isScrollInProgress }
            .collect { scrolling ->
                if (!scrolling) {
                    viewModel.saveListScrollPosition(
                        index = listState.firstVisibleItemIndex,
                        offset = listState.firstVisibleItemScrollOffset
                    )
                }
            }
    }
    DisposableEffect(listState, viewModel) {
        onDispose {
            viewModel.saveListScrollPosition(
                index = listState.firstVisibleItemIndex,
                offset = listState.firstVisibleItemScrollOffset
            )
        }
    }

    val selectedFormula = uiState.selectedFormula

    BackHandler(enabled = selectedFormula != null) {
        viewModel.closeFormulaDetail()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .displayCutoutPadding()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .testTag("formula_library_screen")
    ) {
        AnimatedContent(
            targetState = selectedFormula,
            contentKey = { it?.id },
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else if (targetState != null && initialState == null) {
                    (fadeIn(tween(CalqMotion.enterDurationMs)) +
                        slideInHorizontally(tween(CalqMotion.enterDurationMs)) { it / 16 }) togetherWith
                        fadeOut(tween(CalqMotion.exitDurationMs))
                } else if (targetState == null && initialState != null) {
                    (fadeIn(tween(CalqMotion.enterDurationMs)) +
                        slideInHorizontally(tween(CalqMotion.enterDurationMs)) { -it / 16 }) togetherWith
                        (fadeOut(tween(CalqMotion.exitDurationMs)) +
                            slideOutHorizontally(tween(CalqMotion.exitDurationMs)) { it / 16 })
                } else {
                    fadeIn(tween(CalqMotion.enterDurationMs)) togetherWith
                        fadeOut(tween(CalqMotion.exitDurationMs))
                }
            },
            label = "formulaListDetail",
            modifier = Modifier
                .fillMaxSize()
                .testTag("formula_detail_content_host")
        ) { activeFormula ->
            if (activeFormula != null) {
                FormulaDetailContent(
                    formula = activeFormula,
                    calculatorState = uiState.calculatorState,
                    isBookmarked = activeFormula.id in uiState.bookmarkedIds,
                    reducedMotion = reducedMotion,
                    onBack = { viewModel.closeFormulaDetail() },
                    onToggleBookmark = { viewModel.toggleBookmark(activeFormula.id) },
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(activeFormula.expression))
                        tactile?.performHaptic(view, HapticType.CONFIRM)
                    },
                    onSelectMode = { viewModel.selectCalculatorMode(it) },
                    onSelectAngleUnit = { viewModel.selectAngleUnit(it) },
                    onScalarChange = { id, value -> viewModel.onScalarInputChanged(id, value) },
                    onInputUnitChange = { id, unit -> viewModel.onInputUnitChanged(id, unit) },
                    onOutputUnitChange = { id, unit -> viewModel.onOutputUnitChanged(id, unit) },
                    onListRowChange = { id, idx, value -> viewModel.onListRowChanged(id, idx, value) },
                    onListAddRow = { id -> viewModel.addListRow(id) },
                    onListRemoveRow = { id, idx -> viewModel.removeListRow(id, idx) },
                    onListPasteBulk = { id, text -> viewModel.pasteListBulk(id, text) },
                    onPairedRowChange = { id, idx, x, y -> viewModel.onPairedRowChanged(id, idx, x, y) },
                    onPairedAddRow = { id -> viewModel.addPairedRow(id) },
                    onPairedRemoveRow = { id, idx -> viewModel.removePairedRow(id, idx) },
                    onPairedPasteBulk = { id, text -> viewModel.pastePairedBulk(id, text) },
                    onCalculate = {
                        tactile?.performHaptic(view, HapticType.CONFIRM)
                        viewModel.calculateFormula()
                    },
                    onClear = {
                        tactile?.performHaptic(view, HapticType.KEY_PRESS)
                        viewModel.clearCalculatorInputs()
                    },
                    examples = WorkedExampleCatalog.forFormula(activeFormula.id),
                    isExamplesExpanded = uiState.isExamplesExpanded,
                    selectedExampleId = uiState.selectedExampleId,
                    lastLoadedExampleId = uiState.lastLoadedExampleId,
                    onToggleExamplesExpanded = { viewModel.toggleExamplesExpanded() },
                    onSelectExample = { viewModel.selectWorkedExample(it) },
                    onTryExample = { ex ->
                        tactile?.performHaptic(view, HapticType.CONFIRM)
                        viewModel.applyWorkedExampleToCalculator(ex)
                    },
                    onSendToCalculator = onSendToCalculator,
                    onSendToConverter = onSendToConverter
                )
            } else {
                FormulaListContent(
                    uiState = uiState,
                    listState = listState,
                    reducedMotion = reducedMotion,
                    onOpenMenu = onOpenMenu,
                    onNavigateBack = onNavigateBack,
                    onToggleBookmarkedOnly = {
                        tactile?.performHaptic(view, HapticType.TOGGLE)
                        viewModel.toggleBookmarkedOnly()
                    },
                    onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                    onApplySuggestion = { viewModel.applySearchSuggestion(it) },
                    onClearSearch = { viewModel.clearSearch() },
                    onSelectCategory = { viewModel.selectCategory(it) },
                    onOpenDetail = { viewModel.openFormulaDetail(it) },
                    onToggleBookmark = { viewModel.toggleBookmark(it) }
                )
            }
        }
    }
}

@Composable
private fun FormulaListContent(
    uiState: com.example.viewmodel.FormulaLibraryUiState,
    listState: LazyListState,
    reducedMotion: Boolean,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)?,
    onToggleBookmarkedOnly: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onApplySuggestion: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSelectCategory: (FormulaCategory?) -> Unit,
    onOpenDetail: (FormulaEntry) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val colors = LocalCalqColors.current
    val focusManager = LocalFocusManager.current
    val filterTint by animateColorAsState(
        targetValue = if (uiState.showBookmarkedOnly) colors.primary else colors.onSurface,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.exitDurationMs),
        label = "bookmarkFilterTint"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        CalqSectionTopBar(
            title = "Formula Library",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true,
            actions = {
                IconButton(
                    onClick = onToggleBookmarkedOnly,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("formula_bookmark_filter_button")
                ) {
                    Icon(
                        imageVector = if (uiState.showBookmarkedOnly) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (uiState.showBookmarkedOnly) "Show all formulas" else "Show bookmarked only",
                        tint = filterTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        )

        // Stitch Search Field (12dp rounded, surfaceContainerLowest, 1dp outlineVariant)
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = {
                Text(
                    text = "Search name, symbol, unit, or concept...",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                        onClick = onClearSearch,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("formula_search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            singleLine = true,
            shape = CalqShapes.md,
            colors = calqChassisTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalqSpacing.pageMargin, vertical = 10.dp)
                .testTag("formula_search_input")
        )

        // Calm, actionable "Did you mean...?" spelling suggestion (non-interruptive)
        val correction = uiState.searchCorrection
        AnimatedVisibility(
            visible = correction != null && uiState.filteredFormulas.isNotEmpty() && uiState.searchQuery.isNotBlank(),
            enter = if (reducedMotion) EnterTransition.None else expandVertically(tween(CalqMotion.microDurationMs)) + fadeIn(tween(CalqMotion.microDurationMs)),
            exit = if (reducedMotion) ExitTransition.None else shrinkVertically(tween(CalqMotion.microDurationMs)) + fadeOut(tween(CalqMotion.microDurationMs))
        ) {
            if (correction != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CalqSpacing.pageMargin)
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                        .clickable(role = Role.Button) { onApplySuggestion(correction.queryText) }
                        .padding(vertical = 4.dp)
                        .testTag("formula_search_did_you_mean"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Did you mean",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "${correction.displayLabel}?",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Stitch Category Filter Chips (>= 48dp touch targets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .elasticOverscroll(Orientation.Horizontal, maxStretch = 40.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = CalqSpacing.pageMargin),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalqChip(
                label = "All",
                selected = uiState.selectedCategory == null,
                testTag = "formula_category_ALL",
                onClick = { onSelectCategory(null) }
            )
            uiState.categories.forEach { category ->
                CalqChip(
                    label = category.displayName,
                    selected = uiState.selectedCategory == category,
                    testTag = "formula_category_${category.name}",
                    onClick = { onSelectCategory(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

        if (uiState.filteredFormulas.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = CalqSpacing.pageMargin)
                    .testTag("formula_empty_state"),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CalqEmptyState(
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    title = if (uiState.showBookmarkedOnly) "No bookmarked formulas" else "No matching formulas",
                    subtitle = when {
                        uiState.showBookmarkedOnly -> "Tap the bookmark icon on any formula to pin it for quick access."
                        uiState.hasMatchesOutsideCategory && uiState.selectedCategory != null ->
                            "No matches in ${uiState.selectedCategory.displayName}, but matches exist in other categories."
                        else -> "Try a formula name, symbol (like πr²), unit (like kg/m³), or clear your search."
                    }
                )

                if (!uiState.showBookmarkedOnly && uiState.searchQuery.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (correction != null) {
                        OutlinedButton(
                            onClick = { onApplySuggestion(correction.queryText) },
                            shape = CalqShapes.default,
                            border = BorderStroke(CalqSpacing.divider, colors.primary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                            modifier = Modifier
                                .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                .testTag("formula_empty_suggestion_button")
                        ) {
                            Text(
                                text = "Did you mean ${correction.displayLabel}?",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.hasMatchesOutsideCategory && uiState.selectedCategory != null) {
                            OutlinedButton(
                                onClick = { onSelectCategory(null) },
                                shape = CalqShapes.default,
                                border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                    .testTag("formula_empty_search_all_button")
                            ) {
                                Text(
                                    text = "Search all categories",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onClearSearch,
                            shape = CalqShapes.default,
                            border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                            modifier = Modifier
                                .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                .testTag("formula_empty_clear_search_button")
                        ) {
                            Text(
                                text = "Clear search",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .elasticOverscroll(Orientation.Vertical)
                    .testTag("formula_list"),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(uiState.filteredFormulas, key = { _, entry -> entry.id }) { index, entry ->
                    val bookmarked = entry.id in uiState.bookmarkedIds
                    val matchedTokens = uiState.matchedTokensByFormulaId[entry.id].orEmpty()
                    Column(modifier = Modifier.animateItem()) {
                        FormulaListRow(
                            entry = entry,
                            isBookmarked = bookmarked,
                            matchedTokens = matchedTokens,
                            reducedMotion = reducedMotion,
                            onClick = { onOpenDetail(entry) },
                            onToggleBookmark = { onToggleBookmark(entry.id) }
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

@Composable
private fun FormulaListRow(
    entry: FormulaEntry,
    isBookmarked: Boolean,
    matchedTokens: Set<String>,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val bookmarkScale = remember { Animatable(1f) }
    val bookmarkTint by animateColorAsState(
        targetValue = if (isBookmarked) colors.primary else colors.onSurfaceVariant,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.exitDurationMs),
        label = "formulaRowBookmarkTint"
    )
    val highlightedTitle = remember(entry.name, matchedTokens, colors.primary) {
        buildHighlightedTitle(entry.name, matchedTokens, colors.primary)
    }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = entry.category.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                if (FormulaSolverRegistry.isExecutable(entry.id)) {
                    Text(
                        text = "· CALC",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = highlightedTitle,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            TypesetMathText(
                expression = entry.expression,
                style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = {
                val willBookmark = !isBookmarked
                tactile?.performHaptic(view, HapticType.TOGGLE)
                onToggleBookmark()
                if (willBookmark && !reducedMotion) {
                    scope.launch {
                        bookmarkScale.snapTo(1f)
                        bookmarkScale.animateTo(1.16f, tween(80))
                        bookmarkScale.animateTo(1f, tween(110))
                    }
                }
            },
            modifier = Modifier
                .size(CalqSpacing.touchTarget)
                .testTag("formula_bookmark_btn_${entry.id}")
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark formula",
                tint = bookmarkTint,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = bookmarkScale.value
                        scaleY = bookmarkScale.value
                    }
            )
        }
    }
}

@Composable
private fun FormulaDetailContent(
    formula: FormulaEntry,
    calculatorState: FormulaCalculatorState,
    isBookmarked: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onSelectMode: (String) -> Unit,
    onSelectAngleUnit: (com.example.data.catalog.AngleUnit) -> Unit,
    onScalarChange: (String, String) -> Unit,
    onInputUnitChange: (String, String) -> Unit,
    onOutputUnitChange: (String, String) -> Unit,
    onListRowChange: (String, Int, String) -> Unit,
    onListAddRow: (String) -> Unit,
    onListRemoveRow: (String, Int) -> Unit,
    onListPasteBulk: (String, String) -> String?,
    onPairedRowChange: (String, Int, String, String) -> Unit,
    onPairedAddRow: (String) -> Unit,
    onPairedRemoveRow: (String, Int) -> Unit,
    onPairedPasteBulk: (String, String) -> String?,
    onCalculate: () -> Unit,
    onClear: () -> Unit,
    examples: List<FormulaWorkedExample>,
    isExamplesExpanded: Boolean,
    selectedExampleId: String?,
    lastLoadedExampleId: String?,
    onToggleExamplesExpanded: () -> Unit,
    onSelectExample: (String) -> Unit,
    onTryExample: (FormulaWorkedExample) -> Unit,
    onSendToCalculator: ((String) -> Unit)? = null,
    onSendToConverter: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var copied by remember(formula.id) { mutableStateOf(false) }
    var shareCardData by remember(formula.id) { mutableStateOf<FormulaShareCardData?>(null) }
    val bookmarkScale = remember(formula.id) { Animatable(1f) }
    val duration = if (reducedMotion) 0 else CalqMotion.exitDurationMs

    val bookmarkBorderColor by animateColorAsState(
        targetValue = if (isBookmarked) colors.primary else colors.gridBorder,
        animationSpec = tween(durationMillis = duration),
        label = "detailBookmarkBorder"
    )
    val bookmarkContentColor by animateColorAsState(
        targetValue = if (isBookmarked) colors.primary else colors.onSurface,
        animationSpec = tween(durationMillis = duration),
        label = "detailBookmarkContent"
    )

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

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
            strongDivider = true,
            actions = {
                IconButton(
                    onClick = {
                        tactile?.performHaptic(view, HapticType.KEY_PRESS)
                        shareCardData = FormulaShareDataBuilder.build(
                            formula = formula,
                            calculatorState = calculatorState
                        )
                    },
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("formula_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share formula image",
                        tint = colors.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .elasticOverscroll(Orientation.Vertical)
                .testTag("formula_detail_list"),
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
                    TypesetMathText(
                        expression = formula.expression,
                        style = CalqMonoTypography.monoLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }

            // Action Row: Copy Formula (inline Copy -> Copied confirmation) + Bookmark
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onCopy()
                            copied = true
                        },
                        shape = CalqShapes.default,
                        border = BorderStroke(CalqSpacing.divider, if (copied) colors.primary else colors.gridBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (copied) colors.primary else colors.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("formula_copy_button")
                    ) {
                        AnimatedContent(
                            targetState = copied,
                            transitionSpec = {
                                if (reducedMotion) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(tween(CalqMotion.microDurationMs)) togetherWith
                                        fadeOut(tween(CalqMotion.microDurationMs))
                                }
                            },
                            label = "formulaCopyState"
                        ) { isCopied ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCopied) "Copied" else "Copy formula",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val willBookmark = !isBookmarked
                            tactile?.performHaptic(view, HapticType.TOGGLE)
                            onToggleBookmark()
                            if (willBookmark && !reducedMotion) {
                                scope.launch {
                                    bookmarkScale.snapTo(1f)
                                    bookmarkScale.animateTo(1.16f, tween(80))
                                    bookmarkScale.animateTo(1f, tween(110))
                                }
                            }
                        },
                        shape = CalqShapes.default,
                        border = BorderStroke(CalqSpacing.divider, bookmarkBorderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = bookmarkContentColor
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("formula_detail_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    scaleX = bookmarkScale.value
                                    scaleY = bookmarkScale.value
                                }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBookmarked) "Saved" else "Bookmark",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Interactive Calculator (T1/T2/T3) or Reference-Only Banner (T4)
            item {
                if (FormulaSolverRegistry.isExecutable(formula.id) &&
                    calculatorState.formulaId == formula.id &&
                    calculatorState.spec != null
                ) {
                    FormulaCalculatorPanel(
                        formula = formula,
                        state = calculatorState,
                        onSelectMode = onSelectMode,
                        onSelectAngleUnit = onSelectAngleUnit,
                        onScalarChange = onScalarChange,
                        onInputUnitChange = onInputUnitChange,
                        onOutputUnitChange = onOutputUnitChange,
                        onListRowChange = onListRowChange,
                        onListAddRow = onListAddRow,
                        onListRemoveRow = onListRemoveRow,
                        onListPasteBulk = onListPasteBulk,
                        onPairedRowChange = onPairedRowChange,
                        onPairedAddRow = onPairedAddRow,
                        onPairedRemoveRow = onPairedRemoveRow,
                        onPairedPasteBulk = onPairedPasteBulk,
                        onCalculate = onCalculate,
                        onClear = onClear,
                        onSendToCalculator = onSendToCalculator,
                        onSendToConverter = onSendToConverter
                    )
                } else {
                    ReferenceOnlyFormulaBanner()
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
                                    TypesetMathText(
                                        expression = v.symbol,
                                        style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primary,
                                        modifier = Modifier
                                            .widthIn(min = 72.dp, max = 112.dp)
                                            .padding(end = 12.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "Typical units",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant
                                )
                                Text(
                                    text = formula.units,
                                    style = CalqMonoTypography.monoSmall,
                                    color = colors.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (formula.conditions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "CONDITIONS & DOMAIN",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        formula.conditions.forEach { cond ->
                            Text(
                                text = "• $cond",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    if (formula.specialCases.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "SPECIAL CASES",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        formula.specialCases.forEach { sc ->
                            Text(
                                text = "• $sc",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Phase 3: Worked Examples Section (collapsible, preserves above-the-fold layout)
            if (examples.isNotEmpty()) {
                item {
                    WorkedExamplesSection(
                        examples = examples,
                        isExpanded = isExamplesExpanded,
                        selectedExampleId = selectedExampleId,
                        lastLoadedExampleId = lastLoadedExampleId,
                        reducedMotion = reducedMotion,
                        onToggleExpanded = onToggleExamplesExpanded,
                        onSelectExample = onSelectExample,
                        onTryExample = onTryExample
                    )
                }
            }
        }
    }

    shareCardData?.let { data ->
        FormulaSharePreviewDialog(
            cardData = data,
            onDismiss = { shareCardData = null }
        )
    }
}

/**
 * Restrained inline highlighting for exact or prefix-matched query tokens inside a formula title.
 * Preserves CALQ's editorial look without heavy background pills or complex rich-text parsing.
 */
private fun buildHighlightedTitle(
    title: String,
    matchedTokens: Set<String>,
    highlightColor: androidx.compose.ui.graphics.Color
): AnnotatedString {
    if (matchedTokens.isEmpty()) return AnnotatedString(title)
    val meaningful = matchedTokens.filter { it.length >= 2 }
    if (meaningful.isEmpty()) return AnnotatedString(title)

    val lowerTitle = title.lowercase()
    return buildAnnotatedString {
        append(title)
        for (token in meaningful) {
            var searchFrom = 0
            while (searchFrom < lowerTitle.length) {
                val idx = lowerTitle.indexOf(token, startIndex = searchFrom)
                if (idx < 0) break
                val startOk = idx == 0 || !lowerTitle[idx - 1].isLetterOrDigit()
                if (startOk) {
                    val endIdx = (idx + token.length).coerceAtMost(title.length)
                    addStyle(
                        style = SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold),
                        start = idx,
                        end = endIdx
                    )
                }
                searchFrom = idx + token.length
            }
        }
    }
}

