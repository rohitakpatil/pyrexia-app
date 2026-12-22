package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import com.example.model.Bookmark
import com.example.model.Question
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ProGold

@Composable
fun BookmarksScreen(
    bookmarks: List<Bookmark>,
    questions: List<Question>,
    onPracticeBookmarks: (List<Question>) -> Unit,
    onRemoveBookmark: (Question) -> Unit,
    onBack: () -> Unit
) {
    val questionMap = remember(questions) { questions.associateBy { it.id } }
    val matchedQuestions = remember(bookmarks, questionMap) {
        bookmarks.mapNotNull { questionMap[it.questionId] }
    }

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
                    Text("Bookmarked MCQs", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${bookmarks.size} saved for rapid revision",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (bookmarks.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Bookmark,
                        title = "No bookmarks yet",
                        message = "Tap the bookmark icon during any practice quiz to save tricky MCQs for exam-week revision."
                    )
                }
            } else {
                if (matchedQuestions.isNotEmpty()) {
                    item {
                        Button(
                            onClick = { onPracticeBookmarks(matchedQuestions) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Revise All Saved MCQs (${matchedQuestions.size})")
                        }
                    }
                }
                items(bookmarks, key = { it.questionId }) { bookmark ->
                    val linkedQ = questionMap[bookmark.questionId]
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bookmark.subject,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ProGold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = bookmark.questionPreview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (linkedQ != null) {
                                IconButton(onClick = { onRemoveBookmark(linkedQ) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove bookmark",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
