package com.wardrobelibrary.ui.care

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wardrobelibrary.model.CareSymbol

/**
 * Draws a care symbol in our own simple line style (no copied artwork).
 *
 * TalkBack reads [contentDescription], which defaults to the symbol's words ("Machine wash cold, 30 °C").
 * Pass null when the words are already shown next to the icon, so they aren't read twice.
 */
@Composable
fun CareSymbolIcon(
    symbol: CareSymbol,
    modifier: Modifier = Modifier,
    contentDescription: String? = symbol.label,
    size: Dp = 32.dp,
    color: Color = LocalContentColor.current,
) {
    val textMeasurer = rememberTextMeasurer()
    val spec = specFor(symbol)
    val described = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    } else {
        Modifier
    }
    Canvas(modifier.then(described).size(size)) {
        drawCareIcon(spec, color, textMeasurer)
    }
}

private enum class Shape { TUB, HAND_TUB, TRIANGLE, TUMBLE, SQUARE, IRON, CIRCLE }

private enum class Mark { NONE, NON_CHLORINE, FILLED, LINE, DRIP, FLAT, SHADE, STEAM, LETTER_P, LETTER_F, LETTER_W }

private data class IconSpec(
    val shape: Shape,
    val dots: Int = 0,
    val bars: Int = 0,
    val crossed: Boolean = false,
    val mark: Mark = Mark.NONE,
)

private fun specFor(symbol: CareSymbol): IconSpec = when (symbol) {
    CareSymbol.WASH_30 -> IconSpec(Shape.TUB, dots = 1)
    CareSymbol.WASH_30_PERMANENT_PRESS -> IconSpec(Shape.TUB, dots = 1, bars = 1)
    CareSymbol.WASH_30_GENTLE -> IconSpec(Shape.TUB, dots = 1, bars = 2)
    CareSymbol.WASH_40 -> IconSpec(Shape.TUB, dots = 2)
    CareSymbol.WASH_40_PERMANENT_PRESS -> IconSpec(Shape.TUB, dots = 2, bars = 1)
    CareSymbol.WASH_40_GENTLE -> IconSpec(Shape.TUB, dots = 2, bars = 2)
    CareSymbol.WASH_50 -> IconSpec(Shape.TUB, dots = 3)
    CareSymbol.WASH_50_PERMANENT_PRESS -> IconSpec(Shape.TUB, dots = 3, bars = 1)
    CareSymbol.WASH_60 -> IconSpec(Shape.TUB, dots = 4)
    CareSymbol.WASH_60_PERMANENT_PRESS -> IconSpec(Shape.TUB, dots = 4, bars = 1)
    CareSymbol.WASH_70 -> IconSpec(Shape.TUB, dots = 5)
    CareSymbol.WASH_95 -> IconSpec(Shape.TUB, dots = 6)
    CareSymbol.WASH_HAND -> IconSpec(Shape.HAND_TUB)
    CareSymbol.DO_NOT_WASH -> IconSpec(Shape.TUB, crossed = true)

    CareSymbol.BLEACH_ANY -> IconSpec(Shape.TRIANGLE)
    CareSymbol.BLEACH_NON_CHLORINE -> IconSpec(Shape.TRIANGLE, mark = Mark.NON_CHLORINE)
    CareSymbol.DO_NOT_BLEACH -> IconSpec(Shape.TRIANGLE, crossed = true)

    CareSymbol.TUMBLE_DRY_NORMAL -> IconSpec(Shape.TUMBLE)
    CareSymbol.TUMBLE_DRY_LOW -> IconSpec(Shape.TUMBLE, dots = 1)
    CareSymbol.TUMBLE_DRY_MEDIUM -> IconSpec(Shape.TUMBLE, dots = 2)
    CareSymbol.TUMBLE_DRY_HIGH -> IconSpec(Shape.TUMBLE, dots = 3)
    CareSymbol.TUMBLE_DRY_NO_HEAT -> IconSpec(Shape.TUMBLE, mark = Mark.FILLED)
    CareSymbol.DO_NOT_TUMBLE_DRY -> IconSpec(Shape.TUMBLE, crossed = true)

    CareSymbol.LINE_DRY -> IconSpec(Shape.SQUARE, mark = Mark.LINE)
    CareSymbol.DRIP_DRY -> IconSpec(Shape.SQUARE, mark = Mark.DRIP)
    CareSymbol.DRY_FLAT -> IconSpec(Shape.SQUARE, mark = Mark.FLAT)
    CareSymbol.DRY_IN_SHADE -> IconSpec(Shape.SQUARE, mark = Mark.SHADE)

    CareSymbol.IRON_ANY -> IconSpec(Shape.IRON)
    CareSymbol.IRON_LOW -> IconSpec(Shape.IRON, dots = 1)
    CareSymbol.IRON_MEDIUM -> IconSpec(Shape.IRON, dots = 2)
    CareSymbol.IRON_HIGH -> IconSpec(Shape.IRON, dots = 3)
    CareSymbol.DO_NOT_IRON -> IconSpec(Shape.IRON, crossed = true)
    CareSymbol.DO_NOT_STEAM -> IconSpec(Shape.IRON, mark = Mark.STEAM)

    CareSymbol.DRY_CLEAN -> IconSpec(Shape.CIRCLE)
    CareSymbol.DRY_CLEAN_P -> IconSpec(Shape.CIRCLE, mark = Mark.LETTER_P)
    CareSymbol.DRY_CLEAN_F -> IconSpec(Shape.CIRCLE, mark = Mark.LETTER_F)
    CareSymbol.DO_NOT_DRY_CLEAN -> IconSpec(Shape.CIRCLE, crossed = true)
    CareSymbol.WET_CLEAN -> IconSpec(Shape.CIRCLE, mark = Mark.LETTER_W)
    CareSymbol.DO_NOT_WET_CLEAN -> IconSpec(Shape.CIRCLE, mark = Mark.LETTER_W, crossed = true)
}

/** Everything is drawn on a 24 × 24 grid, scaled to the icon's size. */
private fun DrawScope.drawCareIcon(spec: IconSpec, color: Color, textMeasurer: TextMeasurer) {
    val u = size.minDimension / 24f
    fun p(x: Float, y: Float) = Offset(x * u, y * u)
    val stroke = Stroke(width = 1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(color, p(x1, y1), p(x2, y2), strokeWidth = stroke.width, cap = StrokeCap.Round)
    fun path(build: Path.() -> Unit) = drawPath(Path().apply(build), color, style = stroke)
    fun dots(count: Int, cx: Float, cy: Float) {
        if (count <= 0) return
        val rows = if (count <= 3) listOf(count) else listOf((count + 1) / 2, count / 2)
        val rowGap = 3f
        rows.forEachIndexed { r, n ->
            val y = cy + (r - (rows.size - 1) / 2f) * rowGap
            repeat(n) { i ->
                val x = cx + (i - (n - 1) / 2f) * 2.8f
                drawCircle(color, radius = 1.0f * u, center = p(x, y))
            }
        }
    }

    when (spec.shape) {
        Shape.TUB, Shape.HAND_TUB -> {
            path {
                moveTo(3f * u, 6f * u); lineTo(5f * u, 17.5f * u); lineTo(19f * u, 17.5f * u); lineTo(21f * u, 6f * u)
            }
            if (spec.shape == Shape.TUB) {
                path {
                    moveTo(3.6f * u, 8.5f * u)
                    quadraticTo(5.7f * u, 7f * u, 7.8f * u, 8.5f * u)
                    quadraticTo(9.9f * u, 10f * u, 12f * u, 8.5f * u)
                    quadraticTo(14.1f * u, 7f * u, 16.2f * u, 8.5f * u)
                    quadraticTo(18.3f * u, 10f * u, 20.4f * u, 8.5f * u)
                }
                dots(spec.dots, 12f, 13.2f)
            } else {
                // A simple mitten-shaped hand dipping into the tub.
                path {
                    moveTo(9f * u, 16f * u)
                    lineTo(9f * u, 9.5f * u)
                    quadraticTo(11.5f * u, 6f * u, 14f * u, 9.5f * u)
                    lineTo(14f * u, 11.5f * u)
                    quadraticTo(15.5f * u, 9.8f * u, 16.6f * u, 10.8f * u)
                    lineTo(14.5f * u, 14.5f * u)
                    lineTo(14.5f * u, 16f * u)
                }
            }
            repeat(spec.bars) { i -> line(5f, 20.5f + i * 2.5f, 19f, 20.5f + i * 2.5f) }
        }

        Shape.TRIANGLE -> {
            path { moveTo(12f * u, 3f * u); lineTo(21.5f * u, 20f * u); lineTo(2.5f * u, 20f * u); close() }
            if (spec.mark == Mark.NON_CHLORINE) {
                line(8.5f, 18.3f, 12.5f, 11f)
                line(11.5f, 18.3f, 15.5f, 11f)
            }
        }

        Shape.TUMBLE, Shape.SQUARE -> {
            drawRect(color, topLeft = p(3f, 3f), size = Size(18f * u, 18f * u), style = stroke)
            if (spec.shape == Shape.TUMBLE) {
                if (spec.mark == Mark.FILLED) {
                    drawCircle(color, radius = 6.3f * u, center = p(12f, 12f))
                } else {
                    drawCircle(color, radius = 6.3f * u, center = p(12f, 12f), style = stroke)
                    dots(spec.dots, 12f, 12f)
                }
            }
            when (spec.mark) {
                Mark.LINE -> path { moveTo(3f * u, 4.5f * u); quadraticTo(12f * u, 13f * u, 21f * u, 4.5f * u) }
                Mark.DRIP -> listOf(8f, 12f, 16f).forEach { x -> line(x, 6.5f, x, 17.5f) }
                Mark.FLAT -> line(6.5f, 12f, 17.5f, 12f)
                Mark.SHADE -> {
                    line(3f, 8.5f, 8.5f, 3f)
                    line(3f, 12.5f, 12.5f, 3f)
                }
                else -> Unit
            }
        }

        Shape.IRON -> {
            path {
                moveTo(3f * u, 18f * u)
                lineTo(21f * u, 18f * u)
                lineTo(21f * u, 12.5f * u)
                quadraticTo(21f * u, 10.5f * u, 19f * u, 10.5f * u)
                lineTo(8f * u, 10.5f * u)
                quadraticTo(4.5f * u, 11.5f * u, 3f * u, 18f * u)
                close()
            }
            path { moveTo(10f * u, 10.5f * u); lineTo(10f * u, 7f * u); lineTo(19f * u, 7f * u); lineTo(19f * u, 10.5f * u) }
            dots(spec.dots, 13.5f, 14.3f)
            if (spec.mark == Mark.STEAM) {
                listOf(8f, 12f, 16f).forEach { x -> line(x, 19.8f, x - 1f, 22.8f) }
                line(4.5f, 19.5f, 18.5f, 23.3f)
                line(18.5f, 19.5f, 4.5f, 23.3f)
            }
        }

        Shape.CIRCLE -> {
            drawCircle(color, radius = 8.5f * u, center = p(12f, 12f), style = stroke)
            val letter = when (spec.mark) {
                Mark.LETTER_P -> "P"
                Mark.LETTER_F -> "F"
                Mark.LETTER_W -> "W"
                else -> null
            }
            if (letter != null) {
                // Sized from the icon, not the user's font scale, so the letter always fits in the circle.
                val layout = textMeasurer.measure(
                    letter,
                    TextStyle(fontSize = (9.5f * u).toSp(), fontWeight = FontWeight.Bold),
                )
                drawText(
                    layout,
                    color = color,
                    topLeft = Offset(12f * u - layout.size.width / 2f, 12f * u - layout.size.height / 2f),
                )
            }
        }
    }

    if (spec.crossed) {
        val bottom = if (spec.shape == Shape.TUB) 19f else 21f
        line(3f, 3f, 21f, bottom)
        line(21f, 3f, 3f, bottom)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun CareSymbolIconsPreview() {
    MaterialTheme {
        Surface {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CareSymbol.entries.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { symbol ->
                            Column(Modifier.width(52.dp)) {
                                CareSymbolIcon(symbol, size = 40.dp)
                                Text(symbol.code, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
