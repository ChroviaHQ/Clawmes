package com.clawmes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

val Pixel = 3.dp

private object NotchedShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { Pixel.toPx() }
        val (w, h) = size
        return Outline.Generic(
            Path().apply {
                moveTo(s, 0f)
                lineTo(w - s, 0f)
                lineTo(w - s, s)
                lineTo(w, s)
                lineTo(w, h - s)
                lineTo(w - s, h - s)
                lineTo(w - s, h)
                lineTo(s, h)
                lineTo(s, h - s)
                lineTo(0f, h - s)
                lineTo(0f, s)
                lineTo(s, s)
                close()
            },
        )
    }
}

fun Modifier.pixelFrame(fill: Color, outline: Color): Modifier =
    background(outline, NotchedShape).padding(Pixel).clipToBounds().background(fill)

@Composable
fun PixelPanel(title: String, barColor: Color, body: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shadow = Pixel * 2
    Box(Modifier.fillMaxWidth().padding(end = shadow, bottom = shadow)) {
        Box(Modifier.matchParentSize().offset(shadow, shadow).background(colors.outline, NotchedShape))
        Column(Modifier.fillMaxWidth().pixelFrame(colors.surface, colors.outline)) {
            Row(
                modifier = Modifier.fillMaxWidth().background(barColor).padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(Pixel * 2).background(colors.onPrimary))
                Spacer(Modifier.width(10.dp))
                Text(title.uppercase(), style = MaterialTheme.typography.titleMedium, color = colors.onPrimary)
            }
            Box(Modifier.fillMaxWidth().height(Pixel).background(colors.outline))
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), content = body)
        }
    }
}

@Composable
fun BlockRow(count: Int, lit: Int, color: Color, block: DpSize) {
    val unlit = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    Row(horizontalArrangement = Arrangement.spacedBy(Pixel)) {
        repeat(count) { index ->
            Box(Modifier.size(block).background(if (index < lit) color else unlit))
        }
    }
}

@Composable
fun DottedRule() {
    val color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    Box(
        Modifier.fillMaxWidth().height(2.dp).drawBehind {
            val dot = size.height
            var x = 0f
            while (x < size.width) {
                drawRect(color, Offset(x, 0f), Size(dot, dot))
                x += dot * 3
            }
        },
    )
}
