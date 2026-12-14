package com.example

import com.example.domain.math.AngleUnit
import com.example.domain.math.CalcError
import com.example.domain.math.EvalResult
import com.example.domain.math.ExpressionEditor
import com.example.domain.math.MathEngine
import com.example.domain.math.NumberFormatMode
import com.example.domain.math.NumberFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class MathEngineTest {

    @Test
    fun `operator precedence and parentheses work accurately`() {
        val r1 = MathEngine.evaluate("2+3*4") as EvalResult.Success
        assertEquals("14", r1.canonicalText)

        val r2 = MathEngine.evaluate("(2+3)*4") as EvalResult.Success
        assertEquals("20", r2.canonicalText)

        val r3 = MathEngine.evaluate("2*(3+(4-1)*2)") as EvalResult.Success
        assertEquals("18", r3.canonicalText)
    }

    @Test
    fun `decimal arithmetic avoids floating point drift`() {
        val r = MathEngine.evaluate("0.1+0.2") as EvalResult.Success
        assertEquals("0.3", r.canonicalText)
    }

    @Test
    fun `percentage and implicit multiplication evaluate properly`() {
        val r1 = MathEngine.evaluate("50%") as EvalResult.Success
        assertEquals("0.5", r1.canonicalText)

        val r2 = MathEngine.evaluate("200*15%") as EvalResult.Success
        assertEquals("30", r2.canonicalText)

        val r3 = MathEngine.evaluate("2(3+4)") as EvalResult.Success
        assertEquals("14", r3.canonicalText)
    }

    @Test
    fun `division by zero and invalid expressions fail safely`() {
        val divZero = MathEngine.evaluate("10/0")
        assertEquals(EvalResult.Error(CalcError.DIVISION_BY_ZERO), divZero)

        val syntaxErr = MathEngine.evaluate("2+*3")
        assertEquals(EvalResult.Error(CalcError.INVALID_EXPRESSION), syntaxErr)

        val emptyErr = MathEngine.evaluate("")
        assertEquals(EvalResult.Error(CalcError.INVALID_EXPRESSION), emptyErr)
    }

    @Test
    fun `scientific functions and constants evaluate accurately`() {
        val sqrtRes = MathEngine.evaluate("sqrt(144)") as EvalResult.Success
        assertEquals("12", sqrtRes.canonicalText)

        val powRes = MathEngine.evaluate("2^10") as EvalResult.Success
        assertEquals("1024", powRes.canonicalText)

        val rightAssocPow = MathEngine.evaluate("2^3^2") as EvalResult.Success
        assertEquals("512", rightAssocPow.canonicalText)

        val sinDeg = MathEngine.evaluate("sin(30)", AngleUnit.DEG) as EvalResult.Success
        assertEquals("0.5", sinDeg.canonicalText)

        val cosDeg = MathEngine.evaluate("cos(60)", AngleUnit.DEG) as EvalResult.Success
        assertEquals("0.5", cosDeg.canonicalText)

        val sinRad = MathEngine.evaluate("sin(π/2)", AngleUnit.RAD) as EvalResult.Success
        assertEquals("1", sinRad.canonicalText)

        val logRes = MathEngine.evaluate("log(1000)") as EvalResult.Success
        assertEquals("3", logRes.canonicalText)

        val lnRes = MathEngine.evaluate("ln(e)") as EvalResult.Success
        assertEquals("1", lnRes.canonicalText)

        val factRes = MathEngine.evaluate("5!") as EvalResult.Success
        assertEquals("120", factRes.canonicalText)

        val piRes = MathEngine.evaluate("π") as EvalResult.Success
        assertTrue(kotlin.math.abs(piRes.value - PI) < 1e-9)
    }

    @Test
    fun `scientific domain errors return MATH_DOMAIN`() {
        assertEquals(EvalResult.Error(CalcError.MATH_DOMAIN), MathEngine.evaluate("sqrt(-4)"))
        assertEquals(EvalResult.Error(CalcError.MATH_DOMAIN), MathEngine.evaluate("ln(0)"))
        assertEquals(EvalResult.Error(CalcError.MATH_DOMAIN), MathEngine.evaluate("tan(90)", AngleUnit.DEG))
        assertEquals(EvalResult.Error(CalcError.MATH_DOMAIN), MathEngine.evaluate("asin(2)", AngleUnit.DEG))
    }

    @Test
    fun `persian digits and formatting work in both modes`() {
        val r = MathEngine.evaluate("۱۲×۵") as EvalResult.Success
        assertEquals("60", r.canonicalText)

        assertEquals(
            "۱٬۲۳۴٫۵",
            NumberFormatter.formatNumber("1234.5", NumberFormatMode.PERSIAN, useGrouping = true),
        )
        assertEquals(
            "1,234.5",
            NumberFormatter.formatNumber("1234.5", NumberFormatMode.ENGLISH, useGrouping = true),
        )
        assertEquals(
            "1234.5",
            NumberFormatter.formatNumber("1234.5", NumberFormatMode.ENGLISH, useGrouping = false),
        )
    }

    @Test
    fun `expression editor sign toggle and backspace behave cleanly`() {
        assertEquals("-42", ExpressionEditor.toggleSign("42"))
        assertEquals("42", ExpressionEditor.toggleSign("-42"))
        assertEquals("5+(-12)", ExpressionEditor.toggleSign("5+12"))
        assertEquals("5+12", ExpressionEditor.toggleSign("5+(-12)"))
        assertEquals("2+", ExpressionEditor.backspace("2+sin("))
    }
}
