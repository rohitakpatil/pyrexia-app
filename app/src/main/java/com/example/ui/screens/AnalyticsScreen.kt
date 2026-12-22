package com.example.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.analytics.AnalyticsRepository
import com.example.data.analytics.DailyStudyEntity
import com.example.data.analytics.SubjectPerformanceEntity
import com.example.data.analytics.TestHistoryEntity
import com.example.model.NursingSubjects
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.FreeGreen
import com.example.ui.theme.FreeGreenBg
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldBg
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(
    dailyLogs: List<DailyStudyEntity>,
    subjectPerformance: List<SubjectPerformanceEntity>,
    testHistory: List<TestHistoryEntity>,
    onStartQuickQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val hasAnyData = dailyLogs.isNotEmpty() || subjectPerformance.isNotEmpty() || testHistory.isNotEmpty()

    val todayEpochDay = remember { AnalyticsRepository.currentEpochDay() }
    val weeklyPoints = remember(dailyLogs, todayEpochDay) {
        val logMap = dailyLogs.associateBy { it.dateEpochDay }
        val fmt = SimpleDateFormat("EEE", Locale.US)
        (6L downTo 0L).map { daysAgo ->
            val day = todayEpochDay - daysAgo
            val label = fmt.format(Date(TimeUnit.DAYS.toMillis(day)))
            val solved = logMap[day]?.questionsSolved ?: 0
            label to solved
        }
    }

    val performanceMap = remember(subjectPerformance) {
        subjectPerformance.associateBy { it.subject }
    }

    val primaryColorInt = MaterialTheme.colorScheme.primary.toArgb()
    val onSurfaceVarInt = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val outlineVarInt = MaterialTheme.colorScheme.outlineVariant.toArgb()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Local Study Analytics", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Powered by Room Database & MPAndroidChart",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!hasAnyData) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.AutoGraph,
                        title = "Your analytics start with Q1",
                        message = "Answer a few practice MCQs or complete a mock test to unlock your live weekly progress graph, subject weakness heatmap, and test trend line.",
                        actionLabel = "Start Quick Quiz",
                        onAction = onStartQuickQuiz
                    )
                }
            }

            // 1. Weekly Progress BarChart (MPAndroidChart)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Weekly Questions Solved", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Last 7 days • stored locally in Room", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            factory = { ctx ->
                                BarChart(ctx).apply {
                                    description.isEnabled = false
                                    legend.isEnabled = false
                                    setDrawGridBackground(false)
                                    setPinchZoom(false)
                                    isDoubleTapToZoomEnabled = false
                                    setFitBars(true)
                                    axisRight.isEnabled = false
                                    axisLeft.apply {
                                        axisMinimum = 0f
                                        granularity = 1f
                                        textColor = onSurfaceVarInt
                                        gridColor = outlineVarInt
                                    }
                                    xAxis.apply {
                                        position = XAxis.XAxisPosition.BOTTOM
                                        setDrawGridLines(false)
                                        granularity = 1f
                                        textColor = onSurfaceVarInt
                                    }
                                }
                            },
                            update = { chart ->
                                val entries = weeklyPoints.mapIndexed { idx, pair ->
                                    BarEntry(idx.toFloat(), pair.second.toFloat())
                                }
                                val dataSet = BarDataSet(entries, "Solved").apply {
                                    color = primaryColorInt
                                    valueTextColor = onSurfaceVarInt
                                    valueTextSize = 11f
                                }
                                chart.xAxis.valueFormatter = IndexAxisValueFormatter(weeklyPoints.map { it.first })
                                chart.data = BarData(dataSet).apply { barWidth = 0.55f }
                                chart.animateY(450)
                                chart.invalidate()
                            }
                        )
                    }
                }
            }

            // 2. Subject-Wise Weakness Heatmap
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.GridView, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Subject-Wise Weakness Heatmap", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Higher error rate highlights priority revision subjects", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NursingSubjects.all.forEach { subject ->
                                val stat = performanceMap[subject]
                                val (bg, fg, statusLabel) = when {
                                    stat == null || stat.attempted == 0 -> Triple(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                        "No data"
                                    )
                                    stat.accuracyPercent < 50 -> Triple(WrongRedBg, WrongRed, "Weak • ${stat.accuracyPercent}%")
                                    stat.accuracyPercent < 75 -> Triple(ProGoldBg, ProGold, "Revise • ${stat.accuracyPercent}%")
                                    else -> Triple(FreeGreenBg, FreeGreen, "Strong • ${stat.accuracyPercent}%")
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg,
                                    modifier = Modifier.width(154.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = NursingSubjects.shortLabel(subject),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = fg,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = statusLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = fg
                                        )
                                        Text(
                                            text = if (stat == null) "0 solved" else "${stat.correct}/${stat.attempted} correct",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = fg.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LegendDot(WrongRed, "Weak (<50%)")
                            LegendDot(ProGold, "Revise (50–74%)")
                            LegendDot(FreeGreen, "Strong (≥75%)")
                        }
                    }
                }
            }

            // 3. Historical Test Performance Trend (MPAndroidChart LineChart)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Historical Test Performance Trend", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Mock test accuracy % across attempts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        if (testHistory.isEmpty()) {
                            Text(
                                text = "Complete a mock test in the Tests tab to plot your historical accuracy curve.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        } else {
                            val labels = testHistory.mapIndexed { idx, _ -> "T${idx + 1}" }
                            AndroidView(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp),
                                factory = { ctx ->
                                    LineChart(ctx).apply {
                                        description.isEnabled = false
                                        legend.isEnabled = false
                                        setDrawGridBackground(false)
                                        axisRight.isEnabled = false
                                        axisLeft.apply {
                                            axisMinimum = 0f
                                            axisMaximum = 100f
                                            textColor = onSurfaceVarInt
                                            gridColor = outlineVarInt
                                        }
                                        xAxis.apply {
                                            position = XAxis.XAxisPosition.BOTTOM
                                            setDrawGridLines(false)
                                            granularity = 1f
                                            textColor = onSurfaceVarInt
                                        }
                                    }
                                },
                                update = { chart ->
                                    val entries = testHistory.mapIndexed { idx, item ->
                                        Entry(idx.toFloat(), item.accuracyPercent)
                                    }
                                    val dataSet = LineDataSet(entries, "Accuracy %").apply {
                                        color = primaryColorInt
                                        lineWidth = 2.8f
                                        setCircleColor(primaryColorInt)
                                        circleRadius = 4.5f
                                        setDrawCircleHole(true)
                                        circleHoleColor = AndroidColor.WHITE
                                        setDrawFilled(true)
                                        fillColor = primaryColorInt
                                        fillAlpha = 35
                                        mode = LineDataSet.Mode.CUBIC_BEZIER
                                        valueTextColor = onSurfaceVarInt
                                        valueTextSize = 10f
                                    }
                                    chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                                    chart.data = LineData(dataSet)
                                    chart.animateX(450)
                                    chart.invalidate()
                                }
                            )
                        }
                    }
                }
            }

            if (testHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Test History",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(testHistory.reversed(), key = { it.id }) { attempt ->
                    val dateLabel = remember(attempt.takenAtMillis) {
                        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(attempt.takenAtMillis))
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(attempt.testTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${attempt.subject} • $dateLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${attempt.accuracyPercent.toInt()}%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f/%.0f", attempt.marksObtained, attempt.maxMarks),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
