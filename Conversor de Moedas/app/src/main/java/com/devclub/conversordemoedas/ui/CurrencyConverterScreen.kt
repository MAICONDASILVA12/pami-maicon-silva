package com.devclub.conversordemoedas.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devclub.conversordemoedas.model.Currency
import com.devclub.conversordemoedas.model.SupportedCurrencies
import com.devclub.conversordemoedas.ui.theme.ElectricBlue
import com.devclub.conversordemoedas.ui.theme.EmeraldAccent
import com.devclub.conversordemoedas.ui.theme.ErrorRed
import com.devclub.conversordemoedas.ui.theme.SlateBackground
import com.devclub.conversordemoedas.ui.theme.SlateSurface
import com.devclub.conversordemoedas.ui.theme.SlateSurfaceVariant
import com.devclub.conversordemoedas.ui.theme.TextPrimary
import com.devclub.conversordemoedas.ui.theme.TextSecondary

private enum class CurrencyPickerTarget {
    FROM,
    TO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen(
    viewModel: CurrencyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    var pickerTarget by remember { mutableStateOf<CurrencyPickerTarget?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Conversor de Moedas",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cotações atualizadas em tempo real",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(
                onClick = { viewModel.convert(forceRefresh = true) },
                enabled = !uiState.isLoading
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Atualizar cotação",
                    tint = ElectricBlue
                )
            }
        }

        // Main Converter Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = SlateSurface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Amount Input
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Valor",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = uiState.amountInput,
                        onValueChange = viewModel::onAmountChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("0,00", color = TextSecondary) },
                        prefix = {
                            Text(
                                text = "${uiState.fromCurrency.symbol} ",
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.convert(forceRefresh = false)
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = SlateSurfaceVariant,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = ElectricBlue,
                            focusedContainerColor = SlateBackground.copy(alpha = 0.5f),
                            unfocusedContainerColor = SlateBackground.copy(alpha = 0.5f)
                        )
                    )
                }

                // From & To Currency Selectors with Swap Button
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CurrencySelectorField(
                            label = "De:",
                            currency = uiState.fromCurrency,
                            onClick = { pickerTarget = CurrencyPickerTarget.FROM }
                        )

                        CurrencySelectorField(
                            label = "Para:",
                            currency = uiState.toCurrency,
                            onClick = { pickerTarget = CurrencyPickerTarget.TO }
                        )
                    }

                    // Centered Swap Button
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue)
                            .border(3.dp, SlateSurface, CircleShape)
                            .clickable { viewModel.swapCurrencies() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Inverter moedas",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Convert Button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.convert(forceRefresh = true)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.White
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Convertendo...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "Converter",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Error Message
        AnimatedVisibility(visible = uiState.errorMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ErrorRed.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tentar",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.convert(forceRefresh = true) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Result Card
        AnimatedVisibility(visible = uiState.convertedAmount != null) {
            val converted = uiState.convertedAmount ?: 0.0
            val parsedInput = SupportedCurrencies.parseAmount(uiState.amountInput) ?: 0.0

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SlateSurface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Resultado",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )

                    Text(
                        text = "${SupportedCurrencies.formatAmount(parsedInput, uiState.fromCurrency)} (${uiState.fromCurrency.code}) =",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Text(
                        text = SupportedCurrencies.formatAmount(converted, uiState.toCurrency),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldAccent
                    )

                    uiState.exchangeRate?.let { rate ->
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = SlateSurfaceVariant
                        )
                        Text(
                            text = "Taxa: 1 ${uiState.fromCurrency.code} = ${SupportedCurrencies.formatRate(rate)} ${uiState.toCurrency.code}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }

                    if (uiState.lastUpdated.isNotBlank()) {
                        Text(
                            text = "Atualizado em: ${uiState.lastUpdated}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    // Currency Picker Bottom Sheet
    pickerTarget?.let { target ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val selectedCurrency = when (target) {
            CurrencyPickerTarget.FROM -> uiState.fromCurrency
            CurrencyPickerTarget.TO -> uiState.toCurrency
        }

        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            sheetState = sheetState,
            containerColor = SlateSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (target == CurrencyPickerTarget.FROM) {
                        "Selecionar moeda de origem"
                    } else {
                        "Selecionar moeda de destino"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(SupportedCurrencies.all) { currency ->
                        val isSelected = currency.code == selectedCurrency.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) ElectricBlue.copy(alpha = 0.16f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    when (target) {
                                        CurrencyPickerTarget.FROM -> viewModel.onFromCurrencyChange(currency)
                                        CurrencyPickerTarget.TO -> viewModel.onToCurrencyChange(currency)
                                    }
                                    pickerTarget = null
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = currency.flag, fontSize = 24.sp)
                                Column {
                                    Text(
                                        text = currency.code,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = currency.name,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selecionada",
                                    tint = ElectricBlue
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CurrencySelectorField(
    label: String,
    currency: Currency,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SlateBackground.copy(alpha = 0.5f))
                .border(1.dp, SlateSurfaceVariant, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = currency.flag, fontSize = 24.sp)
                Column {
                    Text(
                        text = currency.code,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = currency.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Escolher moeda",
                tint = TextSecondary,
                modifier = Modifier.padding(end = 36.dp)
            )
        }
    }
}
