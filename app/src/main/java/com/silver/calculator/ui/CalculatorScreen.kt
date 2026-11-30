package com.silver.calculator.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silver.calculator.currency.CurrencyConverterContent
import com.silver.calculator.currency.CurrencyUiState
import com.silver.calculator.currency.CurrencyViewModel
import com.silver.calculator.ui.theme.LocalSilverPalette

private enum class SilverTab {
    CALCULATOR, CONVERTER
}

private enum class KeyStyle {
    NUMBER, FUNCTION, OPERATOR, EQUALS
}

private data class CalcKey(
    val label: String,
    val style: KeyStyle,
    val icon: ImageVector? = null,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel,
    currencyState: CurrencyUiState? = null,
    currencyViewModel: CurrencyViewModel? = null
) {
    val palette = LocalSilverPalette.current
    val haptics = LocalHapticFeedback.current
    var activeTab by remember { mutableStateOf(SilverTab.CALCULATOR) }

    fun perform(action: () -> Unit) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        action()
    }

    val rows = listOf(
        listOf(
            CalcKey("AC", KeyStyle.FUNCTION) { perform(viewModel::onClear) },
            CalcKey("+/-", KeyStyle.FUNCTION) { perform(viewModel::onToggleSign) },
            CalcKey("%", KeyStyle.FUNCTION) { perform(viewModel::onPercent) },
            CalcKey("÷", KeyStyle.OPERATOR) { perform { viewModel.onOperator("÷") } }
        ),
        listOf(
            CalcKey("7", KeyStyle.NUMBER) { perform { viewModel.onDigit("7") } },
            CalcKey("8", KeyStyle.NUMBER) { perform { viewModel.onDigit("8") } },
            CalcKey("9", KeyStyle.NUMBER) { perform { viewModel.onDigit("9") } },
            CalcKey("×", KeyStyle.OPERATOR) { perform { viewModel.onOperator("×") } }
        ),
        listOf(
            CalcKey("4", KeyStyle.NUMBER) { perform { viewModel.onDigit("4") } },
            CalcKey("5", KeyStyle.NUMBER) { perform { viewModel.onDigit("5") } },
            CalcKey("6", KeyStyle.NUMBER) { perform { viewModel.onDigit("6") } },
            CalcKey("-", KeyStyle.OPERATOR) { perform { viewModel.onOperator("-") } }
        ),
        listOf(
            CalcKey("1", KeyStyle.NUMBER) { perform { viewModel.onDigit("1") } },
            CalcKey("2", KeyStyle.NUMBER) { perform { viewModel.onDigit("2") } },
            CalcKey("3", KeyStyle.NUMBER) { perform { viewModel.onDigit("3") } },
            CalcKey("+", KeyStyle.OPERATOR) { perform { viewModel.onOperator("+") } }
        ),
        listOf(
            CalcKey("0", KeyStyle.NUMBER) { perform { viewModel.onDigit("0") } },
            CalcKey(".", KeyStyle.NUMBER) { perform(viewModel::onDecimal) },
            CalcKey("DEL", KeyStyle.FUNCTION, Icons.AutoMirrored.Rounded.Backspace) {
                perform(viewModel::onDelete)
            },
            CalcKey("=", KeyStyle.EQUALS) { perform(viewModel::onEquals) }
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.backgroundTop, palette.backgroundBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Silver Calculator",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    ),
                    color = palette.accentSilver
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeTab == SilverTab.CALCULATOR) {
                        IconButton(onClick = { viewModel.onSetShowHistory(true) }) {
                            BadgedBox(
                                badge = {
                                    if (state.history.isNotEmpty()) {
                                        Badge {
                                            Text(text = state.history.size.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = "Calculation History",
                                    tint = palette.accentSilver
                                )
                            }
                        }
                    }

                    IconButton(onClick = viewModel::onToggleTheme) {
                        Icon(
                            imageVector = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = palette.accentSilver
                        )
                    }
                }
            }

            if (currencyState != null && currencyViewModel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.displaySurface)
                        .border(1.dp, palette.displayBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        SilverTab.CALCULATOR to "Calculator",
                        SilverTab.CONVERTER to "Currency"
                    ).forEach { (tab, title) ->
                        val selected = activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) palette.equalsKey else Color.Transparent
                                )
                                .clickable { activeTab = tab }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) palette.equalsKeyText else palette.subtleText
                            )
                        }
                    }
                }
            }

            if (activeTab == SilverTab.CONVERTER && currencyState != null && currencyViewModel != null) {
                CurrencyConverterContent(
                    state = currencyState,
                    viewModel = currencyViewModel,
                    modifier = Modifier.weight(1f)
                )
            } else {

            // Display Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.displaySurface)
                    .border(1.dp, palette.displayBorder, RoundedCornerShape(28.dp))
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                val exprText = state.expression.ifEmpty { "0" }
                val exprFontSize = when {
                    exprText.length > 18 -> 32.sp
                    exprText.length > 12 -> 42.sp
                    else -> 54.sp
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Text(
                        text = exprText,
                        fontSize = exprFontSize,
                        lineHeight = exprFontSize * 1.15f,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFEF4444),
                        textAlign = TextAlign.End
                    )
                } else if (state.previewResult.isNotEmpty()) {
                    Text(
                        text = "= ${state.previewResult}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Normal,
                        color = palette.subtleText,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // Keypad Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { key ->
                            CalculatorKeyButton(
                                key = key,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                            )
                        }
                    }
                }
            }
            }
        }
    }

    if (state.showHistory) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.onSetShowHistory(false) },
            containerColor = palette.displaySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calculation History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.history.isNotEmpty()) {
                        TextButton(onClick = viewModel::onClearHistory) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Clear History",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Clear")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (state.history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No calculations yet",
                            color = palette.subtleText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(state.history) { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { viewModel.onSelectHistoryItem(item) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = item.expression,
                                    color = palette.subtleText,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "= ${item.result}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            HorizontalDivider(color = palette.displayBorder.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorKeyButton(
    key: CalcKey,
    modifier: Modifier = Modifier
) {
    val palette = LocalSilverPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        label = "keyScale"
    )

    val (bgColor, textColor) = when (key.style) {
        KeyStyle.NUMBER -> palette.numberKey to palette.numberKeyText
        KeyStyle.FUNCTION -> palette.functionKey to palette.functionKeyText
        KeyStyle.OPERATOR -> palette.operatorKey to palette.operatorKeyText
        KeyStyle.EQUALS -> palette.equalsKey to palette.equalsKeyText
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = palette.displayBorder.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = key.onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (key.icon != null) {
            Icon(
                imageVector = key.icon,
                contentDescription = key.label,
                tint = textColor,
                modifier = Modifier.size(26.dp)
            )
        } else {
            Text(
                text = key.label,
                fontSize = if (key.label.length > 1) 22.sp else 28.sp,
                fontWeight = if (key.style == KeyStyle.EQUALS || key.style == KeyStyle.OPERATOR) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                },
                color = textColor
            )
        }
    }
}
