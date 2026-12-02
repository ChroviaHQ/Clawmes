package com.clawmes.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clawmes.R
import com.clawmes.ReportViewModel
import com.clawmes.report.ReportItem
import com.clawmes.report.ReportSection

private const val LOADING_BLOCKS = 8

@Composable
fun ReportScreen(vm: ReportViewModel = viewModel()) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { Header(vm.sections.count { it != null }, vm.sections.size) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(vm.sections, key = { index, _ -> index }) { _, section ->
                if (section == null) LoadingPanel() else SectionPanel(section)
            }
        }
    }
}

@Composable
private fun Header(done: Int, total: Int) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .drawBehind { drawRect(colors.outline, Offset(0f, size.height - Pixel.toPx()), Size(size.width, Pixel.toPx())) }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(52.dp).pixelFrame(colorResource(R.color.launcher_background), colors.outline),
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.requiredSize(84.dp))
        }
        Column(Modifier.padding(start = 14.dp)) {
            Text(
                stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
            )
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                BlockRow(total, done, colors.primary, DpSize(12.dp, 9.dp))
                Text(
                    "$done/$total",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun LoadingPanel() {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val lit by rememberInfiniteTransition(label = "loading").animateValue(
        initialValue = 0,
        targetValue = LOADING_BLOCKS + 1,
        typeConverter = Int.VectorConverter,
        animationSpec = infiniteRepeatable(tween(LOADING_BLOCKS * 180, easing = LinearEasing)),
        label = "lit",
    )
    PixelPanel("Loading", color) {
        Box(Modifier.padding(vertical = 8.dp)) {
            BlockRow(LOADING_BLOCKS, lit, color, DpSize(Pixel * 3, Pixel * 3))
        }
    }
}

@Composable
private fun SectionPanel(section: ReportSection) {
    val colors = MaterialTheme.colorScheme
    PixelPanel(section.title, colors.primary) {
        section.note?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
        SelectionContainer {
            Column {
                section.items.forEachIndexed { index, item ->
                    if (index > 0 || section.note != null) DottedRule()
                    ItemRow(item)
                }
            }
        }
    }
}

@Composable
private fun ItemRow(item: ReportItem) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(item.label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        Text(
            item.value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (item.failed) colors.primary else colors.onSurface,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}
