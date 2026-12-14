package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.repository.CalculatorRepository
import com.example.data.repository.DefaultCalculatorRepository
import com.example.ui.CalculatorViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NavoraCalculatorTheme

object NavRoutes {
    const val ROUTE_CALCULATOR = "calculator"
    const val ROUTE_HISTORY = "history"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_ABOUT = "about"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val repository = DefaultCalculatorRepository.getInstance(context)
            NavoraCalculatorApp(repository = repository)
        }
    }
}

@Composable
fun NavoraCalculatorApp(
    repository: CalculatorRepository,
    calculatorViewModel: CalculatorViewModel = viewModel(
        factory = CalculatorViewModel.Factory(repository),
    ),
) {
    val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NavoraCalculatorTheme(darkTheme = uiState.settings.isDarkTheme) {
            NavHost(
                navController = navController,
                startDestination = NavRoutes.ROUTE_CALCULATOR,
            ) {
                composable(NavRoutes.ROUTE_CALCULATOR) {
                    CalculatorScreen(
                        uiState = uiState,
                        viewModel = calculatorViewModel,
                        onNavigateHistory = {
                            navController.navigate(NavRoutes.ROUTE_HISTORY) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateSettings = {
                            navController.navigate(NavRoutes.ROUTE_SETTINGS) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(NavRoutes.ROUTE_HISTORY) {
                    HistoryScreen(
                        history = uiState.history,
                        numberFormatMode = uiState.settings.numberFormatMode,
                        useGrouping = uiState.settings.useGrouping,
                        onSelectEntry = { entry ->
                            calculatorViewModel.onUseHistoryEntry(entry)
                            navController.popBackStack()
                        },
                        onDeleteEntry = calculatorViewModel::onDeleteHistoryEntry,
                        onClearAll = calculatorViewModel::onClearHistory,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(NavRoutes.ROUTE_SETTINGS) {
                    SettingsScreen(
                        settings = uiState.settings,
                        onSetDarkTheme = calculatorViewModel::onSetDarkTheme,
                        onSetHapticEnabled = calculatorViewModel::onSetHapticEnabled,
                        onSetNumberFormatMode = calculatorViewModel::onSetNumberFormatMode,
                        onSetUseGrouping = calculatorViewModel::onSetUseGrouping,
                        onSetAngleUnit = calculatorViewModel::onSetAngleUnit,
                        onNavigateAbout = {
                            navController.navigate(NavRoutes.ROUTE_ABOUT) {
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(NavRoutes.ROUTE_ABOUT) {
                    AboutScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
