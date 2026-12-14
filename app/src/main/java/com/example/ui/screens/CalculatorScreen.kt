package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.math.AngleUnit
import com.example.domain.math.NumberFormatMode
import com.example.ui.CalculatorUiState
import com.example.ui.CalculatorViewModel
import com.example.ui.components.CalcButtonStyle
import com.example.ui.components.CalculatorButton
import com.example.ui.components.CalculatorDisplay
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    viewModel: CalculatorViewModel,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculatorPalette.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_to_clipboard)

    val handleCopy: (String) -> Unit = { text ->
        clipboardManager.setText(AnnotatedString(text))
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom)),
            ),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            val isWideScreen = maxWidth >= 640.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CalculatorHeader(
                            isDarkTheme = uiState.settings.isDarkTheme,
                            isScientificMode = uiState.isScientificMode,
                            onToggleTheme = viewModel::onToggleTheme,
                            onToggleScientific = viewModel::onToggleScientificMode,
                            onNavigateHistory = onNavigateHistory,
                            onNavigateSettings = onNavigateSettings,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        CalculatorDisplay(
                            expression = uiState.expression,
                            livePreview = uiState.livePreview,
                            finalResult = uiState.finalResult,
                            error = uiState.error,
                            justEvaluated = uiState.justEvaluated,
                            numberFormatMode = uiState.settings.numberFormatMode,
                            useGrouping = uiState.settings.useGrouping,
                            angleUnit = uiState.settings.angleUnit,
                            isScientificMode = uiState.isScientificMode,
                            hasMemory = uiState.settings.hasMemory,
                            memoryValue = uiState.settings.memoryValue,
                            onCopyResult = handleCopy,
                            onToggleAngleUnit = {
                                val next = if (uiState.settings.angleUnit == AngleUnit.DEG) {
                                    AngleUnit.RAD
                                } else {
                                    AngleUnit.DEG
                                }
                                viewModel.onSetAngleUnit(next)
                            },
                            modifier = Modifier.weight(1f),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        MemoryAndParenRow(
                            hasMemory = uiState.settings.hasMemory,
                            hapticEnabled = uiState.settings.hapticEnabled,
                            onMemoryClear = viewModel::onMemoryClear,
                            onMemoryRecall = viewModel::onMemoryRecall,
                            onMemoryAdd = viewModel::onMemoryAdd,
                            onMemorySubtract = viewModel::onMemorySubtract,
                            onOpenParen = viewModel::onOpenParen,
                            onCloseParen = viewModel::onCloseParen,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ScientificPanel(
                            visible = uiState.isScientificMode,
                            isInverse = uiState.isInverseScientific,
                            angleUnit = uiState.settings.angleUnit,
                            hapticEnabled = uiState.settings.hapticEnabled,
                            viewModel = viewModel,
                        )

                        StandardKeypad(
                            numberFormatMode = uiState.settings.numberFormatMode,
                            hapticEnabled = uiState.settings.hapticEnabled,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                val isCompactHeight = maxHeight < 620.dp
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .align(Alignment.Center),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 8.dp),
                ) {
                    CalculatorHeader(
                        isDarkTheme = uiState.settings.isDarkTheme,
                        isScientificMode = uiState.isScientificMode,
                        onToggleTheme = viewModel::onToggleTheme,
                        onToggleScientific = viewModel::onToggleScientificMode,
                        onNavigateHistory = onNavigateHistory,
                        onNavigateSettings = onNavigateSettings,
                    )

                    CalculatorDisplay(
                        expression = uiState.expression,
                        livePreview = uiState.livePreview,
                        finalResult = uiState.finalResult,
                        error = uiState.error,
                        justEvaluated = uiState.justEvaluated,
                        numberFormatMode = uiState.settings.numberFormatMode,
                        useGrouping = uiState.settings.useGrouping,
                        angleUnit = uiState.settings.angleUnit,
                        isScientificMode = uiState.isScientificMode,
                        hasMemory = uiState.settings.hasMemory,
                        memoryValue = uiState.settings.memoryValue,
                        compact = isCompactHeight || uiState.isScientificMode,
                        onCopyResult = handleCopy,
                        onToggleAngleUnit = {
                            val next = if (uiState.settings.angleUnit == AngleUnit.DEG) {
                                AngleUnit.RAD
                            } else {
                                AngleUnit.DEG
                            }
                            viewModel.onSetAngleUnit(next)
                        },
                    )

                    MemoryAndParenRow(
                        hasMemory = uiState.settings.hasMemory,
                        hapticEnabled = uiState.settings.hapticEnabled,
                        onMemoryClear = viewModel::onMemoryClear,
                        onMemoryRecall = viewModel::onMemoryRecall,
                        onMemoryAdd = viewModel::onMemoryAdd,
                        onMemorySubtract = viewModel::onMemorySubtract,
                        onOpenParen = viewModel::onOpenParen,
                        onCloseParen = viewModel::onCloseParen,
                    )

                    ScientificPanel(
                        visible = uiState.isScientificMode,
                        isInverse = uiState.isInverseScientific,
                        angleUnit = uiState.settings.angleUnit,
                        hapticEnabled = uiState.settings.hapticEnabled,
                        viewModel = viewModel,
                    )

                    StandardKeypad(
                        numberFormatMode = uiState.settings.numberFormatMode,
                        hapticEnabled = uiState.settings.hapticEnabled,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorHeader(
    isDarkTheme: Boolean,
    isScientificMode: Boolean,
    onToggleTheme: () -> Unit,
    onToggleScientific: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val palette = LocalCalculatorPalette.current
    val themeRotation by animateFloatAsState(
        targetValue = if (isDarkTheme) 0f else 180f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "theme_icon_rotation",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palette.neonGlow),
            )
            Text(
                text = stringResource(R.string.calculator_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Scientific Mode Chip
            val sciShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    .clip(sciShape)
                    .background(
                        if (isScientificMode) palette.operatorKeyTop else palette.actionKeyTop.copy(alpha = 0.7f),
                    )
                    .border(
                        width = 1.dp,
                        color = if (isScientificMode) palette.neonGlow else palette.actionKeyBorder,
                        shape = sciShape,
                    )
                    .clickable { onToggleScientific() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("toggle_scientific_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Functions,
                    contentDescription = stringResource(R.string.cd_scientific_toggle),
                    tint = if (isScientificMode) palette.operatorKeyText else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isScientificMode) {
                        stringResource(R.string.standard_mode)
                    } else {
                        stringResource(R.string.scientific_mode)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isScientificMode) palette.operatorKeyText else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = stringResource(R.string.cd_theme_toggle),
                    tint = palette.neonGlow,
                    modifier = Modifier.rotate(themeRotation),
                )
            }

            IconButton(
                onClick = onNavigateHistory,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("history_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = stringResource(R.string.cd_history),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }

            IconButton(
                onClick = onNavigateSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun MemoryAndParenRow(
    hasMemory: Boolean,
    hapticEnabled: Boolean,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onOpenParen: () -> Unit,
    onCloseParen: () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalculatorButton(
                label = "MC",
                style = if (hasMemory) CalcButtonStyle.OPERATOR else CalcButtonStyle.SCIENTIFIC,
                hapticEnabled = hapticEnabled,
                testTag = "btn_mc",
                onClick = onMemoryClear,
                fontSize = 13.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            )
            CalculatorButton(
                label = "MR",
                style = if (hasMemory) CalcButtonStyle.OPERATOR else CalcButtonStyle.SCIENTIFIC,
                hapticEnabled = hapticEnabled,
                testTag = "btn_mr",
                onClick = onMemoryRecall,
                fontSize = 13.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            )
            CalculatorButton(
                label = "M+",
                style = CalcButtonStyle.SCIENTIFIC,
                hapticEnabled = hapticEnabled,
                testTag = "btn_m_plus",
                onClick = onMemoryAdd,
                fontSize = 13.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            )
            CalculatorButton(
                label = "M-",
                style = CalcButtonStyle.SCIENTIFIC,
                hapticEnabled = hapticEnabled,
                testTag = "btn_m_minus",
                onClick = onMemorySubtract,
                fontSize = 13.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            )
            CalculatorButton(
                label = "(",
                style = CalcButtonStyle.ACTION,
                hapticEnabled = hapticEnabled,
                testTag = "btn_open_paren",
                onClick = onOpenParen,
                fontSize = 16.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            )
            CalculatorButton(
                label = ")",
                style = CalcButtonStyle.ACTION,
                hapticEnabled = hapticEnabled,
                testTag = "btn_close_paren",
                onClick = onCloseParen,
                fontSize = 16.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            )
        }
    }
}

@Composable
private fun ScientificPanel(
    visible: Boolean,
    isInverse: Boolean,
    angleUnit: AngleUnit,
    hapticEnabled: Boolean,
    viewModel: CalculatorViewModel,
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
        exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalculatorButton(
                        label = "INV",
                        style = if (isInverse) CalcButtonStyle.OPERATOR else CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_inv",
                        onClick = viewModel::onToggleInverseScientific,
                        fontSize = 13.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = if (angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_deg_rad",
                        onClick = {
                            val next = if (angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
                            viewModel.onSetAngleUnit(next)
                        },
                        fontSize = 13.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "π",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_pi",
                        onClick = { viewModel.onConstant("π") },
                        fontSize = 16.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "e",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_e",
                        onClick = { viewModel.onConstant("e") },
                        fontSize = 16.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "x!",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_factorial",
                        onClick = viewModel::onFactorial,
                        fontSize = 14.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalculatorButton(
                        label = if (isInverse) "sin⁻¹" else "sin",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_sin",
                        onClick = { viewModel.onScientificFunction(if (isInverse) "asin(" else "sin(") },
                        fontSize = 13.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = if (isInverse) "cos⁻¹" else "cos",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_cos",
                        onClick = { viewModel.onScientificFunction(if (isInverse) "acos(" else "cos(") },
                        fontSize = 13.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = if (isInverse) "tan⁻¹" else "tan",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_tan",
                        onClick = { viewModel.onScientificFunction(if (isInverse) "atan(" else "tan(") },
                        fontSize = 13.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "ln",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_ln",
                        onClick = { viewModel.onScientificFunction("ln(") },
                        fontSize = 14.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "log",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_log",
                        onClick = { viewModel.onScientificFunction("log(") },
                        fontSize = 14.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalculatorButton(
                        label = "√",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_sqrt",
                        onClick = { viewModel.onScientificFunction("sqrt(") },
                        fontSize = 16.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "x²",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_square",
                        onClick = viewModel::onSquare,
                        fontSize = 14.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "xʸ",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_power",
                        onClick = { viewModel.onOperator('^') },
                        fontSize = 14.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "eˣ",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_exp",
                        onClick = { viewModel.onScientificFunction("exp(") },
                        fontSize = 14.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                    CalculatorButton(
                        label = "10ˣ",
                        style = CalcButtonStyle.SCIENTIFIC,
                        hapticEnabled = hapticEnabled,
                        testTag = "btn_pow10",
                        onClick = viewModel::onPowerTen,
                        fontSize = 13.sp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StandardKeypad(
    numberFormatMode: NumberFormatMode,
    hapticEnabled: Boolean,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
) {
    val isPersian = numberFormatMode == NumberFormatMode.PERSIAN
    val d0 = if (isPersian) "۰" else "0"
    val d1 = if (isPersian) "۱" else "1"
    val d2 = if (isPersian) "۲" else "2"
    val d3 = if (isPersian) "۳" else "3"
    val d4 = if (isPersian) "۴" else "4"
    val d5 = if (isPersian) "۵" else "5"
    val d6 = if (isPersian) "۶" else "6"
    val d7 = if (isPersian) "۷" else "7"
    val d8 = if (isPersian) "۸" else "8"
    val d9 = if (isPersian) "۹" else "9"
    val decimalLabel = if (isPersian) "٫" else "."

    val backspaceDesc = stringResource(R.string.cd_backspace)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Row 1: AC, Backspace, %, ÷
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalculatorButton(
                    label = "AC",
                    style = CalcButtonStyle.CLEAR,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_clear",
                    onClick = viewModel::onClearAll,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "⌫",
                    icon = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescriptionText = backspaceDesc,
                    style = CalcButtonStyle.ACTION,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_backspace",
                    onClick = viewModel::onBackspace,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "%",
                    style = CalcButtonStyle.ACTION,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_percent",
                    onClick = viewModel::onPercent,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "÷",
                    style = CalcButtonStyle.OPERATOR,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_div",
                    onClick = { viewModel.onOperator('/') },
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalculatorButton(
                    label = d7,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_7",
                    onClick = { viewModel.onDigit('7') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d8,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_8",
                    onClick = { viewModel.onDigit('8') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d9,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_9",
                    onClick = { viewModel.onDigit('9') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "×",
                    style = CalcButtonStyle.OPERATOR,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_mul",
                    onClick = { viewModel.onOperator('*') },
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 3: 4, 5, 6, −
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalculatorButton(
                    label = d4,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_4",
                    onClick = { viewModel.onDigit('4') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d5,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_5",
                    onClick = { viewModel.onDigit('5') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d6,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_6",
                    onClick = { viewModel.onDigit('6') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "−",
                    style = CalcButtonStyle.OPERATOR,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_sub",
                    onClick = { viewModel.onOperator('-') },
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalculatorButton(
                    label = d1,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_1",
                    onClick = { viewModel.onDigit('1') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d2,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_2",
                    onClick = { viewModel.onDigit('2') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d3,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_3",
                    onClick = { viewModel.onDigit('3') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "+",
                    style = CalcButtonStyle.OPERATOR,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_add",
                    onClick = { viewModel.onOperator('+') },
                    fontSize = 26.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 5: +/-, 0, ., =
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalculatorButton(
                    label = "+/−",
                    style = CalcButtonStyle.ACTION,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_sign",
                    onClick = viewModel::onToggleSign,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = d0,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_0",
                    onClick = { viewModel.onDigit('0') },
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = decimalLabel,
                    style = CalcButtonStyle.NUMBER,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_dot",
                    onClick = viewModel::onDecimal,
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                CalculatorButton(
                    label = "=",
                    style = CalcButtonStyle.EQUALS,
                    hapticEnabled = hapticEnabled,
                    testTag = "btn_equals",
                    onClick = viewModel::onEquals,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}
