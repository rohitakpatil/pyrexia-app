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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AccessTiers
import com.example.model.ExamTags
import com.example.model.NursingSubjects
import com.example.model.Question
import com.example.model.StudyNote
import com.example.model.VideoLecture
import com.example.ui.components.TierBadge

@Composable
fun AdminPanelScreen(
    questions: List<Question>,
    notes: List<StudyNote>,
    videos: List<VideoLecture>,
    onSaveQuestion: (Question) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSaveVideo: (VideoLecture) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onSeedCurriculum: () -> Unit,
    onBack: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var editingQuestion by remember { mutableStateOf<Question?>(null) }
    var showQuestionDialog by remember { mutableStateOf(false) }

    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }

    var editingVideo by remember { mutableStateOf<VideoLecture?>(null) }
    var showVideoDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Content Manager", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Live sync to Firestore without rebuilding APK",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onSeedCurriculum,
                            modifier = Modifier.testTag("admin_seed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = "Seed sample curriculum to Firestore",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    TabRow(selectedTabIndex = tabIndex) {
                        Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("MCQs (${questions.size})") })
                        Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Notes (${notes.size})") })
                        Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Videos (${videos.size})") })
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (tabIndex) {
                        0 -> { editingQuestion = null; showQuestionDialog = true }
                        1 -> { editingNote = null; showNoteDialog = true }
                        else -> { editingVideo = null; showVideoDialog = true }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("admin_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add content")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedButton(
                    onClick = onSeedCurriculum,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Push Bundled Sample Curriculum to Live Firestore")
                }
            }

            when (tabIndex) {
                0 -> items(questions, key = { it.id }) { q ->
                    AdminItemCard(
                        badge = "${NursingSubjects.shortLabel(q.subject)} • ${q.examTag}",
                        tier = q.accessTier,
                        title = q.questionText,
                        subtitle = "Correct: ${q.options.getOrElse(q.correctOptionIndex) { "" }}",
                        onEdit = { editingQuestion = q; showQuestionDialog = true },
                        onDelete = { onDeleteQuestion(q.id) }
                    )
                }
                1 -> items(notes, key = { it.id }) { n ->
                    AdminItemCard(
                        badge = "${NursingSubjects.shortLabel(n.subject)} • ${n.examTag}",
                        tier = n.accessTier,
                        title = n.title,
                        subtitle = n.summary,
                        onEdit = { editingNote = n; showNoteDialog = true },
                        onDelete = { onDeleteNote(n.id) }
                    )
                }
                else -> items(videos, key = { it.id }) { v ->
                    AdminItemCard(
                        badge = "${NursingSubjects.shortLabel(v.subject)} • ${v.durationLabel}",
                        tier = v.accessTier,
                        title = v.title,
                        subtitle = v.videoUrl,
                        onEdit = { editingVideo = v; showVideoDialog = true },
                        onDelete = { onDeleteVideo(v.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showQuestionDialog) {
        QuestionEditorDialog(
            initial = editingQuestion,
            onDismiss = { showQuestionDialog = false },
            onSave = {
                onSaveQuestion(it)
                showQuestionDialog = false
            }
        )
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            initial = editingNote,
            onDismiss = { showNoteDialog = false },
            onSave = {
                onSaveNote(it)
                showNoteDialog = false
            }
        )
    }

    if (showVideoDialog) {
        VideoEditorDialog(
            initial = editingVideo,
            onDismiss = { showVideoDialog = false },
            onSave = {
                onSaveVideo(it)
                showVideoDialog = false
            }
        )
    }
}

@Composable
private fun AdminItemCard(
    badge: String,
    tier: String,
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    TierBadge(tier = tier)
                }
                Spacer(Modifier.height(6.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun QuestionEditorDialog(
    initial: Question?,
    onDismiss: () -> Unit,
    onSave: (Question) -> Unit
) {
    var subject by remember { mutableStateOf(initial?.subject ?: NursingSubjects.FUNDAMENTALS) }
    var examTag by remember { mutableStateOf(initial?.examTag ?: "NORCET") }
    var text by remember { mutableStateOf(initial?.questionText ?: "") }
    var optA by remember { mutableStateOf(initial?.options?.getOrElse(0) { "" } ?: "") }
    var optB by remember { mutableStateOf(initial?.options?.getOrElse(1) { "" } ?: "") }
    var optC by remember { mutableStateOf(initial?.options?.getOrElse(2) { "" } ?: "") }
    var optD by remember { mutableStateOf(initial?.options?.getOrElse(3) { "" } ?: "") }
    var correctIdx by remember { mutableIntStateOf(initial?.correctOptionIndex ?: 0) }
    var rationale by remember { mutableStateOf(initial?.rationale ?: "") }
    var isProTier by remember { mutableStateOf(initial?.proOnly ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add MCQ" else "Edit MCQ") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Subject", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NursingSubjects.all) { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(NursingSubjects.shortLabel(s)) }
                        )
                    }
                }
                Text("Exam Tag", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExamTags.all) { tag ->
                        FilterChip(selected = examTag == tag, onClick = { examTag = tag }, label = { Text(tag) })
                    }
                }
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Question text") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                Text("Correct Answer", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(label) })
                    }
                }
                OutlinedTextField(value = rationale, onValueChange = { rationale = it }, label = { Text("Clinical rationale") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PRO Tier Only", modifier = Modifier.weight(1f))
                    Switch(checked = isProTier, onCheckedChange = { isProTier = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    Question(
                        id = initial?.id ?: "",
                        subject = subject,
                        examTag = examTag,
                        questionText = text,
                        options = listOf(optA, optB, optC, optD),
                        correctIndex = correctIdx.toLong(),
                        rationale = rationale,
                        accessTier = if (isProTier) AccessTiers.PRO else AccessTiers.FREE,
                        published = true
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun NoteEditorDialog(
    initial: StudyNote?,
    onDismiss: () -> Unit,
    onSave: (StudyNote) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: NursingSubjects.FUNDAMENTALS) }
    var examTag by remember { mutableStateOf(initial?.examTag ?: "ALL") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var isProTier by remember { mutableStateOf(initial?.proOnly ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Study Note" else "Edit Study Note") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NursingSubjects.all) { s ->
                        FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(NursingSubjects.shortLabel(s)) })
                    }
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short summary") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Full clinical content") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PRO Tier Only", modifier = Modifier.weight(1f))
                    Switch(checked = isProTier, onCheckedChange = { isProTier = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    StudyNote(
                        id = initial?.id ?: "",
                        title = title,
                        subject = subject,
                        examTag = examTag,
                        summary = summary,
                        content = content,
                        accessTier = if (isProTier) AccessTiers.PRO else AccessTiers.FREE,
                        published = true
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun VideoEditorDialog(
    initial: VideoLecture?,
    onDismiss: () -> Unit,
    onSave: (VideoLecture) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: NursingSubjects.FUNDAMENTALS) }
    var examTag by remember { mutableStateOf(initial?.examTag ?: "ALL") }
    var duration by remember { mutableStateOf(initial?.durationLabel ?: "12:00") }
    var videoUrl by remember { mutableStateOf(initial?.videoUrl ?: "https://www.youtube.com/") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var isProTier by remember { mutableStateOf(initial?.proOnly ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Video Lecture" else "Edit Video Lecture") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lecture title") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NursingSubjects.all) { s ->
                        FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(NursingSubjects.shortLabel(s)) })
                    }
                }
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (e.g. 15:20)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("Video URL (https://)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PRO Tier Only", modifier = Modifier.weight(1f))
                    Switch(checked = isProTier, onCheckedChange = { isProTier = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    VideoLecture(
                        id = initial?.id ?: "",
                        title = title,
                        subject = subject,
                        examTag = examTag,
                        durationLabel = duration,
                        videoUrl = videoUrl,
                        description = description,
                        accessTier = if (isProTier) AccessTiers.PRO else AccessTiers.FREE,
                        published = true
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
