package com.example.domain.math

enum class NumberFormatMode {
    PERSIAN,
    ENGLISH,
}

object NumberFormatter {

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String = MathEngine.normalizeInput(input)

    fun formatNumber(
        canonicalNumber: String,
        mode: NumberFormatMode,
        useGrouping: Boolean,
    ): String {
        if (canonicalNumber.isEmpty()) return ""
        val grouped = if (useGrouping) applyGrouping(canonicalNumber, mode) else canonicalNumber
        val withLocalizedDecimal = if (mode == NumberFormatMode.PERSIAN) {
            grouped.replace('.', '٫')
        } else {
            grouped
        }
        return if (mode == NumberFormatMode.PERSIAN) {
            toPersianDigits(withLocalizedDecimal)
        } else {
            withLocalizedDecimal
        }
    }

    fun formatExpressionForDisplay(
        expression: String,
        mode: NumberFormatMode,
        useGrouping: Boolean,
    ): String {
        if (expression.isEmpty()) return ""
        val pretty = expression
            .replace("*", "×")
            .replace("/", "÷")
            .replace("sqrt(", "√(")

        // Tokenize numeric spans to apply grouping cleanly while preserving operators/functions
        val sb = StringBuilder(pretty.length + 8)
        var i = 0
        while (i < pretty.length) {
            val ch = pretty[i]
            if (ch.isDigit() || ch == '.') {
                val start = i
                while (i < pretty.length && (pretty[i].isDigit() || pretty[i] == '.')) {
                    i++
                }
                val numSlice = pretty.substring(start, i)
                sb.append(formatNumber(numSlice, mode, useGrouping))
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    private fun applyGrouping(numberText: String, mode: NumberFormatMode): String {
        if (numberText.contains('E') || numberText.contains('e')) return numberText
        val isNegative = numberText.startsWith("-")
        val body = if (isNegative) numberText.substring(1) else numberText
        val dotIndex = body.indexOf('.')
        val intPart = if (dotIndex >= 0) body.substring(0, dotIndex) else body
        val fracPart = if (dotIndex >= 0) body.substring(dotIndex) else ""

        if (intPart.length <= 3) return numberText

        val separator = if (mode == NumberFormatMode.PERSIAN) '٬' else ','
        val groupedInt = StringBuilder(intPart.length + intPart.length / 3)
        var count = 0
        for (idx in intPart.length - 1 downTo 0) {
            groupedInt.append(intPart[idx])
            count++
            if (count % 3 == 0 && idx > 0) {
                groupedInt.append(separator)
            }
        }
        groupedInt.reverse()

        return buildString {
            if (isNegative) append('-')
            append(groupedInt)
            append(fracPart)
        }
    }
}

object ExpressionEditor {

    private val binaryOperators = setOf('+', '-', '*', '/', '^')
    private val functionTokens = listOf(
        "asin(", "acos(", "atan(", "sin(", "cos(", "tan(",
        "sqrt(", "ln(", "log(", "exp(", "abs(",
    )

    fun appendDigit(expr: String, digit: Char): String {
        if (expr == "0") return digit.toString()
        // Prevent leading multiple zeros like 00
        if (expr.endsWith("0") && (expr.length == 1 || expr[expr.length - 2] in binaryOperators + '(')) {
            return expr.dropLast(1) + digit
        }
        return expr + digit
    }

    fun appendDecimal(expr: String): String {
        if (expr.isEmpty()) return "0."
        val last = expr.last()
        if (last in binaryOperators || last == '(') return expr + "0."
        if (last == ')' || last == '%' || last == '!' || last == 'π' || last == 'e') {
            return expr + "*0."
        }
        // Check if current trailing number already contains a dot
        var i = expr.length - 1
        while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
            if (expr[i] == '.') return expr
            i--
        }
        return expr + "."
    }

    fun appendOperator(expr: String, op: Char): String {
        if (expr.isEmpty()) {
            return if (op == '-') "-" else ""
        }
        val last = expr.last()
        if (last == '(') {
            return if (op == '-') "$expr-" else expr
        }
        if (last in binaryOperators) {
            // If expression is just "-" and user presses "+", replace or ignore
            if (expr.length == 1 && expr[0] == '-' && op != '-') return ""
            // Replace trailing operator unless it's like "2*-" and user presses "+"
            if (expr.length >= 2 && expr[expr.length - 2] in binaryOperators) {
                return expr.dropLast(2) + op
            }
            return expr.dropLast(1) + op
        }
        if (last == '.') {
            return expr.dropLast(1) + op
        }
        return expr + op
    }

    fun appendOpenParen(expr: String): String = "$expr("

    fun appendCloseParen(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        if (openCount <= closeCount) return expr
        if (expr.isEmpty()) return expr
        val last = expr.last()
        if (last in binaryOperators || last == '(') return expr
        return "$expr)"
    }

    fun appendSmartParenthesis(expr: String): String {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        if (openCount > closeCount && expr.isNotEmpty()) {
            val last = expr.last()
            if (last.isDigit() || last == ')' || last == '%' || last == '!' || last == 'π' || last == 'e') {
                return "$expr)"
            }
        }
        return "$expr("
    }

    fun appendFunction(expr: String, funcCall: String): String {
        return expr + funcCall
    }

    fun appendConstant(expr: String, constant: String): String {
        return expr + constant
    }

    fun appendPostfix(expr: String, symbol: Char): String {
        if (expr.isEmpty()) return expr
        val last = expr.last()
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
            return expr + symbol
        }
        return expr
    }

    fun toggleSign(expr: String): String {
        if (expr.isEmpty()) return "(-"
        // If expression ends with "(-<number>)" unwrap it
        val wrappedRegex = Regex("""\(\-([0-9.πe]+)\)$""")
        val wrappedMatch = wrappedRegex.find(expr)
        if (wrappedMatch != null) {
            return expr.removeRange(wrappedMatch.range) + wrappedMatch.groupValues[1]
        }

        // If expression is a plain negative number at start: "-123" -> "123"
        if (expr.startsWith("-") && expr.substring(1).all { it.isDigit() || it == '.' }) {
            return expr.substring(1)
        }

        // If expression ends with "(-" remove it
        if (expr.endsWith("(-")) {
            return expr.dropLast(2)
        }
        if (expr == "-") return ""

        // If expression ends with a number or constant, wrap as (-number)
        var i = expr.length - 1
        while (i >= 0 && (expr[i].isDigit() || expr[i] == '.' || expr[i] == 'π' || expr[i] == 'e')) {
            i--
        }
        val numStart = i + 1
        if (numStart < expr.length) {
            val number = expr.substring(numStart)
            return if (numStart == 0) {
                "-$number"
            } else {
                expr.substring(0, numStart) + "(-$number)"
            }
        }

        // Otherwise append "(-"
        return "$expr(-"
    }

    fun backspace(expr: String): String {
        if (expr.isEmpty()) return ""
        for (fn in functionTokens) {
            if (expr.endsWith(fn)) {
                return expr.dropLast(fn.length)
            }
        }
        return expr.dropLast(1)
    }
}
