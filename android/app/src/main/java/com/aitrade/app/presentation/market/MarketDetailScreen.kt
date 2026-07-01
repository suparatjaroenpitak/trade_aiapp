package com.aitrade.app.presentation.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aitrade.app.ui.components.CandlestickChart
import com.aitrade.app.ui.theme.*

@Composable
fun MarketDetailScreen(
    symbol: String,
    viewModel: MarketViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(symbol) {
        viewModel.loadDetail(symbol)
    }

    val intervals = listOf("15m" to "15m", "1h" to "1H", "4h" to "4H", "1d" to "1D", "1w" to "1W")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        uiState.detail?.let { detail ->
            // Header
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = detail.symbol,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatPrice(detail.price),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Text(
                text = "${if (detail.priceChangePercent >= 0) "+" else ""}" +
                        "${String.format("%.2f", detail.priceChangePercent)}%",
                style = MaterialTheme.typography.titleMedium,
                color = if (detail.priceChangePercent >= 0) ChartGreen else ChartRed,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatItem("High 24h", formatPrice(detail.high24h))
                StatItem("Low 24h", formatPrice(detail.low24h))
                StatItem("Volume", formatVolume(detail.volume24h))
                StatItem("Market Cap", formatVolume(detail.marketCap))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Timeframe chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                intervals.forEach { (value, label) ->
                    FilterChip(
                        selected = uiState.selectedInterval == value,
                        onClick = { viewModel.changeInterval(symbol, value) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Chart
            if (uiState.isDetailLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                CandlestickChart(
                    candles = detail.candles,
                    ema7 = detail.indicators?.ema7,
                    ema25 = detail.indicators?.ema25,
                    bollinger = detail.indicators?.bollinger?.let {
                        com.aitrade.app.domain.model.Bollinger(
                            upper = it.upper,
                            middle = it.middle,
                            lower = it.lower,
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Indicators section
            if (detail.indicators != null) {
                IndicatorsSection(detail)
            }

        } ?: run {
            if (uiState.isDetailLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error ?: "Error",
                    color = AccentRed,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Button(
                    onClick = { viewModel.loadDetail(symbol) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
        )
    }
}

@Composable
private fun IndicatorsSection(detail: com.aitrade.app.domain.model.MarketDetail) {
    val ind = detail.indicators ?: return

    Text(
        text = "Indicators",
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        fontWeight = FontWeight.SemiBold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    if (ind.rsi != null && ind.rsi.isNotEmpty()) {
        val lastRsi = ind.rsi.last().value
        IndicatorCard(
            name = "RSI (14)",
            value = String.format("%.1f", lastRsi),
            color = when {
                lastRsi >= 70 -> AccentRed
                lastRsi <= 30 -> ChartGreen
                else -> TextPrimary
            },
            description = when {
                lastRsi >= 70 -> "Overbought"
                lastRsi <= 30 -> "Oversold"
                else -> "Neutral"
            },
        )
    }

    if (ind.macd?.histogram != null && ind.macd.histogram.isNotEmpty()) {
        val lastHist = ind.macd.histogram.last()
        IndicatorCard(
            name = "MACD",
            value = String.format("%.8f", lastHist.value),
            color = if (lastHist.isPositive) ChartGreen else ChartRed,
            description = if (lastHist.isPositive) "Bullish" else "Bearish",
        )
    }

    if (ind.ema7 != null && ind.ema7.isNotEmpty() && ind.ema25 != null && ind.ema25.isNotEmpty()) {
        val e7 = ind.ema7.last().value
        val e25 = ind.ema25.last().value
        IndicatorCard(
            name = "EMA 7/25",
            value = String.format("%.2f", e7 - e25),
            color = if (e7 >= e25) ChartGreen else ChartRed,
            description = if (e7 >= e25) "Golden Cross" else "Death Cross",
        )
    }

    if (ind.bollinger != null && ind.bollinger.upper != null && ind.bollinger.lower != null) {
        val last = detail.price
        val upper = ind.bollinger.upper.lastOrNull()?.value ?: 0.0
        val lower = ind.bollinger.lower.lastOrNull()?.value ?: 0.0
        val description = when {
            last >= upper -> "Above Upper Band"
            last <= lower -> "Below Lower Band"
            else -> "Within Bands"
        }
        IndicatorCard(
            name = "Bollinger Bands",
            value = description,
            color = when {
                last >= upper -> AccentRed
                last <= lower -> ChartGreen
                else -> TextPrimary
            },
            description = "",
        )
    }
}

@Composable
private fun IndicatorCard(
    name: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    description: String,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(text = name, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (description.isNotBlank()) {
                    Text(text = description, style = MaterialTheme.typography.bodySmall, color = color)
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private fun formatPrice(price: Double): String {
    return when {
        price >= 1000 -> String.format("%,.2f", price)
        price >= 1 -> String.format("%.2f", price)
        price >= 0.01 -> String.format("%.4f", price)
        else -> String.format("%.6f", price)
    }
}

private fun formatVolume(vol: Double): String {
    return when {
        vol >= 1_000_000_000 -> String.format("%.2fB", vol / 1_000_000_000)
        vol >= 1_000_000 -> String.format("%.2fM", vol / 1_000_000)
        vol >= 1_000 -> String.format("%.2fK", vol / 1_000)
        else -> String.format("%.2f", vol)
    }
}
