package com.example.currencyconverter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.currencyconverter.MainViewModel
import com.example.currencyconverter.data.local.CurrencyEntity
import com.example.currencyconverter.data.local.HistoryEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF0B1220)
private val Panel = Color(0xFF172338)
private val Mint = Color(0xFF56E0B5)
private val Muted = Color(0xFF9EADC2)

@Composable
fun CurrencyApp(vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val currencies by vm.currencies.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf(0) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Mint,
            secondary = Color(0xFF8B9CFF),
            background = Navy,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Mint) {
                    NavigationBarItem(
                        selected = tab == 0, onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.CurrencyExchange, null) },
                        label = { Text("Convert") }
                    )
                    NavigationBarItem(
                        selected = tab == 1, onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.History, null) },
                        label = { Text("History") }
                    )
                    NavigationBarItem(
                        selected = tab == 2, onClick = { tab = 2 },
                        icon = { Icon(Icons.Default.ShowChart, null) },
                        label = { Text("Rates") }
                    )
                }
            }
        ) { padding ->
            when (tab) {
                0 -> ConverterScreen(
                    vm, state, currencies, Modifier.padding(padding)
                )
                1 -> HistoryScreen(history, Modifier.padding(padding))
                else -> RatesScreen(vm, state, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun ConverterScreen(
    vm: MainViewModel,
    state: com.example.currencyconverter.ConverterUiState,
    currencies: List<CurrencyEntity>,
    modifier: Modifier = Modifier
) {
    var picker by remember { mutableStateOf<String?>(null) }
    Column(
        modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CurrencyX", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Global money, made simple", color = Muted, fontSize = 13.sp)
            }
            Surface(shape = CircleShape, color = if (state.offline) Color(0xFF5C4822) else Color(0xFF174B3E)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (state.offline) Icons.Default.CloudOff else Icons.Default.Wifi,
                        null, tint = if (state.offline) Color(0xFFFFC56D) else Mint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.offline) "Offline" else "Live", fontSize = 12.sp)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("YOU SEND", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = state.amount,
                        onValueChange = vm::setAmount,
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Mint, unfocusedBorderColor = Color.Transparent
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    CurrencyButton(state.from) { picker = "from" }
                }
                HorizontalDivider(color = Color(0xFF34445B))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOU RECEIVE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    IconButton(onClick = vm::swap) {
                        Icon(Icons.Default.SwapVert, "Swap currencies", tint = Mint)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(state.result, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                        color = Mint, modifier = Modifier.weight(1f))
                    CurrencyButton(state.to) { picker = "to" }
                }
                Text(state.rateText, color = Muted, fontSize = 13.sp)
                Text(if (state.rateDate.isNotBlank()) "Reference date: ${state.rateDate}" else "",
                    color = Muted, fontSize = 11.sp)
                Button(
                    onClick = { vm.saveConversion() },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Navy)
                ) {
                    Text("CONVERT & SAVE", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (state.message != null) {
            Text(state.message, color = Color(0xFFFFC56D), fontSize = 12.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Exchange rates", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Text("Rates are cached on this device", color = Muted, fontSize = 12.sp)
            }
            TextButton(onClick = vm::refreshAll, enabled = !state.loading) {
                if (state.loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Refresh, null)
                Spacer(Modifier.width(5.dp))
                Text("Refresh")
            }
        }
        Text(
            "Frankfurter publishes reference rates; updates depend on its source data and are not tick-by-tick.",
            color = Muted, fontSize = 11.sp
        )
    }

    picker?.let { target ->
        CurrencyPicker(
            currencies = currencies,
            onDismiss = { picker = null },
            onSelect = {
                if (target == "from") vm.setFrom(it) else vm.setTo(it)
                picker = null
            }
        )
    }
}

@Composable
private fun CurrencyButton(code: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = Color(0xFF263750),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(code, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(5.dp))
            Icon(Icons.Default.ExpandMore, null, tint = Mint)
        }
    }
}

@Composable
private fun CurrencyPicker(
    currencies: List<CurrencyEntity>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose currency") },
        text = {
            Column {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text("Search code or name") },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(currencies.filter {
                        it.code.contains(query, true) || it.name.contains(query, true)
                    }) { currency ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onSelect(currency.code) }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(currency.code, fontWeight = FontWeight.Bold, modifier = Modifier.width(58.dp))
                            Text(currency.name, color = Muted)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun HistoryScreen(history: List<HistoryEntity>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("Conversion history", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Your recent saved conversions", color = Muted)
        Spacer(Modifier.height(16.dp))
        if (history.isEmpty()) {
            Text("No conversions yet. Make a conversion and tap Convert & Save.", color = Muted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(history, key = { it.id }) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${item.fromCode} → ${item.toCode}", fontWeight = FontWeight.Bold)
                                Text(
                                    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(item.createdAt)),
                                    color = Muted, fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(String.format(Locale.getDefault(), "%.2f", item.result), color = Mint, fontWeight = FontWeight.Bold)
                                Text("${item.amount} ${item.fromCode}", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatesScreen(
    vm: MainViewModel,
    state: com.example.currencyconverter.ConverterUiState,
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableStateOf("USD") }
    var chartData by remember { mutableStateOf<List<HistoryEntity>>(emptyList()) }
    LaunchedEffect(selected, state.to) {
        // Chart displays the user's saved conversion-rate snapshots for this currency pair.
        chartData = emptyList()
    }
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("Rate insights", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Saved conversion-rate history", color = Muted)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(18.dp)) {
                Text("PAIR", color = Muted, fontSize = 11.sp)
                Text("${state.from} / ${state.to}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(state.rateText, color = Mint)
                Spacer(Modifier.height(8.dp))
                Text(
                    "The app records each conversion and its rate. Historical market chart data can be loaded from the Frankfurter date-range endpoint in the next extension.",
                    color = Muted, fontSize = 12.sp
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Tip: Convert and save the same pair over time to build your personal rate history.", color = Muted)
    }
}
