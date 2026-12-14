package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCalculatorPalette

enum class CalcButtonStyle {
    NUMBER,
    OPERATOR,
    ACTION,
    CLEAR,
    EQUALS,
    SCIENTIFIC,
}

@Composable
fun CalculatorButton(
    label: String,
    style: CalcButtonStyle,
    hapticEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentDescriptionText: String = label,
    fontSize: TextUnit = 22.sp,
    cornerRadius: Dp = 20.dp,
) {
    val palette = LocalCalculatorPalette.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "calc_button_scale",
    )

    val glowAlpha by animateFloatAsState(
        targetValue = when {
            isPressed && style == CalcButtonStyle.EQUALS -> 0.65f
            isPressed -> 0.42f
            style == CalcButtonStyle.EQUALS && palette.isDark -> 0.32f
            style == CalcButtonStyle.OPERATOR && palette.isDark -> 0.14f
            else -> 0f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "calc_button_glow",
    )

    val shape = RoundedCornerShape(cornerRadius)

    val brush = when (style) {
        CalcButtonStyle.NUMBER -> Brush.verticalGradient(
            listOf(palette.numberKeyTop, palette.numberKeyBottom),
        )
        CalcButtonStyle.OPERATOR -> Brush.verticalGradient(
            listOf(palette.operatorKeyTop, palette.operatorKeyBottom),
        )
        CalcButtonStyle.ACTION, CalcButtonStyle.CLEAR -> Brush.verticalGradient(
            listOf(palette.actionKeyTop, palette.actionKeyBottom),
        )
        CalcButtonStyle.SCIENTIFIC -> Brush.verticalGradient(
            listOf(palette.scientificKeyBg, palette.scientificKeyBg),
        )
        CalcButtonStyle.EQUALS -> Brush.linearGradient(
            listOf(palette.equalsGradientStart, palette.equalsGradientEnd),
        )
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            isPressed -> palette.neonGlow
            style == CalcButtonStyle.EQUALS -> palette.neonGlow.copy(alpha = 0.85f)
            style == CalcButtonStyle.OPERATOR -> palette.operatorKeyBorder
            style == CalcButtonStyle.ACTION || style == CalcButtonStyle.CLEAR -> palette.actionKeyBorder
            style == CalcButtonStyle.SCIENTIFIC -> palette.scientificKeyBorder
            else -> palette.numberKeyBorder
        },
        label = "calc_button_border",
    )

    val textColor = when (style) {
        CalcButtonStyle.NUMBER -> palette.numberKeyText
        CalcButtonStyle.OPERATOR -> palette.operatorKeyText
        CalcButtonStyle.ACTION -> palette.actionKeyText
        CalcButtonStyle.CLEAR -> palette.clearKeyText
        CalcButtonStyle.SCIENTIFIC -> palette.scientificKeyText
        CalcButtonStyle.EQUALS -> palette.equalsText
    }

    val glowColor = if (style == CalcButtonStyle.CLEAR && isPressed) {
        palette.clearKeyText
    } else {
        palette.neonGlow
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .scale(scale)
            .drawBehind {
                if (glowAlpha > 0.01f) {
                    drawRoundRect(
                        color = glowColor.copy(alpha = glowAlpha * 0.25f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                            cornerRadius.toPx() + 6f,
                            cornerRadius.toPx() + 6f,
                        ),
                    )
                }
            }
            .clip(shape)
            .background(brush = brush, shape = shape)
            .border(
                width = if (style == CalcButtonStyle.EQUALS || isPressed) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.neonGlow.copy(alpha = 0.35f)),
                role = Role.Button,
                onClick = {
                    if (hapticEnabled) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    onClick()
                },
            )
            .semantics { contentDescription = contentDescriptionText }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.padding(4.dp),
            )
        } else {
            Text(
                text = label,
                color = textColor,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = fontSize,
                    fontWeight = if (style == CalcButtonStyle.EQUALS || style == CalcButtonStyle.OPERATOR) {
                        FontWeight.Bold
                    } else {
                        FontWeight.SemiBold
                    },
                ),
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}
