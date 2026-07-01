package com.aitrade.app.presentation.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aitrade.app.domain.model.*
import com.aitrade.app.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { HeaderSection(onRefresh = { viewModel.refresh() }) }

        if (uiState.isLoading && uiState.dashboard == null) {
            item { SkeletonLoading() }
        }

        uiState.dashboard?.let { dashboard ->
            item { PortfolioCard(dashboard.portfolio) }
            item { FearGreedCard(dashboard.fearGreed) }
            item { MarketSummaryCard(dashboard.marketSummary) }
            item { AiRecommendationCard(dashboard.aiRecommendation) }
            item { TopMoversSection(dashboard.topMovers) }
            item { NewsSection(dashboard.news) }
        }

        if (uiState.error != null && uiState.dashboard == null) {
            item {
                ErrorCard(
                    message = uiState.error ?: "Failed to load",
                    onRetry = { viewModel.loadDashboard() },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeaderSection(onRefresh: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "AI Trade",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onRefresh) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Refresh",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PortfolioCard(portfolio: Portfolio?) {
    if (portfolio == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            DarkSurface,
                            DarkSurfaceVariant,
                        )
                    ),
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(20.dp),
        ) {
            Column {
                Text(
                    text = "Portfolio Balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9E9E9E),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${formatDecimal(portfolio.currentBalance)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PnlItem(
                        label = "Today",
                        value = portfolio.todayPnl,
                        percent = portfolio.todayPnlPercent,
                    )
                    PnlItem(
                        label = "Total",
                        value = portfolio.totalPnl,
                        percent = portfolio.totalPnlPercent,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${portfolio.holdingsCount}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Holdings",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9E9E9E),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PnlItem(label: String, value: Double, percent: Double) {
    val isPositive = value >= 0
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${if (isPositive) "+" else ""}$${formatDecimal(value)}",
            style = MaterialTheme.typography.titleMedium,
            color = if (isPositive) ChartGreen else ChartRed,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "${if (isPositive) "+" else ""}${formatDecimal(percent)}%",
            style = MaterialTheme.typography.bodySmall,
            color = if (isPositive) ChartGreen else ChartRed,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9E9E9E),
        )
    }
}

@Composable
private fun FearGreedCard(fearGreed: FearGreed?) {
    if (fearGreed == null) return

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
            Text(
                text = "Fear & Greed",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                AccentRed,
                                AccentYellow,
                                ChartGreen,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(DarkSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${fearGreed.value}",
                        style = MaterialTheme.typography.titleMedium,
                        color = when {
                            fearGreed.value <= 25 -> AccentRed
                            fearGreed.value <= 45 -> AccentYellow
                            else -> ChartGreen
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = fearGreed.classification,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun MarketSummaryCard(summary: MarketSummary?) {
    if (summary == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Market Summary",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                MarketStatItem(
                    icon = Icons.Default.CurrencyBitcoin,
                    label = "BTC Dominance",
                    value = "${formatDecimal(summary.btcDominance)}%",
                )
                MarketStatItem(
                    icon = Icons.Default.MonetizationOn,
                    label = "Market Cap",
                    value = "$${formatShort(summary.totalMarketCap)}",
                )
                MarketStatItem(
                    icon = Icons.Default.ShowChart,
                    label = "24h Volume",
                    value = "$${formatShort(summary.totalVolume)}",
                )
            }
        }
    }
}

@Composable
private fun MarketStatItem(icon: ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9E9E9E),
        )
    }
}

@Composable
private fun AiRecommendationCard(recommendation: AiRecommendation?) {
    if (recommendation == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI Recommendation",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9E9E9E),
                )
                Text(
                    text = "${recommendation.action} ${recommendation.coin}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Confidence: ${(recommendation.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = recommendation.reason,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun TopMoversSection(movers: List<Mover>) {
    Column {
        Text(
            text = "Top Movers",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(movers.take(10)) { mover ->
                MoverCard(mover)
            }
        }
    }
}

@Composable
private fun MoverCard(mover: Mover) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Column(
            modifier = Modifier
                .width(130.dp)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = mover.symbol,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$${formatPrice(mover.price)}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
            Text(
                text = "${if (mover.isPositive) "+" else ""}${formatDecimal(mover.changePercent)}%",
                style = MaterialTheme.typography.bodyMedium,
                color = if (mover.isPositive) ChartGreen else ChartRed,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun NewsSection(news: List<NewsItem>) {
    if (news.isEmpty()) return

    Column {
        Text(
            text = "Latest News",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        news.forEach { item ->
            NewsCard(item)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun NewsCard(item: NewsItem) {
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { uriHandler.openUri(item.url) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = " · ${formatTimeAgo(item.publishedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9E9E9E),
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = null,
                tint = Color(0xFF9E9E9E),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = AccentRed,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun SkeletonLoading() {
    repeat(4) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Text(
                    text = "Loading...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextTertiary,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

private fun formatDecimal(value: Double): String {
    return if (value >= 1000) {
        String.format("%,.2f", value)
    } else {
        String.format("%.2f", value)
    }
}

private fun formatPrice(value: Double): String {
    return if (value < 1) {
        String.format("%.6f", value)
    } else if (value < 100) {
        String.format("%.4f", value)
    } else {
        String.format("%.2f", value)
    }
}

private fun formatShort(value: Double): String {
    return when {
        value >= 1_000_000_000_000 -> String.format("%.2fT", value / 1_000_000_000_000)
        value >= 1_000_000_000 -> String.format("%.2fB", value / 1_000_000_000)
        value >= 1_000_000 -> String.format("%.2fM", value / 1_000_000)
        else -> String.format("%.2f", value)
    }
}

private fun formatTimeAgo(dateStr: String): String {
    return try {
        val parsed = java.time.Instant.parse(dateStr)
        val now = java.time.Instant.now()
        val diff = java.time.Duration.between(parsed, now)
        when {
            diff.toMinutes() < 60 -> "${diff.toMinutes()}m ago"
            diff.toHours() < 24 -> "${diff.toHours()}h ago"
            diff.toDays() < 7 -> "${diff.toDays()}d ago"
            else -> "${diff.toDays() / 7}w ago"
        }
    } catch (e: Exception) {
        ""
    }
}
