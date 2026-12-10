package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.BuildConfig
import com.example.audio.TactileFeedbackManager
import com.example.navigation.CalqRoutes
import com.example.navigation.DrawerDestination
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalCalqColors
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.FormulaLibraryViewModel
import com.example.viewmodel.GraphingViewModel
import com.example.viewmodel.MatrixViewModel
import com.example.viewmodel.SavedCalculationsViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.UnitConverterViewModel
import kotlinx.coroutines.launch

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
    val context = LocalContext.current
    val colors = LocalCalqColors.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
    val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val activeDestination = DrawerDestination.fromRoute(currentRoute)

    val soundManager = remember(context) { TactileFeedbackManager(context.applicationContext) }
    LaunchedEffect(prefs.isSoundEnabled, prefs.isHapticsEnabled) {
        soundManager.isSoundEnabled = prefs.isSoundEnabled
        soundManager.isHapticsEnabled = prefs.isHapticsEnabled
    }
    DisposableEffect(soundManager) {
        onDispose { soundManager.release() }
    }

    val openDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    fun navigateToTopLevel(route: String) {
        scope.launch { drawerState.close() }
        if (currentRoute == route) return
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

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute != CalqRoutes.GRAPHING,
        drawerContent = {
            CalqNavigationDrawerSheet(
                activeDestination = activeDestination,
                onSelectDestination = { dest -> navigateToTopLevel(dest.route) }
            )
        },
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = CalqRoutes.CALCULATOR,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(CalqRoutes.CALCULATOR) {
                    CalculatorScreen(
                        viewModel = calculatorViewModel,
                        soundManager = soundManager,
                        onOpenMenu = openDrawer,
                        onSaveCalculation = { expr, res, title ->
                            savedCalculationsViewModel.saveCalculation(expr, res, title)
                            scope.launch {
                                snackbarHostState.showSnackbar("Saved calculation")
                            }
                        }
                    )
                }

                composable(CalqRoutes.MODES) {
                    ModesScreen(
                        currentCalculatorMode = calcState.mode,
                        onOpenMenu = openDrawer,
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
                        onRecallCalculation = { entity ->
                            calculatorViewModel.recallCalculation(entity)
                            navigateToTopLevel(CalqRoutes.CALCULATOR)
                        },
                        onSaveCalculation = { expr, res, title ->
                            savedCalculationsViewModel.saveCalculation(expr, res, title)
                            scope.launch {
                                snackbarHostState.showSnackbar("Saved calculation")
                            }
                        }
                    )
                }

                composable(CalqRoutes.CONVERSIONS) {
                    UnitConverterScreen(
                        viewModel = unitConverterViewModel,
                        numberFormat = prefs.numberFormat,
                        onOpenMenu = openDrawer
                    )
                }

                composable(CalqRoutes.SAVED) {
                    SavedCalculationsScreen(
                        viewModel = savedCalculationsViewModel,
                        numberFormat = prefs.numberFormat,
                        angleUnit = prefs.angleUnit,
                        onOpenMenu = openDrawer,
                        onRecallSaved = { saved ->
                            calculatorViewModel.recallSavedCalculation(saved)
                            navigateToTopLevel(CalqRoutes.CALCULATOR)
                        }
                    )
                }

                composable(CalqRoutes.FORMULA_LIBRARY) {
                    FormulaLibraryScreen(
                        viewModel = formulaLibraryViewModel,
                        onOpenMenu = openDrawer
                    )
                }

                composable(CalqRoutes.SETTINGS) {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        onOpenMenu = openDrawer
                    )
                }

                composable(CalqRoutes.ABOUT) {
                    AboutScreen(onOpenMenu = openDrawer)
                }

                composable(CalqRoutes.GRAPHING) {
                    GraphingScreen(
                        viewModel = graphingViewModel,
                        onOpenMenu = openDrawer,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(CalqRoutes.MATRIX) {
                    MatrixScreen(
                        viewModel = matrixViewModel,
                        numberFormat = prefs.numberFormat,
                        onOpenMenu = openDrawer,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun CalqNavigationDrawerSheet(
    activeDestination: DrawerDestination,
    onSelectDestination: (DrawerDestination) -> Unit
) {
    val colors = LocalCalqColors.current

    ModalDrawerSheet(
        drawerContainerColor = colors.chassisBg,
        drawerContentColor = colors.onChassis,
        modifier = Modifier
            .widthIn(max = 300.dp)
            .testTag("navigation_drawer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            // Brand header
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.screenBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CALQ",
                        fontFamily = ChakraPetchFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        letterSpacing = 3.sp,
                        color = colors.screenText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Mathematical Utility • v${BuildConfig.VERSION_NAME}",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = colors.screenSubtext
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.chassisBorder)
            Spacer(modifier = Modifier.height(10.dp))

            DrawerDestination.entries.forEach { destination ->
                val selected = destination == activeDestination
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = destination.label,
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label
                        )
                    },
                    selected = selected,
                    onClick = { onSelectDestination(destination) },
                    shape = RoundedCornerShape(14.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = colors.keyNumBg,
                        selectedIconColor = colors.keyNumText,
                        selectedTextColor = colors.keyNumText,
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = colors.onChassis,
                        unselectedTextColor = colors.onChassis
                    ),
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .testTag("drawer_item_${destination.route}")
                )
            }
        }
    }
}
