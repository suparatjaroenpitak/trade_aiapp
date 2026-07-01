package com.aitrade.app.presentation.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aitrade.app.domain.model.Holding
import com.aitrade.app.domain.model.TradeItem
import com.aitrade.app.ui.theme.*

@Composable
fun PortfolioScreen(
    viewModel: PortfolioViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = listOf("Holdings", "Trade History")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {
        Text(
            text = "Portfolio",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(12.dp))

        uiState.portfolio?.let { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Total Balance",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("$${String.format("%,.2f", p.totalBalance)}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total PnL",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                "${if (p.totalPnl >= 0) "+" else ""}$${String.format("%,.2f", p.totalPnl)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (p.totalPnl >= 0) ChartGreen else ChartRed,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Invested: $${String.format("%,.2f", p.totalInvested)}",
                        style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
            selectedTabIndex = uiState.selectedTab,
            containerColor = DarkSurface,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = uiState.selectedTab == index,
                    onClick = { viewModel.setTab(index) },
                    text = { Text(title) },
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (uiState.selectedTab) {
            0 -> HoldingsList(uiState.portfolio?.holdings ?: emptyList())
            1 -> TradeHistoryList(uiState.trades)
        }
    }
}

@Composable
private fun HoldingsList(holdings: List<Holding>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (holdings.isEmpty()) {
            item {
                Text("No holdings", color = TextSecondary,
                    modifier = Modifier.padding(16.dp))
            }
        }
        items(holdings) { h ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(h.symbol, style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("${String.format("%.6f", h.quantity)} @ ${formatPrice(h.averagePrice)}",
                            style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$${String.format("%,.2f", h.currentValue)}",
                            style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("${if (h.pnl >= 0) "+" else ""}${String.format("%.2f", h.pnlPercent)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (h.pnl >= 0) ChartGreen else ChartRed)
                    }
                }
                LinearProgressIndicator(
                    progress = { (h.allocationPercent / 100f).toFloat() },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color(0xFF2A2A3E),
                )
            }
        }
    }
}

@Composable
private fun TradeHistoryList(trades: List<TradeItem>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (trades.isEmpty()) {
            item { Text("No trades yet", color = TextSecondary, modifier = Modifier.padding(16.dp)) }
        }
        items(trades) { t ->
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.symbol, style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(t.side, style = MaterialTheme.typography.labelSmall,
                                color = if (t.side == "Buy") ChartGreen else AccentRed)
                        }
                        Text("${String.format("%.6f", t.quantity)} @ ${formatPrice(t.entryPrice)}",
                            style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(t.status, style = MaterialTheme.typography.labelSmall,
                            color = if (t.status == "Open") AccentYellow else TextSecondary)
                        t.pnl?.let {
                            Text("${if (it >= 0) "+" else ""}$${String.format("%.2f", it)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (it >= 0) ChartGreen else ChartRed)
                        }
                    }
                }
            }
        }
    }
}

private fun formatPrice(p: Double): String = when {
    p >= 1000 -> String.format("%,.2f", p)
    p >= 1 -> String.format("%.2f", p)
    p >= 0.01 -> String.format("%.4f", p)
    else -> String.format("%.6f", p)
}
