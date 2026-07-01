package com.aitrade.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.aitrade.app.domain.model.*
import com.aitrade.app.ui.theme.*
import kotlin.math.abs

data class VisibleRange(
    val startIndex: Int,
    val endIndex: Int,
    val minPrice: Double,
    val maxPrice: Double,
    val minVolume: Double,
    val maxVolume: Double,
)

@Composable
fun CandlestickChart(
    candles: List<Candle>,
    modifier: Modifier = Modifier,
    showVolume: Boolean = true,
    ema7: List<LinePoint>? = null,
    ema25: List<LinePoint>? = null,
    bollinger: Bollinger? = null,
    macd: Macd? = null,
    rsi: List<LinePoint>? = null,
) {
    if (candles.isEmpty()) return

    var dragOffset by remember { mutableStateOf(0f) }
    var visibleCount by remember { mutableIntStateOf(candles.size.coerceAtMost(50)) }

    val chartHeight = 380.dp
    val volumeHeight = 60.dp

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight + volumeHeight)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                }
            },
    ) {
        val chartWidth = size.width
        val candleWidth = chartWidth / visibleCount
        val topPadding = 40f
        val bottomPadding = 20f
        val chartArea = size.height - volumeHeight.toPx() - topPadding - bottomPadding

        val startIndex = (candles.size - visibleCount).coerceAtLeast(0)
        val visibleCandles = candles.subList(startIndex, candles.size)

        if (visibleCandles.isEmpty()) return@Canvas

        val minPrice = visibleCandles.minOf { it.low }
        val maxPrice = visibleCandles.maxOf { it.high }
        val priceRange = (maxPrice - minPrice).coerceAtLeast(0.00001)
        val maxVol = visibleCandles.maxOf { it.volume }

        fun priceToY(price: Double): Float {
            return topPadding + chartArea * ((maxPrice - price) / priceRange).toFloat()
        }

        fun timeToX(index: Int): Float {
            return (index * candleWidth + candleWidth / 2).toFloat()
        }

        // Draw grid
        drawGrid(chartWidth, chartArea, topPadding, minPrice, maxPrice, priceRange)

        // Draw candlesticks
        for (i in visibleCandles.indices) {
            val candle = visibleCandles[i]
            val x = timeToX(i)
            val isUp = candle.close >= candle.open
            val color = if (isUp) ChartGreen else ChartRed

            // Wick
            drawLine(
                color = color,
                start = Offset(x, priceToY(candle.high)),
                end = Offset(x, priceToY(candle.low)),
                strokeWidth = 1.5f,
            )

            // Body
            val bodyTop = priceToY(maxOf(candle.open, candle.close))
            val bodyBottom = priceToY(minOf(candle.open, candle.close))
            val bodyWidth = (candleWidth * 0.6f).coerceAtMost(8f)

            drawRect(
                color = color,
                topLeft = Offset(x - bodyWidth / 2, bodyTop),
                size = Size(bodyWidth, (bodyBottom - bodyTop).coerceAtLeast(1f)),
            )
        }

        // Draw volume
        if (showVolume) {
            val volTop = size.height - volumeHeight.toPx() + 10f
            val volArea = volumeHeight.toPx() - 10f
            for (i in visibleCandles.indices) {
                val candle = visibleCandles[i]
                val x = timeToX(i)
                val volH = (candle.volume / maxVol * volArea).toFloat()
                val isUp = candle.close >= candle.open
                drawRect(
                    color = if (isUp) ChartGreen.copy(0.4f) else ChartRed.copy(0.4f),
                    topLeft = Offset(x - candleWidth * 0.3f, volTop + volArea - volH),
                    size = Size(candleWidth * 0.6f, volH),
                )
            }
        }

        // Draw overlays
        ema7?.let { drawLineOverlay(it, startIndex, priceToY, ChartBlue) }
        ema25?.let { drawLineOverlay(it, startIndex, priceToY, ChartOrange) }
        bollinger?.let { drawBollinger(it, startIndex, priceToY) }

        // Draw price labels
        drawPriceLabels(chartWidth, chartArea, topPadding, minPrice, maxPrice, priceRange)
    }
}

private fun DrawScope.drawGrid(
    width: Float, height: Float, top: Float,
    minP: Double, maxP: Double, range: Double,
) {
    val gridColor = Color(0xFF2A2A3E)
    val lines = 5
    for (i in 0..lines) {
        val y = top + height * i / lines
        drawLine(gridColor, Offset(0f, y), Offset(width, y), strokeWidth = 0.5f)
    }
    val vLines = 6
    for (i in 0..vLines) {
        val x = width * i / vLines
        drawLine(gridColor, Offset(x, top), Offset(x, top + height), strokeWidth = 0.5f)
    }
}

private fun DrawScope.drawLineOverlay(
    points: List<LinePoint>, startIndex: Int,
    priceToY: (Double) -> Float, color: Color,
) {
    if (points.size < 2) return
    val path = Path()
    var first = true
    for (pt in points) {
        val idx = pt.time
        if (idx >= startIndex) {
            val i = idx - startIndex
            val x = (i * 50f + 6f)
            val y = priceToY(pt.value)
            if (first) { path.moveTo(x, y); first = false }
            else path.lineTo(x, y)
        }
    }
    drawPath(path, color, style = Stroke(width = 1.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawBollinger(
    bollinger: Bollinger, startIndex: Int,
    priceToY: (Double) -> Float,
) {
    val upper = bollinger.upper ?: return
    val lower = bollinger.lower ?: return
    if (upper.isEmpty() || lower.isEmpty()) return

    val path = Path()
    var first = true
    for (pt in upper) {
        val i = pt.time - startIndex
        val x = (i * 50f + 6f)
        val y = priceToY(pt.value)
        if (first) { path.moveTo(x, y); first = false }
        else path.lineTo(x, y)
    }
    for (pt in lower.reversed()) {
        val i = pt.time - startIndex
        val x = (i * 50f + 6f)
        val y = priceToY(pt.value)
        path.lineTo(x, y)
    }
    path.close()
    drawPath(path, ChartBlue.copy(alpha = 0.1f))
}

private fun DrawScope.drawPriceLabels(
    width: Float, height: Float, top: Float,
    minP: Double, maxP: Double, range: Double,
) {
    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#9E9E9E")
        textSize = 28f
        textAlign = android.graphics.Paint.Align.RIGHT
    }
    val lines = 5
    for (i in 0..lines) {
        val y = top + height * i / lines
        val price = maxP - range * i / lines
        drawContext.canvas.nativeCanvas.drawText(
            formatPriceLabel(price), width - 8f, y - 6f, paint,
        )
    }
}

private fun formatPriceLabel(price: Double): String {
    return when {
        price >= 1000 -> String.format("%,.0f", price)
        price >= 1 -> String.format("%.2f", price)
        price >= 0.01 -> String.format("%.4f", price)
        else -> String.format("%.6f", price)
    }
}
