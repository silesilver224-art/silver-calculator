package com.silver.calculator.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {
    @Test
    fun additionAndSubtraction() {
        val add = CalculatorEngine.evaluate("12+30")
        assertTrue(add is EvalResult.Success)
        assertEquals("42", (add as EvalResult.Success).formatted)

        val sub = CalculatorEngine.evaluate("100-45.5")
        assertTrue(sub is EvalResult.Success)
        assertEquals("54.5", (sub as EvalResult.Success).formatted)
    }

    @Test
    fun multiplicationAndDivisionWithPrecedence() {
        val res = CalculatorEngine.evaluate("2+3×4")
        assertTrue(res is EvalResult.Success)
        assertEquals("14", (res as EvalResult.Success).formatted)

        val div = CalculatorEngine.evaluate("9÷2")
        assertTrue(div is EvalResult.Success)
        assertEquals("4.5", (div as EvalResult.Success).formatted)
    }

    @Test
    fun decimalPrecisionAvoidsFloatingPointDrift() {
        val res = CalculatorEngine.evaluate("0.1+0.2")
        assertTrue(res is EvalResult.Success)
        assertEquals("0.3", (res as EvalResult.Success).formatted)
    }

    @Test
    fun percentagesWorkStandaloneAndContextual() {
        val standalone = CalculatorEngine.evaluate("50%")
        assertEquals("0.5", (standalone as EvalResult.Success).formatted)

        val addPct = CalculatorEngine.evaluate("200+10%")
        assertEquals("220", (addPct as EvalResult.Success).formatted)

        val subPct = CalculatorEngine.evaluate("200-10%")
        assertEquals("180", (subPct as EvalResult.Success).formatted)
    }

    @Test
    fun negativeNumbersEvaluateCorrectly() {
        val res = CalculatorEngine.evaluate("-8+5")
        assertEquals("-3", (res as EvalResult.Success).formatted)

        val mul = CalculatorEngine.evaluate("5×-3")
        assertEquals("-15", (mul as EvalResult.Success).formatted)
    }

    @Test
    fun divideByZeroReturnsError() {
        val res = CalculatorEngine.evaluate("10÷0")
        assertTrue(res is EvalResult.Error)
    }
}
