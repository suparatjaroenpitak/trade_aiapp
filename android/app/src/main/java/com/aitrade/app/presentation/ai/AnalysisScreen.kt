package com.aitrade.app.presentation.ai

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aitrade.app.domain.model.AiAnalysis
import com.aitrade.app.domain.model.Signal
import com.aitrade.app.ui.theme.*

@Composable
fun AnalysisScreen(
    initialSymbol: String = "BTC",
    viewModel: AiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var symbolInput by remember { mutableStateOf(initialSymbol) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = "AI Analysis",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = uiState.analysis?.aiProvider ?: "Powered by Ollama",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = symbolInput,
                onValueChange = { symbolInput = it.uppercase() },
                label = { Text("Symbol") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f),
            )

            Button(
                onClick = { viewModel.analyze(symbolInput) },
                enabled = symbolInput.isNotBlank() && !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.height(56.dp),
            ) {
                Icon(Icons.Default.Psychology, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Analyze")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("AI is analyzing...", color = TextSecondary)
                }
            }
        }

        uiState.error?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(error, color = AccentRed, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.analyze() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        uiState.analysis?.let { analysis ->
            if (analysis.success) {
                SignalCard(analysis.signal)
                Spacer(modifier = Modifier.height(12.dp))
                AnalysisResultCard(analysis)
            } else {
                Text(
                    text = analysis.message,
                    color = AccentRed,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun SignalCard(signal: Signal?) {
    if (signal == null) return

    val (actionColor, actionIcon) = when (signal.action) {
        "strong_buy" -> ChartGreen to Icons.Default.TrendingUp
        "buy" -> ChartGreen.copy(alpha = 0.8f) to Icons.Default.TrendingUp
        "strong_sell" -> AccentRed to Icons.Default.TrendingDown
        "sell" -> AccentRed.copy(alpha = 0.8f) to Icons.Default.TrendingDown
        else -> TextSecondary to Icons.Default.Analytics
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(actionColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = null,
                    tint = actionColor,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = signal.action.replace("_", " ").uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = actionColor,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Strength: ${signal.strength.uppercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Risk: ${signal.riskScore}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = when {
                        signal.riskScore >= 70 -> AccentRed
                        signal.riskScore >= 40 -> AccentYellow
                        else -> ChartGreen
                    },
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "R:R ${String.format("%.1f", signal.expectedRr)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                )
            }
        }

        LinearProgressIndicator(
            progress = { signal.riskScore / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = actionColor,
            trackColor = actionColor.copy(alpha = 0.15f),
        )
    }
}

@Composable
private fun AnalysisResultCard(analysis: AiAnalysis) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${analysis.symbol} Analysis",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnalysisRow("Trend", analysis.trend ?: "N/A", getTrendColor(analysis.trend))
            AnalysisRow("Momentum", analysis.momentum?.replace("_", " ")?.uppercase() ?: "N/A",
                getMomentumColor(analysis.momentum))
            AnalysisRow("Risk", analysis.riskAssessment?.uppercase() ?: "N/A",
                getRiskColor(analysis.riskAssessment))

            if (analysis.confidence > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Confidence", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                LinearProgressIndicator(
                    progress = { analysis.confidence / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = when {
                        analysis.confidence >= 70 -> ChartGreen
                        analysis.confidence >= 40 -> AccentYellow
                        else -> AccentRed
                    },
                    trackColor = Color(0xFF2A2A3E),
                )
                Text("${analysis.confidence}%", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Price levels card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Price Levels", style = MaterialTheme.typography.titleMedium,
                color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            PriceLevelRow("Support", analysis.support)
            PriceLevelRow("Resistance", analysis.resistance)
            PriceLevelRow("Entry", analysis.entryPrice)
            PriceLevelRow("Exit", analysis.exitPrice)
            PriceLevelRow("Take Profit", analysis.takeProfit)
            PriceLevelRow("Stop Loss", analysis.stopLoss, AccentRed)
        }
    }

    // Reason card
    if (!analysis.reason.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Analysis Reason",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(analysis.reason, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun AnalysisRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = color,
            fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PriceLevelRow(label: String, value: Double?, valueColor: Color = TextPrimary) {
    if (value == null) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(formatPrice(value), style = MaterialTheme.typography.bodyMedium,
            color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

private fun getTrendColor(trend: String?): Color = when (trend?.lowercase()) {
    "bullish" -> ChartGreen
    "bearish" -> AccentRed
    else -> TextSecondary
}

private fun getMomentumColor(momentum: String?): Color = when {
    momentum?.contains("bullish", true) == true -> ChartGreen
    momentum?.contains("bearish", true) == true -> AccentRed
    else -> TextSecondary
}

private fun getRiskColor(risk: String?): Color = when (risk?.lowercase()) {
    "low" -> ChartGreen
    "medium" -> AccentYellow
    "high" -> AccentRed
    else -> TextSecondary
}

private fun formatPrice(price: Double): String {
    return when {
        price >= 1000 -> String.format("%,.2f", price)
        price >= 1 -> String.format("%.2f", price)
        price >= 0.01 -> String.format("%.4f", price)
        else -> String.format("%.6f", price)
    }
}
