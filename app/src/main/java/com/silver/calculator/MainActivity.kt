package com.silver.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.silver.calculator.currency.CurrencyViewModel
import com.silver.calculator.ui.CalculatorScreen
import com.silver.calculator.ui.CalculatorViewModel
import com.silver.calculator.ui.theme.SilverCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CalculatorViewModel = viewModel()
            val currencyViewModel: CurrencyViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()
            val currencyState by currencyViewModel.uiState.collectAsState()

            LaunchedEffect(state.isDarkTheme) {
                val style = if (state.isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            SilverCalculatorTheme(darkTheme = state.isDarkTheme) {
                CalculatorScreen(
                    state = state,
                    viewModel = viewModel,
                    currencyState = currencyState,
                    currencyViewModel = currencyViewModel
                )
            }
        }
    }
}
