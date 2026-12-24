package com.example.ui.screens.kundli

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.model.KundliChart
import com.example.ui.theme.divyaColors
import com.example.viewmodel.ChartStyle

private fun planetShort(id: String, hi: Boolean): String = when (id) {
    "sun" -> if (hi) "सू" else "Su"
    "moon" -> if (hi) "चं" else "Mo"
    "mars" -> if (hi) "मं" else "Ma"
    "mercury" -> if (hi) "बु" else "Me"
    "jupiter" -> if (hi) "गु" else "Ju"
    "venus" -> if (hi) "शु" else "Ve"
    "saturn" -> if (hi) "श" else "Sa"
    "rahu" -> if (hi) "रा" else "Ra"
    "ketu" -> if (hi) "के" else "Ke"
    else -> id.take(2)
}

@Composable
fun KundliChartDiagram(
    chart: KundliChart,
    style: ChartStyle,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val hi = lang == AppLanguage.HI
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(c.secondarySurface.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .border(1.5.dp, c.templeGold.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val lineCol = c.templeGold.copy(alpha = 0.9f)
            val strokePx = 1.6.dp.toPx()

            if (style == ChartStyle.NORTH_INDIAN) {
                drawRect(color = lineCol, size = Size(w, h), style = Stroke(strokePx))
                drawLine(lineCol, Offset(0f, 0f), Offset(w, h), strokePx)
                drawLine(lineCol, Offset(w, 0f), Offset(0f, h), strokePx)
                drawLine(lineCol, Offset(w / 2f, 0f), Offset(0f, h / 2f), strokePx)
                drawLine(lineCol, Offset(0f, h / 2f), Offset(w / 2f, h), strokePx)
                drawLine(lineCol, Offset(w / 2f, h), Offset(w, h / 2f), strokePx)
                drawLine(lineCol, Offset(w, h / 2f), Offset(w / 2f, 0f), strokePx)

                val houseCenters = mapOf(
                    1 to Offset(w * 0.50f, h * 0.25f),
                    2 to Offset(w * 0.25f, h * 0.11f),
                    3 to Offset(w * 0.11f, h * 0.25f),
                    4 to Offset(w * 0.25f, h * 0.50f),
                    5 to Offset(w * 0.11f, h * 0.75f),
                    6 to Offset(w * 0.25f, h * 0.89f),
                    7 to Offset(w * 0.50f, h * 0.75f),
                    8 to Offset(w * 0.75f, h * 0.89f),
                    9 to Offset(w * 0.89f, h * 0.75f),
                    10 to Offset(w * 0.75f, h * 0.50f),
                    11 to Offset(w * 0.89f, h * 0.25f),
                    12 to Offset(w * 0.75f, h * 0.11f)
                )

                chart.houses.forEach { house ->
                    val center = houseCenters[house.houseNumber] ?: return@forEach
                    val rashiNum = (house.rashiIndex + 1).toString()
                    val planetsLabel = house.planetsInHouse.joinToString(" ") { planetShort(it, hi) }
                    val lagnaTag = if (house.houseNumber == 1) (if (hi) "लग्न " else "Asc ") else ""
                    val fullText = "$rashiNum\n$lagnaTag$planetsLabel".trim()

                    val layout = textMeasurer.measure(
                        text = fullText,
                        style = TextStyle(
                            color = if (house.houseNumber == 1) c.saffron else c.primaryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            (center.x - layout.size.width / 2f).coerceIn(4f, w - layout.size.width - 4f),
                            (center.y - layout.size.height / 2f).coerceIn(4f, h - layout.size.height - 4f)
                        )
                    )
                }
            } else {
                val cellW = w / 4f
                val cellH = h / 4f
                drawRect(color = lineCol, size = Size(w, h), style = Stroke(strokePx))
                for (i in 1..3) {
                    if (i == 2) {
                        drawLine(lineCol, Offset(cellW * i, 0f), Offset(cellW * i, cellH), strokePx)
                        drawLine(lineCol, Offset(cellW * i, cellH * 3f), Offset(cellW * i, h), strokePx)
                        drawLine(lineCol, Offset(0f, cellH * i), Offset(cellW, cellH * i), strokePx)
                        drawLine(lineCol, Offset(cellW * 3f, cellH * i), Offset(w, cellH * i), strokePx)
                    } else {
                        drawLine(lineCol, Offset(cellW * i, 0f), Offset(cellW * i, h), strokePx)
                        drawLine(lineCol, Offset(0f, cellH * i), Offset(w, cellH * i), strokePx)
                    }
                }

                val southPositions = mapOf(
                    11 to (0 to 0), 0 to (1 to 0), 1 to (2 to 0), 2 to (3 to 0),
                    10 to (0 to 1), 3 to (3 to 1),
                    9 to (0 to 2), 4 to (3 to 2),
                    8 to (0 to 3), 7 to (1 to 3), 6 to (2 to 3), 5 to (3 to 3)
                )

                southPositions.forEach { (rashiIdx, colRow) ->
                    val house = chart.houses.firstOrNull { it.rashiIndex == rashiIdx }
                    val isLagna = rashiIdx == chart.lagnaRashiIndex
                    val planetsLabel = house?.planetsInHouse?.joinToString(" ") { planetShort(it, hi) } ?: ""
                    val header = if (isLagna) (if (hi) "${rashiIdx + 1} लग्न" else "${rashiIdx + 1} Asc") else "${rashiIdx + 1}"
                    val txt = "$header\n$planetsLabel".trim()
                    val layout = textMeasurer.measure(
                        text = txt,
                        style = TextStyle(
                            color = if (isLagna) c.saffron else c.primaryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    val cx = (colRow.first + 0.5f) * cellW
                    val cy = (colRow.second + 0.5f) * cellH
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(cx - layout.size.width / 2f, cy - layout.size.height / 2f)
                    )
                }

                val centerTitle = textMeasurer.measure(
                    text = if (hi) "दक्षिण भारतीय\nकुण्डली चक्र" else "South Indian\nRashi Chart",
                    style = TextStyle(color = c.goldHighlightText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
                drawText(
                    textLayoutResult = centerTitle,
                    topLeft = Offset(w / 2f - centerTitle.size.width / 2f, h / 2f - centerTitle.size.height / 2f)
                )
            }
        }
    }
}
