package com.silver.calculator.currency

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silver.calculator.ui.theme.LocalSilverPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterContent(
    state: CurrencyUiState,
    viewModel: CurrencyViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalSilverPalette.current
    val fromInfo = CurrencyCatalog.findByCode(state.fromCode)
    val toInfo = CurrencyCatalog.findByCode(state.toCode)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Offline / Outdated status banner
        if (state.statusBanner != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF59E0B).copy(alpha = 0.14f))
                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = "Offline status",
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = state.statusBanner,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Source currency card
        CurrencyInputCard(
            label = "From",
            code = state.fromCode,
            name = fromInfo?.name ?: state.fromCode,
            symbol = fromInfo?.symbol ?: state.fromCode,
            amountText = state.amountText,
            isEditable = true,
            onAmountChange = viewModel::onAmountChange,
            onSelectCurrency = { viewModel.onOpenPicker(true) }
        )

        // Swap & Refresh row
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.equalsKey)
                        .clickable { viewModel.onSwapCurrencies() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Swap currencies",
                        tint = palette.equalsKeyText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(palette.functionKey)
                        .border(1.dp, palette.displayBorder, CircleShape)
                        .clickable(enabled = !state.isLoading) { viewModel.refreshRates() },
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.operatorKeyText
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh rates",
                            tint = palette.functionKeyText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Destination currency card
        CurrencyInputCard(
            label = "To",
            code = state.toCode,
            name = toInfo?.name ?: state.toCode,
            symbol = toInfo?.symbol ?: state.toCode,
            amountText = state.convertedResult.ifEmpty { "—" },
            isEditable = false,
            onAmountChange = {},
            onSelectCurrency = { viewModel.onOpenPicker(false) }
        )

        // Exchange rate & timestamp bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.displaySurface)
                .border(1.dp, palette.displayBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = Color(0xFFEF4444),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text(
                            text = state.unitRateText.ifEmpty { "Rate unavailable" },
                            color = palette.operatorKeyText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (state.lastUpdatedText.isNotEmpty()) {
                        Text(
                            text = "Updated: ${state.lastUpdatedText}",
                            color = palette.subtleText,
                            fontSize = 12.sp
                        )
                    }
                }

                if (state.convertedResult.isNotEmpty()) {
                    TextButton(onClick = viewModel::onSaveToHistory) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = "Save conversion",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save")
                    }
                }
            }
        }

        // Recent conversion history
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.displaySurface)
                .border(1.dp, palette.displayBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Conversions",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = palette.accentSilver
                )
                if (state.history.isNotEmpty()) {
                    IconButton(
                        onClick = viewModel::onClearHistory,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear conversion history",
                            tint = palette.subtleText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (state.history.isEmpty()) {
                Text(
                    text = "Tap Save after a conversion to keep it here.",
                    color = palette.subtleText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                state.history.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.onSelectHistoryItem(item) }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.amount} ${item.fromCode} → ${item.result} ${item.toCode}",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.unitRateText,
                            fontSize = 12.sp,
                            color = palette.subtleText
                        )
                    }
                    if (idx < state.history.lastIndex) {
                        HorizontalDivider(color = palette.displayBorder.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }

    // Searchable currency picker bottom sheet
    if (state.pickingForSource != null) {
        val filteredCurrencies = remember(state.searchQuery, state.availableCodes) {
            CurrencyCatalog.search(state.searchQuery, state.availableCodes)
        }

        ModalBottomSheet(
            onDismissRequest = viewModel::onDismissPicker,
            containerColor = palette.displaySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = if (state.pickingForSource == true) {
                        "Select Source Currency"
                    } else {
                        "Select Destination Currency"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Search by code, name, or country") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    items(filteredCurrencies, key = { it.code }) { currency ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.onSelectCurrency(currency.code) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${currency.code} — ${currency.name}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currency.country,
                                    fontSize = 12.sp,
                                    color = palette.subtleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = currency.symbol,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = palette.operatorKeyText
                            )
                        }
                        HorizontalDivider(color = palette.displayBorder.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyInputCard(
    label: String,
    code: String,
    name: String,
    symbol: String,
    amountText: String,
    isEditable: Boolean,
    onAmountChange: (String) -> Unit,
    onSelectCurrency: () -> Unit
) {
    val palette = LocalSilverPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.displaySurface)
            .border(1.dp, palette.displayBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.subtleText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.functionKey)
                    .clickable(onClick = onSelectCurrency)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = code,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = palette.functionKeyText
                    )
                    Text(
                        text = name,
                        fontSize = 11.sp,
                        color = palette.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(105.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = "Choose currency",
                    tint = palette.functionKeyText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (isEditable) {
                BasicTextField(
                    value = amountText,
                    onValueChange = onAmountChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End
                    ),
                    cursorBrush = SolidColor(palette.equalsKey),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0",
                                    fontSize = 32.sp,
                                    color = palette.subtleText,
                                    textAlign = TextAlign.End
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            } else {
                Text(
                    text = "$symbol $amountText",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.operatorKeyText,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
