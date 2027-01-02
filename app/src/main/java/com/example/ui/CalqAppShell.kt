package com.example.ui

import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.FormulaLibraryScreen
import com.example.ui.screens.GraphingScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.SavedCalculationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UnitConverterCategoryScreen
import com.example.ui.screens.UnitConverterScreen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.BuildConfig
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.audio.TactileFeedbackManager
import com.example.data.local.CalculationEntity
import com.example.data.local.SavedCalculationEntity
import com.example.math.ConversionCategory
import com.example.navigation.CalqRoutes
import com.example.navigation.DrawerDestination
import com.example.navigation.DrawerSection
import com.example.ui.components.CalqHamburgerCloseIcon
import com.example.ui.components.CalqLogo
import com.example.ui.components.CalqLogoSizes
import com.example.ui.components.LocalIsDrawerOpen
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.PendingUndoBatch
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.launch

@Composable
fun CalqAppShell(
    calculatorViewModel: CalculatorViewModel,
    settingsViewModel: SettingsViewModel,
    viewModelFactory: ViewModelProvider.Factory,
    viewModelStoreOwner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
    },
    modifier: Modifier = Modifier
) {
    val viewModelProvider = remember(viewModelStoreOwner, viewModelFactory) {
        ViewModelProvider(viewModelStoreOwner, viewModelFactory)
    }
    CalqAppShellContent(
        calculatorViewModel = calculatorViewModel,
        settingsViewModel = settingsViewModel,
        resolveSavedCalculationsViewModel = remember(viewModelProvider) {
            { viewModelProvider[SavedCalculationsViewModel::class.java] }
        },
        resolveUnitConverterViewModel = remember(viewModelProvider) {
            { viewModelProvider[UnitConverterViewModel::class.java] }
        },
        resolveFormulaLibraryViewModel = remember(viewModelProvider) {
            { viewModelProvider[FormulaLibraryViewModel::class.java] }
        },
        resolveGraphingViewModel = remember(viewModelProvider) {
            { viewModelProvider[GraphingViewModel::class.java] }
        },
        resolveMatrixViewModel = remember(viewModelProvider) {
            { viewModelProvider[MatrixViewModel::class.java] }
        },
        modifier = modifier
    )
}

@Composable
fun CalqAppShell(
    calculatorViewModel: CalculatorViewModel,
    settingsViewModel: SettingsViewModel,
    savedCalculationsViewModel: SavedCalculationsViewModel,
    unitConverterViewModel: UnitConverterViewModel,
    formulaLibraryViewModel: FormulaLibraryViewModel,
    graphingViewModel: GraphingViewModel,
    matrixViewModel: MatrixViewModel,
    modifier: Modifier = Modifier
) {
    CalqAppShellContent(
        calculatorViewModel = calculatorViewModel,
        settingsViewModel = settingsViewModel,
        resolveSavedCalculationsViewModel = remember(savedCalculationsViewModel) {
            { savedCalculationsViewModel }
        },
        resolveUnitConverterViewModel = remember(unitConverterViewModel) {
            { unitConverterViewModel }
        },
        resolveFormulaLibraryViewModel = remember(formulaLibraryViewModel) {
            { formulaLibraryViewModel }
        },
        resolveGraphingViewModel = remember(graphingViewModel) {
            { graphingViewModel }
        },
        resolveMatrixViewModel = remember(matrixViewModel) {
            { matrixViewModel }
        },
        modifier = modifier
    )
}

@Composable
private fun CalqAppShellContent(
    calculatorViewModel: CalculatorViewModel,
    settingsViewModel: SettingsViewModel,
    resolveSavedCalculationsViewModel: () -> SavedCalculationsViewModel,
    resolveUnitConverterViewModel: () -> UnitConverterViewModel,
    resolveFormulaLibraryViewModel: () -> FormulaLibraryViewModel,
    resolveGraphingViewModel: () -> GraphingViewModel,
    resolveMatrixViewModel: () -> MatrixViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val colors = LocalCalqColors.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingConverterValue by rememberSaveable { mutableStateOf<String?>(null) }

    val historyUndoBatch = remember { PendingUndoBatch<CalculationEntity, Long> { it.id } }
    val savedUndoBatch = remember { PendingUndoBatch<SavedCalculationEntity, Long> { it.id } }

    val prefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
    val calcMode by calculatorViewModel.mode.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentRouteState by rememberUpdatedState(currentRoute)
    val reducedMotionState by rememberUpdatedState(reducedMotion)
    val activeDestination = remember(currentRoute) { DrawerDestination.fromRoute(currentRoute) }

    val soundManager = remember(context) { TactileFeedbackManager(context.applicationContext) }
    LaunchedEffect(prefs.isSoundEnabled, prefs.isHapticsEnabled) {
        soundManager.isSoundEnabled = prefs.isSoundEnabled
        soundManager.isHapticsEnabled = prefs.isHapticsEnabled
    }
    DisposableEffect(soundManager) {
        onDispose { soundManager.release() }
    }

    val openDrawer: () -> Unit = remember(drawerState, scope) {
        {
            scope.launch {
                if (reducedMotionState) drawerState.snapTo(DrawerValue.Open) else drawerState.open()
            }
        }
    }

    val closeDrawer: () -> Unit = remember(drawerState, scope) {
        {
            scope.launch {
                if (reducedMotionState) drawerState.snapTo(DrawerValue.Closed) else drawerState.close()
            }
        }
    }

    val showStatusSnackbar: (String) -> Unit = remember(scope, snackbarHostState) {
        { message ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val onDeleteHistoryWithUndo: (CalculationEntity) -> Unit = remember(
        calculatorViewModel,
        historyUndoBatch,
        scope,
        snackbarHostState,
        soundManager,
        view
    ) {
        { item ->
            calculatorViewModel.deleteHistoryItem(item.id)
            val snapshot = historyUndoBatch.recordDeletion(item)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val message = if (snapshot.count == 1) {
                    "Entry deleted"
                } else {
                    "${snapshot.count} entries deleted"
                }
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                when (result) {
                    SnackbarResult.ActionPerformed -> {
                        val toRestore = historyUndoBatch.consumeForUndo()
                        if (toRestore.isNotEmpty()) {
                            calculatorViewModel.restoreHistoryItems(toRestore)
                            soundManager.performHaptic(view, HapticType.CONFIRM)
                        }
                    }
                    SnackbarResult.Dismissed -> {
                        historyUndoBatch.expireIfVersionMatches(snapshot.version)
                    }
                }
            }
        }
    }

    val onDeleteSavedWithUndo: (SavedCalculationEntity) -> Unit = remember(
        resolveSavedCalculationsViewModel,
        savedUndoBatch,
        scope,
        snackbarHostState,
        soundManager,
        view
    ) {
        { item ->
            val savedVm = resolveSavedCalculationsViewModel()
            savedVm.deleteSavedCalculation(item.id)
            val snapshot = savedUndoBatch.recordDeletion(item)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val message = if (snapshot.count == 1) {
                    val label = item.title.trim()
                    if (label.isNotEmpty()) "Removed \"$label\"" else "Removed saved calculation"
                } else {
                    "Removed ${snapshot.count} saved calculations"
                }
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                when (result) {
                    SnackbarResult.ActionPerformed -> {
                        val toRestore = savedUndoBatch.consumeForUndo()
                        if (toRestore.isNotEmpty()) {
                            savedVm.restoreSavedCalculations(toRestore)
                            soundManager.performHaptic(view, HapticType.CONFIRM)
                        }
                    }
                    SnackbarResult.Dismissed -> {
                        savedUndoBatch.expireIfVersionMatches(snapshot.version)
                    }
                }
            }
        }
    }

    val navigateToTopLevel: (String) -> Unit = remember(navController, closeDrawer) {
        { route ->
            closeDrawer()
            if (currentRouteState != route) {
                if (route == CalqRoutes.CALCULATOR) {
                    navController.popBackStack(CalqRoutes.CALCULATOR, inclusive = false)
                } else {
                    navController.navigate(route) {
                        popUpTo(CalqRoutes.CALCULATOR) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    val navigateBackToPrevious: () -> Unit = remember(navController, navigateToTopLevel) {
        {
            if (!navController.popBackStack()) {
                navigateToTopLevel(CalqRoutes.CALCULATOR)
            }
        }
    }

    val saveCalculationAndNotify: (String, String, String) -> Unit = remember(
        resolveSavedCalculationsViewModel,
        soundManager,
        view,
        showStatusSnackbar
    ) {
        { expr, res, title ->
            resolveSavedCalculationsViewModel().saveCalculation(expr, res, title)
            soundManager.performHaptic(view, HapticType.CONFIRM)
            showStatusSnackbar("Saved calculation")
        }
    }

    val onSelectDrawerDestination: (DrawerDestination) -> Unit = remember(navigateToTopLevel) {
        { dest -> navigateToTopLevel(dest.route) }
    }

    val isDrawerSettledOpen by remember(drawerState) {
        derivedStateOf { drawerState.isOpen }
    }
    val isDrawerOpen by remember(drawerState) {
        derivedStateOf { drawerState.targetValue == DrawerValue.Open }
    }
    val isDrawerInteractive by remember(drawerState) {
        derivedStateOf { drawerState.isOpen || drawerState.targetValue == DrawerValue.Open }
    }
    val shouldComposeDrawerContent by remember(drawerState) {
        derivedStateOf {
            !drawerState.isClosed ||
                drawerState.targetValue == DrawerValue.Open ||
                drawerState.isAnimationRunning
        }
    }

    BackHandler(enabled = isDrawerSettledOpen) {
        closeDrawer()
    }

    CompositionLocalProvider(
        LocalTactileFeedback provides soundManager,
        LocalIsDrawerOpen provides isDrawerOpen
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = isDrawerInteractive,
            scrimColor = Color.Black.copy(alpha = 0.44f),
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = colors.background,
                    drawerContentColor = colors.onSurface,
                    drawerShape = CalqShapes.none,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                ) {
                    if (shouldComposeDrawerContent) {
                        CalqNavigationDrawerSheet(
                            activeDestination = activeDestination,
                            isDrawerOpen = isDrawerOpen,
                            isInteractive = isDrawerInteractive,
                            scrollState = drawerScrollState,
                            onSelectDestination = onSelectDrawerDestination,
                            onClose = closeDrawer
                        )
                    } else {
                        Spacer(modifier = Modifier.fillMaxSize())
                    }
                }
            },
            modifier = modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = CalqRoutes.CALCULATOR,
                    enterTransition = {
                        if (reducedMotion) {
                            EnterTransition.None
                        } else {
                            fadeIn(tween(CalqMotion.enterDurationMs)) +
                                slideInHorizontally(tween(CalqMotion.enterDurationMs)) { it / 28 }
                        }
                    },
                    exitTransition = {
                        if (reducedMotion) {
                            ExitTransition.None
                        } else {
                            fadeOut(tween(CalqMotion.exitDurationMs))
                        }
                    },
                    popEnterTransition = {
                        if (reducedMotion) {
                            EnterTransition.None
                        } else {
                            fadeIn(tween(CalqMotion.enterDurationMs))
                        }
                    },
                    popExitTransition = {
                        if (reducedMotion) {
                            ExitTransition.None
                        } else {
                            fadeOut(tween(CalqMotion.exitDurationMs)) +
                                slideOutHorizontally(tween(CalqMotion.exitDurationMs)) { it / 28 }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(CalqRoutes.CALCULATOR) {
                        CalculatorScreen(
                            viewModel = calculatorViewModel,
                            soundManager = soundManager,
                            onOpenMenu = openDrawer,
                            onSaveCalculation = saveCalculationAndNotify,
                            onOpenHistory = { navigateToTopLevel(CalqRoutes.HISTORY) },
                            onOpenGraphing = {
                                navController.navigate(CalqRoutes.GRAPHING) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenMatrix = {
                                navController.navigate(CalqRoutes.MATRIX) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenConversions = { navigateToTopLevel(CalqRoutes.CONVERSIONS) },
                            onSendToConverter = { numericValue ->
                                pendingConverterValue = numericValue
                                navigateToTopLevel(CalqRoutes.CONVERSIONS)
                            },
                            onSendToGraph = { exprOrValue ->
                                resolveGraphingViewModel().prepareExpressionFromCalculator(exprOrValue)
                                showStatusSnackbar("Sent to Graphing")
                                navController.navigate(CalqRoutes.GRAPHING) {
                                    launchSingleTop = true
                                }
                            },
                            onShowMessage = showStatusSnackbar
                        )
                    }

                    composable(CalqRoutes.MODES) {
                        ModesScreen(
                            currentCalculatorMode = calcMode,
                            onOpenMenu = openDrawer,
                            onNavigateBack = null,
                            onSelectStandard = {
                                calculatorViewModel.setMode(CalculatorMode.STANDARD)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                            },
                            onSelectScientific = {
                                calculatorViewModel.setMode(CalculatorMode.SCIENTIFIC)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                            },
                            onSelectGraphing = {
                                navController.navigate(CalqRoutes.GRAPHING) {
                                    launchSingleTop = true
                                }
                            },
                            onSelectMatrix = {
                                navController.navigate(CalqRoutes.MATRIX) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(CalqRoutes.HISTORY) {
                        HistoryScreen(
                            calculatorViewModel = calculatorViewModel,
                            onOpenMenu = openDrawer,
                            onNavigateBack = null,
                            onRecallCalculation = { entity ->
                                calculatorViewModel.recallCalculation(entity)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                            },
                            onSaveCalculation = saveCalculationAndNotify,
                            onDeleteHistoryItem = onDeleteHistoryWithUndo,
                            onShowMessage = showStatusSnackbar
                        )
                    }

                    composable(CalqRoutes.CONVERSIONS) {
                        UnitConverterCategoryScreen(
                            carriedValue = pendingConverterValue,
                            onClearCarriedValue = { pendingConverterValue = null },
                            onSelectCategory = { category ->
                                val unitVm = resolveUnitConverterViewModel()
                                val carried = pendingConverterValue
                                if (carried != null) {
                                    unitVm.prefillValue(carried, targetCategory = category)
                                    pendingConverterValue = null
                                } else {
                                    unitVm.selectCategory(category)
                                }
                                navController.navigate(CalqRoutes.conversionDetailRoute(category)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenMenu = openDrawer,
                            onNavigateBack = null
                        )
                    }

                    composable(
                        route = CalqRoutes.CONVERSION_DETAIL,
                        arguments = listOf(
                            navArgument(CalqRoutes.CONVERSION_CATEGORY_ARG) {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->
                        val unitConverterViewModel = remember(resolveUnitConverterViewModel) {
                            resolveUnitConverterViewModel()
                        }
                        val categoryArg = backStackEntry.arguments?.getString(CalqRoutes.CONVERSION_CATEGORY_ARG)
                        val selectedCategory = categoryArg?.let { name ->
                            ConversionCategory.entries.firstOrNull { it.name == name }
                        } ?: ConversionCategory.LENGTH
                        LaunchedEffect(unitConverterViewModel, selectedCategory) {
                            unitConverterViewModel.selectCategory(selectedCategory)
                        }
                        UnitConverterScreen(
                            viewModel = unitConverterViewModel,
                            numberFormat = prefs.numberFormat,
                            onOpenMenu = null,
                            onNavigateBack = navigateBackToPrevious,
                            onSendToCalculator = { rawValue ->
                                calculatorViewModel.loadExternalValue(rawValue)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                                showStatusSnackbar("Loaded value into Calculator")
                            }
                        )
                    }

                    composable(CalqRoutes.SAVED) {
                        val savedCalculationsViewModel = remember(resolveSavedCalculationsViewModel) {
                            resolveSavedCalculationsViewModel()
                        }
                        SavedCalculationsScreen(
                            viewModel = savedCalculationsViewModel,
                            numberFormat = prefs.numberFormat,
                            angleUnit = prefs.angleUnit,
                            onOpenMenu = openDrawer,
                            onNavigateBack = null,
                            onRecallSaved = { saved ->
                                calculatorViewModel.recallSavedCalculation(saved)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                            },
                            onDeleteSavedItem = onDeleteSavedWithUndo,
                            onShowMessage = showStatusSnackbar
                        )
                    }

                    composable(CalqRoutes.FORMULA_LIBRARY) {
                        val formulaLibraryViewModel = remember(resolveFormulaLibraryViewModel) {
                            resolveFormulaLibraryViewModel()
                        }
                        FormulaLibraryScreen(
                            viewModel = formulaLibraryViewModel,
                            onOpenMenu = openDrawer,
                            onNavigateBack = null,
                            onSendToCalculator = { rawValue ->
                                calculatorViewModel.loadExternalValue(rawValue)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                                showStatusSnackbar("Loaded value into Calculator")
                            },
                            onSendToConverter = { rawValue ->
                                pendingConverterValue = rawValue
                                navigateToTopLevel(CalqRoutes.CONVERSIONS)
                            }
                        )
                    }

                    composable(CalqRoutes.SETTINGS) {
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onOpenMenu = openDrawer,
                            onNavigateBack = null
                        )
                    }

                    composable(CalqRoutes.ABOUT) {
                        AboutScreen(
                            onOpenMenu = openDrawer,
                            onNavigateBack = null,
                            runnerHighScore = prefs.runnerHighScore,
                            onRunnerHighScoreChanged = settingsViewModel::updateRunnerHighScore
                        )
                    }

                    composable(CalqRoutes.GRAPHING) {
                        val graphingViewModel = remember(resolveGraphingViewModel) {
                            resolveGraphingViewModel()
                        }
                        GraphingScreen(
                            viewModel = graphingViewModel,
                            onOpenMenu = null,
                            onNavigateBack = navigateBackToPrevious
                        )
                    }

                    composable(CalqRoutes.MATRIX) {
                        val matrixViewModel = remember(resolveMatrixViewModel) {
                            resolveMatrixViewModel()
                        }
                        MatrixScreen(
                            viewModel = matrixViewModel,
                            numberFormat = prefs.numberFormat,
                            onOpenMenu = null,
                            onNavigateBack = navigateBackToPrevious,
                            onSendToCalculator = { rawValue ->
                                calculatorViewModel.loadExternalValue(rawValue)
                                navigateToTopLevel(CalqRoutes.CALCULATOR)
                                showStatusSnackbar("Loaded value into Calculator")
                            }
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .displayCutoutPadding()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CalqNavigationDrawerSheet(
    activeDestination: DrawerDestination,
    isDrawerOpen: Boolean,
    isInteractive: Boolean,
    scrollState: ScrollState,
    onSelectDestination: (DrawerDestination) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalCalqColors.current

    Surface(
        color = colors.background,
        contentColor = colors.onSurface,
        shape = CalqShapes.none,
        shadowElevation = 0.dp,
        modifier = Modifier
            .widthIn(max = 320.dp)
            .fillMaxSize()
            .testTag("navigation_drawer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
        ) {
            // Stitch Drawer Header: Official CALQ Logo + Inverse Close Square Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = CalqSpacing.lg20),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalqLogo(
                    size = CalqLogoSizes.Drawer,
                    contentDescription = "CALQ",
                    forceBlackBackground = true,
                    modifier = Modifier.testTag("drawer_brand_logo")
                )

                Surface(
                    onClick = onClose,
                    enabled = isInteractive,
                    shape = CalqShapes.default,
                    color = colors.inverseSurface,
                    modifier = Modifier
                        .size(CalqSpacing.touchTarget)
                        .testTag("drawer_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CalqHamburgerCloseIcon(
                            isOpen = isDrawerOpen,
                            tint = colors.inverseOnSurface,
                            iconSize = 20.dp,
                            contentDescription = "Close Navigation Menu"
                        )
                    }
                }
            }

            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.gridBorder)

            // Grouped Destinations List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (isInteractive) Modifier.elasticOverscroll(Orientation.Vertical)
                        else Modifier
                    )
                    .verticalScroll(scrollState, enabled = isInteractive)
                    .padding(vertical = 8.dp)
            ) {
                DrawerSection.entries.forEachIndexed { sectionIndex, section ->
                    val sectionDestinations = DrawerDestination.entries.filter { it.section == section }
                    if (sectionIndex > 0) {
                        HorizontalDivider(
                            thickness = CalqSpacing.divider,
                            color = colors.outlineVariant,
                            modifier = Modifier.padding(horizontal = CalqSpacing.lg20, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = CalqSpacing.lg20, vertical = 6.dp)
                            .testTag("drawer_section_${section.name.lowercase()}")
                    )
                    sectionDestinations.forEach { destination ->
                        val selected = destination == activeDestination
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .clip(CalqShapes.default)
                                .background(
                                    if (selected) colors.primaryContainer.copy(alpha = 0.7f)
                                    else Color.Transparent
                                )
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable(
                                    enabled = isInteractive,
                                    role = Role.Tab
                                ) { onSelectDestination(destination) }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("drawer_item_${destination.route}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = null,
                                tint = if (selected) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = destination.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) colors.primary else colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Subtle Stitch Footer Metadata
            HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CalqSpacing.lg20, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Offline Mathematical Utility",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
                Surface(
                    shape = CalqShapes.sm,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(CalqSpacing.divider, colors.outlineVariant)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = CalqMonoTypography.monoSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
