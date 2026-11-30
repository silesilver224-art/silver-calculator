package com.silver.calculator.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {
    @Test
    fun basicFlowUpdatesDisplayAndHistory() {
        val vm = CalculatorViewModel()
        vm.onDigit("2")
        vm.onDigit("5")
        vm.onOperator("+")
        vm.onDigit("1")
        vm.onDigit("5")
        assertEquals("40", vm.uiState.value.previewResult)

        vm.onEquals()
        assertEquals("40", vm.uiState.value.expression)
        assertEquals(1, vm.uiState.value.history.size)
        assertEquals("25+15", vm.uiState.value.history.first().expression)
    }

    @Test
    fun clearDeleteAndThemeToggleWork() {
        val vm = CalculatorViewModel()
        assertTrue(vm.uiState.value.isDarkTheme)
        vm.onToggleTheme()
        assertFalse(vm.uiState.value.isDarkTheme)

        vm.onDigit("9")
        vm.onDigit("8")
        vm.onDelete()
        assertEquals("9", vm.uiState.value.expression)

        vm.onClear()
        assertEquals("", vm.uiState.value.expression)
    }

    @Test
    fun toggleSignAndDecimalWork() {
        val vm = CalculatorViewModel()
        vm.onDigit("5")
        vm.onDecimal()
        vm.onDigit("5")
        vm.onToggleSign()
        assertEquals("-5.5", vm.uiState.value.expression)
        vm.onToggleSign()
        assertEquals("5.5", vm.uiState.value.expression)
    }
}
