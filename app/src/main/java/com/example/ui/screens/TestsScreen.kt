package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ExamTags
import com.example.model.MockTest
import com.example.model.Question
import com.example.model.TestResultSummary
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.FreeGreen
import com.example.ui.theme.FreeGreenBg
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProGold
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TestsScreen(
    tests: List<MockTest>,
    questions: List<Question>,
    selectedExamFilter: String,
    isPro: Boolean,
    onSelectExamFilter: (String) -> Unit,
    onStartTest: (MockTest) -> Unit,
    onOpenUpgrade: () -> Unit
) {
    val filteredTests = remember(tests, selectedExamFilter) {
        if (selectedExamFilter == "ALL") tests
        else tests.filter { it.examTag.equals(selectedExamFilter, ignoreCase = true) || it.examTag == "ALL" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Test Series",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Timed CBT mocks with optional −1/3 negative marking & full rationales",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExamTags.all) { tag ->
                    FilterChip(
                        selected = selectedExamFilter == tag,
                        onClick = { onSelectExamFilter(tag) },
                        label = { Text(if (tag == "ALL") "All" else tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        if (filteredTests.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.FactCheck,
                    title = "No tests for this exam filter",
                    message = "Select 'All' to view every available mock test series."
                )
            }
        } else {
            items(filteredTests, key = { it.id }) { test ->
                val locked = test.proOnly && !isPro
                val actualQuestions = remember(questions, test) {
                    val linked = questions.filter { it.testId == test.id }
                    if (linked.isNotEmpty()) linked.size
                    else {
                        val bySubject = if (test.subject == "Full Syllabus") questions
                        else questions.filter { it.subject == test.subject }
                        bySubject.size.coerceAtLeast(questions.size.coerceAtMost(test.questionCount.toInt()))
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = test.examTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            TierBadge(tier = test.accessTier)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = test.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = test.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetaPill(Icons.Outlined.Timer, "${test.durationMinutes} min")
                            MetaPill(Icons.Rounded.FactCheck, "$actualQuestions MCQs")
                            if (test.negativeMarking) {
                                MetaPill(Icons.Rounded.RemoveCircleOutline, "−1/3 Mark", WrongRed)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { if (locked) onOpenUpgrade() else onStartTest(test) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_test_${test.id}")
                        ) {
                            Icon(
                                imageVector = if (locked) Icons.Outlined.Lock else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (locked) "Unlock with Pro" else "Start Mock Test")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetaPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
    }
}

@Composable
fun MockTestRunnerScreen(
    test: MockTest,
    testQuestions: List<Question>,
    onExit: () -> Unit,
    onSubmit: (Map<String, Int>, Long) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val totalSeconds = (test.durationMinutes * 60L).toInt().coerceAtLeast(60)
    val remaining = (totalSeconds - elapsedSeconds).coerceAtLeast(0)

    LaunchedEffect(Unit) {
        while (elapsedSeconds < totalSeconds) {
            delay(1000L)
            elapsedSeconds++
        }
        onSubmit(selectedAnswers.toMap(), elapsedSeconds.toLong())
    }

    val currentQuestion = testQuestions.getOrNull(currentIndex)
    val progress = if (testQuestions.isEmpty()) 0f else (currentIndex + 1).toFloat() / testQuestions.size.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit test")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = test.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1
                        )
                        Text(
                            text = "Q${currentIndex + 1}/${testQuestions.size}" + if (test.negativeMarking) " • −1/3 neg." else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (remaining < 120) WrongRedBg else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = formatTimer(remaining),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = if (remaining < 120) WrongRed else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }

        if (currentQuestion == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.FactCheck,
                    title = "No questions linked",
                    message = "Add questions to this test from the Admin Content Manager.",
                    actionLabel = "Go Back",
                    onAction = onExit
                )
            }
            return
        }

        val picked = selectedAnswers[currentQuestion.id]

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "${currentQuestion.subject} • ${currentQuestion.examTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = currentQuestion.questionText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            items(currentQuestion.options.indices.toList()) { idx ->
                val isSelected = picked == idx
                val label = listOf("A", "B", "C", "D").getOrElse(idx) { "" }
                Surface(
                    onClick = { selectedAnswers[currentQuestion.id] = idx },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = currentQuestion.options[idx],
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (picked != null) {
                item {
                    TextButton(onClick = { selectedAnswers.remove(currentQuestion.id) }) {
                        Text("Clear Selection")
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Previous")
                }
                if (currentIndex < testQuestions.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = { onSubmit(selectedAnswers.toMap(), elapsedSeconds.toLong()) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_mock_test_button")
                    ) {
                        Text("Submit Test")
                    }
                }
            }
        }
    }
}

@Composable
fun TestResultScreen(
    result: TestResultSummary,
    onDone: () -> Unit,
    onOpenAnalytics: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Test Result Summary",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = result.testTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f / %.0f", result.marksObtained, result.maxMarks),
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                        color = Color.White
                    )
                    Text(
                        text = "Marks Obtained" + if (result.negativeMarking) " (−1/3 negative applied)" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ResultBadge("Accuracy", "${result.accuracyPercent.toInt()}%")
                        ResultBadge("Correct", "${result.correctCount}")
                        ResultBadge("Wrong", "${result.wrongCount}")
                        ResultBadge("Skipped", "${result.skippedCount}")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenAnalytics,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("View Analytics")
                }
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_done_button")
                ) {
                    Text("Back to Tests")
                }
            }
        }

        item {
            Text(
                text = "Answer Review & Clinical Rationales",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(result.questions.indices.toList()) { idx ->
            val q = result.questions[idx]
            val picked = result.selectedAnswers[q.id]
            val isCorrect = picked == q.correctOptionIndex
            val isSkipped = picked == null

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isSkipped -> Icons.Rounded.RemoveCircleOutline
                                isCorrect -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Close
                            },
                            contentDescription = null,
                            tint = when {
                                isSkipped -> ProGold
                                isCorrect -> FreeGreen
                                else -> WrongRed
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Q${idx + 1} • " + when {
                                isSkipped -> "Skipped"
                                isCorrect -> "Correct (+1)"
                                else -> if (result.negativeMarking) "Wrong (−0.33)" else "Wrong (0)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                isSkipped -> ProGold
                                isCorrect -> FreeGreen
                                else -> WrongRed
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(q.questionText, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    if (picked != null && !isCorrect) {
                        Text(
                            text = "Your answer: ${q.options.getOrElse(picked) { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = WrongRed
                        )
                    }
                    Text(
                        text = "Correct answer: ${q.options.getOrElse(q.correctOptionIndex) { "-" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = FreeGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FreeGreenBg.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Rationale: ${q.rationale}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF064E3B),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

private fun formatTimer(totalSec: Int): String {
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
