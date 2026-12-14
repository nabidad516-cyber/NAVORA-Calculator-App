package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.math.AngleUnit
import com.example.domain.math.CalcError
import com.example.domain.math.MathEngine
import com.example.domain.math.NumberFormatMode
import com.example.domain.math.NumberFormatter
import com.example.ui.theme.LocalCalculatorPalette

@Composable
fun CalculatorDisplay(
    expression: String,
    livePreview: String,
    finalResult: String,
    error: CalcError?,
    justEvaluated: Boolean,
    numberFormatMode: NumberFormatMode,
    useGrouping: Boolean,
    angleUnit: AngleUnit,
    isScientificMode: Boolean,
    hasMemory: Boolean,
    memoryValue: Double,
    compact: Boolean = false,
    onCopyResult: (String) -> Unit,
    onToggleAngleUnit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculatorPalette.current
    val shape = RoundedCornerShape(24.dp)
    val expressionScrollState = rememberScrollState()
    val resultScrollState = rememberScrollState()

    val formattedExpression = NumberFormatter.formatExpressionForDisplay(
        expression = expression,
        mode = numberFormatMode,
        useGrouping = useGrouping,
    )
    val zeroDisplay = NumberFormatter.formatNumber("0", numberFormatMode, useGrouping)

    val formattedResult = if (finalResult.isNotEmpty()) {
        NumberFormatter.formatNumber(finalResult, numberFormatMode, useGrouping)
    } else {
        ""
    }
    val formattedPreview = if (livePreview.isNotEmpty()) {
        NumberFormatter.formatNumber(livePreview, numberFormatMode, useGrouping)
    } else {
        ""
    }

    val errorMessage = when (error) {
        CalcError.DIVISION_BY_ZERO -> stringResource(R.string.error_division_by_zero)
        CalcError.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
        CalcError.MATH_DOMAIN -> stringResource(R.string.error_math_domain)
        null -> null
    }

    val copyableText = when {
        formattedResult.isNotEmpty() -> formattedResult
        formattedPreview.isNotEmpty() -> formattedPreview
        formattedExpression.isNotEmpty() -> formattedExpression
        else -> ""
    }

    LaunchedEffect(formattedExpression) {
        expressionScrollState.animateScrollTo(expressionScrollState.maxValue)
    }
    LaunchedEffect(formattedResult, formattedPreview) {
        resultScrollState.scrollTo(0)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    listOf(palette.displayCardTop, palette.displayCardBottom),
                ),
                shape = shape,
            )
            .border(width = 1.2.dp, color = palette.displayBorder, shape = shape)
            .padding(
                horizontal = 18.dp,
                vertical = if (compact) 8.dp else 12.dp,
            ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top status bar: Memory indicator, Angle badge, Copy button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 36.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isScientificMode) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.memoryPillBg)
                                .border(1.dp, palette.operatorKeyBorder.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .clickable { onToggleAngleUnit() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("display_angle_badge"),
                        ) {
                            Text(
                                text = if (angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                                color = palette.memoryPillText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (hasMemory) {
                        val memFormatted = NumberFormatter.formatNumber(
                            MathEngine.formatCanonical(memoryValue),
                            numberFormatMode,
                            useGrouping,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.memoryPillBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("display_memory_badge"),
                        ) {
                            Text(
                                text = "M: $memFormatted",
                                color = palette.memoryPillText,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        if (copyableText.isNotEmpty()) {
                            onCopyResult(copyableText)
                        }
                    },
                    enabled = copyableText.isNotEmpty(),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("copy_result_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy),
                        tint = if (copyableText.isNotEmpty()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        },
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 2.dp else 4.dp))

            // Expression Row (forced LTR internally for mathematical readability, aligned right/end)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(expressionScrollState),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = if (formattedExpression.isEmpty()) zeroDisplay else formattedExpression,
                        color = if (justEvaluated) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        style = if (justEvaluated) {
                            MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (formattedExpression.length > 18 || compact) 18.sp else 22.sp,
                            )
                        } else {
                            MaterialTheme.typography.displayMedium.copy(
                                fontSize = when {
                                    formattedExpression.length > 22 -> 22.sp
                                    formattedExpression.length > 14 -> 26.sp
                                    compact -> 28.sp
                                    else -> 36.sp
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("display_expression"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 4.dp else 6.dp))

            // Result / Live Preview / Error Row
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(resultScrollState),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    AnimatedContent(
                        targetState = Triple(errorMessage, formattedResult, formattedPreview),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "display_result_anim",
                    ) { (errMsg, finalText, previewText) ->
                        when {
                            errMsg != null -> {
                                Text(
                                    text = errMsg,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("display_error"),
                                )
                            }
                            finalText.isNotEmpty() -> {
                                Text(
                                    text = "= $finalText",
                                    color = if (palette.isDark) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = when {
                                            finalText.length > 16 -> 24.sp
                                            finalText.length > 11 -> 30.sp
                                            compact -> 32.sp
                                            else -> 42.sp
                                        },
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.testTag("display_result"),
                                )
                            }
                            previewText.isNotEmpty() -> {
                                Text(
                                    text = previewText,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = if (compact) 22.sp else 26.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.testTag("display_preview"),
                                )
                            }
                            else -> {
                                Spacer(modifier = Modifier.width(1.dp).height(if (compact) 26.dp else 32.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
