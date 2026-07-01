package com.aitrade.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.aitrade.app.ui.theme.*

enum class DrawingTool { NONE, TREND_LINE, HORIZONTAL_LINE, FIBONACCI }

data class DrawingLine(
    val start: Offset,
    val end: Offset,
    val color: Color = ChartBlue,
)

@Composable
fun ChartDrawingOverlay(
    modifier: Modifier = Modifier,
    activeTool: DrawingTool = DrawingTool.NONE,
    lines: List<DrawingLine> = emptyList(),
    onLinesChanged: (List<DrawingLine>) -> Unit = {},
) {
    var currentStart by remember { mutableStateOf<Offset?>(null) }
    var currentEnd by remember { mutableStateOf<Offset?>(null) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(activeTool) {
                if (activeTool == DrawingTool.NONE) return@pointerInput
                detectTapGestures { offset ->
                    currentStart = offset
                    currentEnd = offset
                }
            }
            .pointerInput(activeTool) {
                if (activeTool == DrawingTool.NONE) return@pointerInput
                detectDragGestures(
                    onDragStart = { offset ->
                        currentStart = offset
                        currentEnd = offset
                    },
                    onDrag = { change, _ ->
                        currentEnd = change.position
                        change.consume()
                    },
                    onDragEnd = {
                        val start = currentStart ?: return@detectDragGestures
                        val end = currentEnd ?: return@detectDragGestures
                        if (start != end) {
                            val newLine = when (activeTool) {
                                DrawingTool.HORIZONTAL_LINE -> {
                                    DrawingLine(
                                        start = Offset(0f, end.y),
                                        end = Offset(10000f, end.y),
                                    )
                                }
                                else -> DrawingLine(start = start, end = end)
                            }
                            onLinesChanged(lines + newLine)
                        }
                        currentStart = null
                        currentEnd = null
                    },
                )
            },
    ) {
        // Draw existing lines
        lines.forEach { line ->
            drawLine(
                color = line.color,
                start = line.start,
                end = line.end,
                strokeWidth = 2f,
                cap = StrokeCap.Round,
            )
        }

        // Draw current drawing in progress
        val start = currentStart
        val end = currentEnd
        if (start != null && end != null && start != end) {
            when (activeTool) {
                DrawingTool.HORIZONTAL_LINE -> {
                    drawLine(
                        color = AccentYellow,
                        start = Offset(0f, end.y),
                        end = Offset(size.width, end.y),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round,
                    )
                }
                else -> {
                    drawLine(
                        color = AccentYellow,
                        start = start,
                        end = end,
                        strokeWidth = 2f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
fun DrawingToolbar(
    activeTool: DrawingTool,
    onToolSelected: (DrawingTool) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(4.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            DrawingTool.NONE to Icons.Default.ShowChart,
            DrawingTool.TREND_LINE to Icons.Default.TrendingUp,
            DrawingTool.HORIZONTAL_LINE to Icons.Default.HorizontalRule,
        ).forEach { (tool, icon) ->
            FilterChip(
                selected = activeTool == tool,
                onClick = { onToolSelected(tool) },
                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(tool.name.take(3), style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }

        if (activeTool != DrawingTool.NONE) {
            TextButton(onClick = onClearAll) {
                Text("Clear", style = MaterialTheme.typography.labelSmall, color = AccentRed)
            }
        }
    }
}
