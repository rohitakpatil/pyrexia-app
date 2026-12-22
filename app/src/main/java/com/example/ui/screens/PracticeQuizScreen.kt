package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.Question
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
fun PracticeQuizScreen(
    title: String,
    questions: List<Question>,
    bookmarkedIds: Set<String>,
    onAnswerSubmitted: (Question, Int) -> Unit,
    onToggleBookmark: (Question) -> Unit,
    onExit: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var selectedOption by remember(index) { mutableStateOf<Int?>(null) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var sessionCorrect by remember { mutableIntStateOf(0) }
    var sessionAttempted by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(completed) {
        while (!completed) {
            delay(1000L)
            elapsedSec++
        }
    }

    val current = questions.getOrNull(index)
    val progress = if (questions.isEmpty()) 0f else (index + 1).toFloat() / questions.size.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(
                            text = if (questions.isEmpty()) "0 MCQs" else "Question ${index + 1} of ${questions.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", elapsedSec / 60, elapsedSec % 60),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    if (current != null) {
                        val isSaved = bookmarkedIds.contains(current.id)
                        IconButton(
                            onClick = { onToggleBookmark(current) },
                            modifier = Modifier.testTag("quiz_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isSaved) "Remove bookmark" else "Bookmark question",
                                tint = if (isSaved) ProGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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

        if (current == null) {
            LazyColumn(contentPadding = PaddingValues(20.dp)) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Quiz,
                        title = "No MCQs available",
                        message = "Try another subject or add questions from the Admin Content Manager.",
                        actionLabel = "Go Back",
                        onAction = onExit
                    )
                }
            }
            return
        }

        if (completed) {
            val acc = if (sessionAttempted == 0) 0 else (sessionCorrect * 100) / sessionAttempted
            LazyColumn(contentPadding = PaddingValues(20.dp)) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.CheckCircle,
                        title = "Practice Session Complete!",
                        message = "You scored $sessionCorrect / $sessionAttempted ($acc% accuracy). Your Room analytics and weakness heatmap have been updated.",
                        actionLabel = "Return to Dashboard",
                        onAction = onExit
                    )
                }
            }
            return
        }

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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${current.subject} • ${current.examTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TierBadge(tier = current.accessTier)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = current.questionText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            itemsIndexed(current.options) { optIdx, optionText ->
                val isAnswered = selectedOption != null
                val isSelected = selectedOption == optIdx
                val isCorrectOption = optIdx == current.correctOptionIndex

                val bg = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> FreeGreenBg
                    isSelected -> WrongRedBg
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOption -> FreeGreen
                    isSelected -> WrongRed
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val letter = listOf("A", "B", "C", "D").getOrElse(optIdx) { "" }

                Surface(
                    onClick = {
                        if (selectedOption == null) {
                            selectedOption = optIdx
                            sessionAttempted++
                            if (optIdx == current.correctOptionIndex) sessionCorrect++
                            onAnswerSubmitted(current, optIdx)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(if (isCorrectOption && isAnswered || isSelected) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_option_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = when {
                                isAnswered && isCorrectOption -> FreeGreen
                                isAnswered && isSelected -> WrongRed
                                else -> MaterialTheme.colorScheme.primary
                            },
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrectOption) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = FreeGreen)
                        } else if (isAnswered && isSelected) {
                            Icon(Icons.Rounded.Close, contentDescription = "Incorrect", tint = WrongRed)
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = selectedOption != null) {
                    val wasRight = selectedOption == current.correctOptionIndex
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (wasRight) FreeGreenBg else Color(0xFFFFF7ED),
                        border = BorderStroke(
                            1.dp,
                            if (wasRight) FreeGreen.copy(alpha = 0.35f) else ProGold.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = if (wasRight) FreeGreen else ProGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (wasRight) "Correct! Clinical Rationale" else "Clinical Rationale",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (wasRight) Color(0xFF065F46) else Color(0xFF78350F),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = current.rationale,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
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
                    onClick = { if (index > 0) index-- },
                    enabled = index > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Previous")
                }
                Button(
                    onClick = {
                        if (index < questions.lastIndex) {
                            index++
                        } else {
                            completed = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quiz_next_button")
                ) {
                    Text(if (index < questions.lastIndex) "Next Question" else "Finish")
                }
            }
        }
    }
}
