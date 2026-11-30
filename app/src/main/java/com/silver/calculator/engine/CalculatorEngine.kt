package com.silver.calculator.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

sealed class EvalResult {
    data class Success(val formatted: String, val value: BigDecimal) : EvalResult()
    data class Error(val message: String) : EvalResult()
}

object CalculatorEngine {
    private val MATH_CONTEXT = MathContext(16, RoundingMode.HALF_UP)

    fun evaluate(rawExpression: String): EvalResult {
        val cleaned = rawExpression
            .trim()
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace(",", "")

        if (cleaned.isEmpty()) {
            return EvalResult.Success("0", BigDecimal.ZERO)
        }

        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Success("0", BigDecimal.ZERO)
            val value = parseExpression(tokens)
            EvalResult.Success(formatBigDecimal(value), value)
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            EvalResult.Error(e.message ?: "Invalid expression")
        }
    }

    fun formatBigDecimal(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }

        val plain = normalized.toPlainString()
        // Use scientific notation for extremely long numbers
        if (plain.replace("-", "").replace(".", "").length > 14) {
            return normalized.round(MathContext(10, RoundingMode.HALF_UP)).toString()
        }
        return plain
    }

    private sealed class Token {
        data class Number(val value: BigDecimal, val isPercent: Boolean = false) : Token()
        data class Op(val symbol: Char) : Token()
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var hasDot = ch == '.'
                    i++
                    while (i < expr.length && (expr[i].isDigit() || (expr[i] == '.' && !hasDot))) {
                        if (expr[i] == '.') hasDot = true
                        i++
                    }
                    val numStr = expr.substring(start, i)
                    if (numStr == ".") throw IllegalArgumentException("Invalid number")
                    var isPercent = false
                    if (i < expr.length && expr[i] == '%') {
                        isPercent = true
                        i++
                    }
                    tokens.add(Token.Number(BigDecimal(numStr), isPercent))
                }
                ch == '-' && (tokens.isEmpty() || tokens.last() is Token.Op) -> {
                    // Unary minus
                    i++
                    while (i < expr.length && expr[i].isWhitespace()) i++
                    if (i >= expr.length || (!expr[i].isDigit() && expr[i] != '.')) {
                        throw IllegalArgumentException("Incomplete negative number")
                    }
                    val start = i
                    var hasDot = expr[i] == '.'
                    i++
                    while (i < expr.length && (expr[i].isDigit() || (expr[i] == '.' && !hasDot))) {
                        if (expr[i] == '.') hasDot = true
                        i++
                    }
                    val numStr = expr.substring(start, i)
                    if (numStr == ".") throw IllegalArgumentException("Invalid number")
                    var isPercent = false
                    if (i < expr.length && expr[i] == '%') {
                        isPercent = true
                        i++
                    }
                    tokens.add(Token.Number(BigDecimal("-$numStr"), isPercent))
                }
                ch in charArrayOf('+', '-', '*', '/') -> {
                    tokens.add(Token.Op(ch))
                    i++
                }
                else -> throw IllegalArgumentException("Unexpected character: $ch")
            }
        }
        return tokens
    }

    private fun parseExpression(tokens: List<Token>): BigDecimal {
        var pos = 0

        fun peek(): Token? = tokens.getOrNull(pos)

        fun parseFactor(): BigDecimal {
            val tok = peek() ?: throw IllegalArgumentException("Unexpected end of expression")
            if (tok is Token.Number) {
                pos++
                return if (tok.isPercent) {
                    tok.value.divide(BigDecimal(100), MATH_CONTEXT)
                } else {
                    tok.value
                }
            }
            throw IllegalArgumentException("Expected number")
        }

        fun parseTerm(): BigDecimal {
            var left = parseFactor()
            while (true) {
                val op = peek() as? Token.Op ?: break
                if (op.symbol != '*' && op.symbol != '/') break
                pos++
                val right = parseFactor()
                left = if (op.symbol == '*') {
                    left.multiply(right, MATH_CONTEXT)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        throw ArithmeticException("Cannot divide by zero")
                    }
                    left.divide(right, MATH_CONTEXT)
                }
            }
            return left
        }

        var left = parseTerm()
        while (true) {
            val op = peek() as? Token.Op ?: break
            if (op.symbol != '+' && op.symbol != '-') break
            pos++
            // Check if the right operand is a single percentage token (e.g. 200 + 10% = 220)
            val nextTok = peek()
            val afterNext = tokens.getOrNull(pos + 1)
            val right = if (
                nextTok is Token.Number &&
                nextTok.isPercent &&
                (afterNext == null || (afterNext is Token.Op && (afterNext.symbol == '+' || afterNext.symbol == '-')))
            ) {
                pos++
                left.multiply(nextTok.value, MATH_CONTEXT).divide(BigDecimal(100), MATH_CONTEXT)
            } else {
                parseTerm()
            }

            left = if (op.symbol == '+') {
                left.add(right, MATH_CONTEXT)
            } else {
                left.subtract(right, MATH_CONTEXT)
            }
        }

        if (pos < tokens.size) {
            throw IllegalArgumentException("Invalid syntax")
        }
        return left
    }
}
