package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AccessTiers
import com.example.model.Bookmark
import com.example.model.ExamTags
import com.example.model.NursingSubjects
import com.example.model.Question
import com.example.model.UserProfile
import com.example.ui.components.StatMetricTile
import com.example.ui.components.SubjectIcon
import com.example.ui.components.TierBadge
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.FreeGreen
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldBg

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    questions: List<Question>,
    bookmarks: List<Bookmark>,
    selectedExamFilter: String,
    isPro: Boolean,
    isAdmin: Boolean,
    onSelectExamFilter: (String) -> Unit,
    onStartQuickQuiz: () -> Unit,
    onStartSubjectPractice: (String) -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenUpgrade: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val filteredQuestions = remember(questions, selectedExamFilter) {
        if (selectedExamFilter == "ALL") questions
        else questions.filter { it.examTag.equals(selectedExamFilter, ignoreCase = true) || it.examTag == "ALL" }
    }

    val solved = userProfile?.totalSolved ?: 0L
    val accuracy = userProfile?.accuracyPercent ?: 0
    val testsTaken = userProfile?.testsTaken ?: 0L
    val displayName = userProfile?.displayName?.ifBlank { "Nurse" } ?: "Nurse"
    val firstName = displayName.substringBefore(" ")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Hello, $firstName",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TierBadge(tier = if (isPro) AccessTiers.PRO else AccessTiers.FREE)
                    }
                    Text(
                        text = "Pyrexia Nursing Exam Prep",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdmin) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("home_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = "Open Admin Content Manager",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("home_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Logout,
                        contentDescription = "Sign out",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Hero Banner Card with Quick Quiz CTA
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_hero_nursing),
                        contentDescription = "Nursing preparation banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE60B4549),
                                        Color(0xB30E5A5E),
                                        Color(0x330E5A5E)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (selectedExamFilter == "ALL") "NORCET • RRB • ESIC • CHO" else "$selectedExamFilter Focus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Ready for today's clinical drill?",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = onStartQuickQuiz,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF0E5A5E)
                            ),
                            modifier = Modifier.testTag("home_quick_quiz_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Quick Quiz", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // KPI Metric Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = "Overall Accuracy",
                        value = "$accuracy%",
                        icon = Icons.Rounded.CheckCircle,
                        tint = FreeGreen,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenAnalytics
                    )
                    StatMetricTile(
                        label = "Questions Solved",
                        value = solved.toString(),
                        icon = Icons.Rounded.Quiz,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenAnalytics
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = "Tests Taken",
                        value = testsTaken.toString(),
                        icon = Icons.Rounded.FactCheck,
                        tint = InfoBlue,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenAnalytics
                    )
                    StatMetricTile(
                        label = "Bookmarked",
                        value = bookmarks.size.toString(),
                        icon = Icons.Rounded.Bookmark,
                        tint = ProGold,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenBookmarks
                    )
                }
            }
        }

        // High-Yield Tools Row (Flashcards + Local Analytics)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickToolCard(
                    title = "Flashcards",
                    subtitle = "Labs, Drugs & BMW",
                    icon = Icons.Rounded.Style,
                    accent = Color(0xFF0E5A5E),
                    onClick = onOpenFlashcards,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_flashcards_card")
                )
                QuickToolCard(
                    title = "Analytics",
                    subtitle = "Charts & Heatmap",
                    icon = Icons.Rounded.AutoGraph,
                    accent = Color(0xFF0369A1),
                    onClick = onOpenAnalytics,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_analytics_card")
                )
            }
        }

        // Upgrade CTA for Free Users
        if (!isPro) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ProGoldBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenUpgrade)
                        .testTag("home_upgrade_cta")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(ProGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ProGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Upgrade to Pyrexia Pro",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF78350F),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Unlock all NORCET rank-booster mocks, notes & videos",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF92400E)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Upgrade",
                            tint = ProGold
                        )
                    }
                }
            }
        }

        // Exam Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Filter by Target Exam",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExamTags.all) { tag ->
                        val selected = selectedExamFilter == tag
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectExamFilter(tag) },
                            label = {
                                Text(
                                    text = if (tag == "ALL") "All" else tag,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("exam_chip_${tag.lowercase()}")
                        )
                    }
                }
            }
        }

        // Subject-Wise Practice Cards (All 7 Nursing Subjects)
        item {
            Text(
                text = "Subject-wise Practice",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(NursingSubjects.all) { subject ->
            val count = filteredQuestions.count { it.subject == subject }
            val accent = subjectAccentColor(subject)
            Card(
                onClick = { onStartSubjectPractice(subject) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_card_${NursingSubjects.shortLabel(subject).lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SubjectIcon(subject),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (count > 0) "$count high-yield MCQs ready" else "Practice with mixed MCQs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Start $subject practice",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
