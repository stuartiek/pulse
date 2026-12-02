package com.example.pulse.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OutageChart(
    outageHistory: List<Int>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "24-Hour Outage History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            val maxOutages = (outageHistory.maxOrNull() ?: 1).coerceAtLeast(1)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val barCount = outageHistory.size
                val spacing = 4.dp.toPx()
                val totalSpacing = spacing * (barCount - 1)
                val barWidth = (canvasWidth - totalSpacing) / barCount

                // Baseline
                drawLine(
                    color = Color.LightGray,
                    start = Offset(0f, canvasHeight),
                    end = Offset(canvasWidth, canvasHeight),
                    strokeWidth = 2.dp.toPx()
                )

                // 24 Hourly Spike Bars
                outageHistory.forEachIndexed { index, count ->
                    val x = index * (barWidth + spacing)
                    val barHeight = if (count > 0) {
                        (count.toFloat() / maxOutages.toFloat()) * (canvasHeight - 10f)
                    } else {
                        4.dp.toPx()
                    }
                    val y = canvasHeight - barHeight

                    val barColor = when {
                        count >= 3 -> Color(0xFFC62828) // Red spike
                        count > 0 -> Color(0xFFE65100)  // Orange spike
                        else -> Color(0xFF81C784)       // Green normal
                    }

                    drawRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("24h ago", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text("12h ago", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text("Now", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OutageChartPreview() {
    val sampleHistory = listOf(0, 0, 0, 0, 1, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 5, 2, 0, 0, 0, 0, 0, 0, 0)
    OutageChart(outageHistory = sampleHistory)
}