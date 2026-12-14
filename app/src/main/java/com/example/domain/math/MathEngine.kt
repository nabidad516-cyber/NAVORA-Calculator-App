package com.example.domain.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit {
    DEG,
    RAD,
}

enum class CalcError {
    DIVISION_BY_ZERO,
    INVALID_EXPRESSION,
    MATH_DOMAIN,
}

sealed interface EvalResult {
    data class Success(val value: Double, val canonicalText: String) : EvalResult
    data class Error(val error: CalcError) : EvalResult
}

object MathEngine {

    private const val EPSILON = 1e-12
    private val FORMAT_CONTEXT = MathContext(12, RoundingMode.HALF_UP)

    fun evaluate(
        rawExpression: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        autoCloseParentheses: Boolean = true,
    ): EvalResult {
        val normalized = normalizeInput(rawExpression)
        if (normalized.isEmpty()) {
            return EvalResult.Error(CalcError.INVALID_EXPRESSION)
        }

        val balanced = if (autoCloseParentheses) balanceParentheses(normalized) else normalized

        val tokens = try {
            tokenize(balanced)
        } catch (_: SyntaxException) {
            return EvalResult.Error(CalcError.INVALID_EXPRESSION)
        }

        if (tokens.isEmpty()) {
            return EvalResult.Error(CalcError.INVALID_EXPRESSION)
        }

        val parser = Parser(tokens, angleUnit)
        return try {
            val value = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return EvalResult.Error(CalcError.INVALID_EXPRESSION)
            }
            if (value.isNaN()) {
                return EvalResult.Error(CalcError.MATH_DOMAIN)
            }
            if (value.isInfinite()) {
                return EvalResult.Error(CalcError.MATH_DOMAIN)
            }
            val cleaned = cleanDouble(value)
            EvalResult.Success(cleaned, formatCanonical(cleaned))
        } catch (_: DivisionByZeroException) {
            EvalResult.Error(CalcError.DIVISION_BY_ZERO)
        } catch (_: MathDomainException) {
            EvalResult.Error(CalcError.MATH_DOMAIN)
        } catch (_: SyntaxException) {
            EvalResult.Error(CalcError.INVALID_EXPRESSION)
        }
    }

    fun normalizeInput(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                '٫' -> sb.append('.')
                '٬', ',', ' ' -> Unit // strip grouping separators and whitespace
                '×' -> sb.append('*')
                '÷' -> sb.append('/')
                '−', '–', '—' -> sb.append('-')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun balanceParentheses(expr: String): String {
        var openCount = 0
        for (ch in expr) {
            if (ch == '(') openCount++
            else if (ch == ')') {
                if (openCount > 0) openCount--
            }
        }
        if (openCount <= 0) return expr
        return buildString(expr.length + openCount) {
            append(expr)
            repeat(openCount) { append(')') }
        }
    }

    private fun cleanDouble(value: Double): Double {
        if (abs(value) < 1e-13) return 0.0
        return value
    }

    fun formatCanonical(value: Double): String {
        if (value == 0.0) return "0"
        if (value.isNaN() || value.isInfinite()) return "Error"

        val absVal = abs(value)
        if (absVal >= 1e12 || (absVal > 0 && absVal < 1e-9)) {
            val bd = BigDecimal.valueOf(value).round(MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros()
            return bd.toString().replace("E+", "E")
        }

        val bd = BigDecimal.valueOf(value)
            .round(FORMAT_CONTEXT)
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Constant(val value: Double) : Token
        data class Func(val name: String) : Token
        data class Op(val symbol: Char) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    private fun tokenize(input: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        if (dotCount > 1) throw SyntaxException()
                        i++
                    }
                    // Support scientific notation like 1E5 or 1e-5 when 'E' or 'e' is followed by digits or +/-digits
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e') && isExponentStart(input, i)) {
                        i++ // skip E/e
                        if (i < input.length && (input[i] == '+' || input[i] == '-')) i++
                        val expDigitsStart = i
                        while (i < input.length && input[i].isDigit()) i++
                        if (i == expDigitsStart) throw SyntaxException()
                    }
                    val numStr = input.substring(start, i)
                    if (numStr == ".") throw SyntaxException()
                    val parsed = numStr.toDoubleOrNull() ?: throw SyntaxException()
                    raw.add(Token.Number(parsed))
                }

                c == 'π' -> {
                    raw.add(Token.Constant(PI))
                    i++
                }

                c == 'e' -> {
                    if (input.startsWith("exp", i)) {
                        raw.add(Token.Func("exp"))
                        i += 3
                    } else {
                        raw.add(Token.Constant(kotlin.math.E))
                        i++
                    }
                }

                c == '√' -> {
                    raw.add(Token.Func("sqrt"))
                    i++
                }

                c.isLetter() -> {
                    val start = i
                    while (i < input.length && (input[i].isLetter() || input[i].isDigit())) {
                        i++
                    }
                    val word = input.substring(start, i).lowercase()
                    when (word) {
                        "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt", "exp", "abs" -> {
                            raw.add(Token.Func(word))
                        }
                        "pi" -> raw.add(Token.Constant(PI))
                        else -> throw SyntaxException()
                    }
                }

                c == '(' -> {
                    raw.add(Token.LParen)
                    i++
                }

                c == ')' -> {
                    raw.add(Token.RParen)
                    i++
                }

                c == '%' -> {
                    raw.add(Token.Percent)
                    i++
                }

                c == '!' -> {
                    raw.add(Token.Factorial)
                    i++
                }

                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    raw.add(Token.Op(c))
                    i++
                }

                else -> throw SyntaxException()
            }
        }

        // Insert implicit multiplication tokens where mathematically implied:
        // e.g. 2(, )2, )(, 2pi, 2sin(, )pi, %2, !(
        val result = ArrayList<Token>(raw.size * 2)
        for (idx in raw.indices) {
            val current = raw[idx]
            if (idx > 0) {
                val prev = raw[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RParen ||
                    prev is Token.Percent ||
                    prev is Token.Factorial
                val currStartsValue = current is Token.Number ||
                    current is Token.Constant ||
                    current is Token.Func ||
                    current is Token.LParen

                if (prevEndsValue && currStartsValue) {
                    result.add(Token.Op('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private fun isExponentStart(input: String, eIndex: Int): Boolean {
        var j = eIndex + 1
        if (j >= input.length) return false
        if (input[j] == '+' || input[j] == '-') j++
        return j < input.length && input[j].isDigit()
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit,
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun advance(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                    advance()
                    val right = parseTerm()
                    left = if (next.symbol == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '*' || next.symbol == '/')) {
                    advance()
                    val right = parseUnary()
                    if (next.symbol == '/') {
                        if (abs(right) == 0.0) throw DivisionByZeroException()
                        left /= right
                    } else {
                        left *= right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val next = peek()
            if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                advance()
                val operand = parseUnary()
                return if (next.symbol == '-') -operand else operand
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val next = peek()
            if (next is Token.Op && next.symbol == '^') {
                advance()
                // Right-associative; unary minus on exponent allowed (e.g. 2^-3)
                val exponent = parseUnary()
                if (base == 0.0 && exponent < 0.0) throw DivisionByZeroException()
                val res = base.pow(exponent)
                if (res.isNaN() || res.isInfinite()) throw MathDomainException()
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        advance()
                        value /= 100.0
                    }
                    is Token.Factorial -> {
                        advance()
                        value = computeFactorial(value)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw SyntaxException()
            return when (token) {
                is Token.Number -> {
                    advance()
                    token.value
                }
                is Token.Constant -> {
                    advance()
                    token.value
                }
                is Token.LParen -> {
                    advance()
                    val inner = parseExpression()
                    if (peek() !is Token.RParen) throw SyntaxException()
                    advance()
                    inner
                }
                is Token.Func -> {
                    advance()
                    val arg = if (peek() is Token.LParen) {
                        advance()
                        val inner = parseExpression()
                        if (peek() !is Token.RParen) throw SyntaxException()
                        advance()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw SyntaxException()
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = toRadiansIfNeeded(arg)
                    val s = sin(rad)
                    if (abs(s) < EPSILON) 0.0 else s
                }
                "cos" -> {
                    val rad = toRadiansIfNeeded(arg)
                    val c = cos(rad)
                    if (abs(c) < EPSILON) 0.0 else c
                }
                "tan" -> {
                    val rad = toRadiansIfNeeded(arg)
                    val c = cos(rad)
                    if (abs(c) < EPSILON) throw MathDomainException()
                    val t = tan(rad)
                    if (abs(t) < EPSILON) 0.0 else t
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathDomainException()
                    fromRadiansIfNeeded(asin(arg))
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathDomainException()
                    fromRadiansIfNeeded(acos(arg))
                }
                "atan" -> fromRadiansIfNeeded(atan(arg))
                "sqrt" -> {
                    if (arg < 0.0) throw MathDomainException()
                    sqrt(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw MathDomainException()
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw MathDomainException()
                    log10(arg)
                }
                "exp" -> {
                    val res = exp(arg)
                    if (res.isInfinite()) throw MathDomainException()
                    res
                }
                "abs" -> abs(arg)
                else -> throw SyntaxException()
            }
        }

        private fun toRadiansIfNeeded(angle: Double): Double {
            return if (angleUnit == AngleUnit.DEG) Math.toRadians(angle) else angle
        }

        private fun fromRadiansIfNeeded(radians: Double): Double {
            return if (angleUnit == AngleUnit.DEG) Math.toDegrees(radians) else radians
        }

        private fun computeFactorial(value: Double): Double {
            if (value < 0.0 || value > 170.0) throw MathDomainException()
            val intVal = value.toInt()
            if (abs(value - intVal.toDouble()) > EPSILON) throw MathDomainException()
            var acc = 1.0
            for (k in 2..intVal) {
                acc *= k
            }
            return acc
        }
    }

    private class SyntaxException : RuntimeException()
    private class DivisionByZeroException : RuntimeException()
    private class MathDomainException : RuntimeException()
}
