package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.analytics.FlashcardMasteryEntity
import com.example.model.Flashcard
import com.example.model.FlashcardCategories
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.FreeGreen
import com.example.ui.theme.FreeGreenBg
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProGold

@Composable
fun FlashcardsScreen(
    flashcards: List<Flashcard>,
    masteryList: List<FlashcardMasteryEntity>,
    isPro: Boolean,
    onMarkMastery: (Flashcard, Boolean) -> Unit,
    onOpenUpgrade: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(FlashcardCategories.ALL) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val masteryMap = remember(masteryList) { masteryList.associateBy { it.cardId } }

    val deck = remember(flashcards, selectedCategory, shuffleSeed) {
        val base = if (selectedCategory == FlashcardCategories.ALL) flashcards
        else flashcards.filter { it.category == selectedCategory }
        if (shuffleSeed == 0) base else base.shuffled(kotlin.random.Random(shuffleSeed))
    }

    val safeIndex = if (deck.isEmpty()) 0 else currentIndex.coerceIn(0, deck.lastIndex)
    val card = deck.getOrNull(safeIndex)
    val masteredInDeck = deck.count { masteryMap[it.id]?.mastered == true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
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
                Column(modifier = Modifier.weight(1f)) {
                    Text("High-Yield Flashcards", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$masteredInDeck / ${deck.size} mastered",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        shuffleSeed = (shuffleSeed + 1) * 31
                        currentIndex = 0
                        flipped = false
                    },
                    modifier = Modifier.testTag("flashcard_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle deck",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Category chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FlashcardCategories.all) { category ->
                    val shortLabel = when (category) {
                        FlashcardCategories.BIOMEDICAL_WASTE -> "Biomedical Waste"
                        else -> category
                    }
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                            currentIndex = 0
                            flipped = false
                        },
                        label = { Text(shortLabel, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("flashcard_cat_${shortLabel.lowercase().replace(" ", "_")}")
                    )
                }
            }

            if (card == null) {
                EmptyStateCard(
                    icon = Icons.Rounded.Style,
                    title = "No flashcards in this category",
                    message = "Pick another category to continue revising."
                )
            } else {
                val locked = card.proOnly && !isPro
                val isMastered = masteryMap[card.id]?.mastered == true

                // Deck Progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Card ${safeIndex + 1} of ${deck.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isMastered) {
                        Surface(shape = RoundedCornerShape(999.dp), color = FreeGreenBg) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FreeGreen, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mastered", style = MaterialTheme.typography.labelSmall, color = FreeGreen)
                            }
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (safeIndex + 1).toFloat() / deck.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )

                // 3D Flip Card
                val rotation by animateFloatAsState(
                    targetValue = if (flipped && !locked) 180f else 0f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                    label = "flashcardFlip"
                )
                val density = LocalDensity.current.density
                val accent = categoryAccent(card.category)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .clickable {
                            if (locked) onOpenUpgrade() else flipped = !flipped
                        }
                        .testTag("flashcard_flip_surface")
                ) {
                    if (rotation <= 90f) {
                        // Front Face
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(accent, accent.copy(alpha = 0.82f))
                                        )
                                    )
                                    .padding(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = card.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    TierBadge(tier = card.accessTier)
                                }

                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (locked) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Lock,
                                                contentDescription = "Locked Pro card",
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(14.dp))
                                        Text(
                                            text = "Pro Flashcard",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Tap to unlock all high-yield cards with Pyrexia Pro",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.88f),
                                            textAlign = TextAlign.Center
                                        )
                                    } else {
                                        Text(
                                            text = card.front,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (locked) Icons.Outlined.Lock else Icons.Rounded.Flip,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (locked) "Tap to upgrade" else "Tap card to reveal answer",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    } else {
                        // Back Face (counter-rotated 180f so text reads left-to-right)
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp,
                            border = BorderStroke(2.dp, accent.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                            ) {
                                Text(
                                    text = "ANSWER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.TopStart)
                                )
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = card.back,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = MonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    if (card.keyPoint.isNotBlank()) {
                                        Spacer(Modifier.height(16.dp))
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lightbulb,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = card.keyPoint,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Tap to flip back",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Mastery Controls
                if (!locked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onMarkMastery(card, false) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_review_again_button")
                        ) {
                            Text("Review Again")
                        }
                        Button(
                            onClick = {
                                onMarkMastery(card, true)
                                if (safeIndex < deck.lastIndex) {
                                    currentIndex = safeIndex + 1
                                    flipped = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FreeGreen),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_mastered_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mastered")
                        }
                    }
                }

                // Navigation Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (safeIndex > 0) {
                                currentIndex = safeIndex - 1
                                flipped = false
                            }
                        },
                        enabled = safeIndex > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Previous")
                    }
                    Button(
                        onClick = {
                            if (safeIndex < deck.lastIndex) {
                                currentIndex = safeIndex + 1
                                flipped = false
                            } else {
                                currentIndex = 0
                                flipped = false
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("flashcard_next_button")
                    ) {
                        Text(if (safeIndex < deck.lastIndex) "Next" else "Restart")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private fun categoryAccent(category: String): Color = when (category) {
    FlashcardCategories.NORMAL_LAB_VALUES -> Color(0xFF0E5A5E)
    FlashcardCategories.EMERGENCY_DRUGS -> Color(0xFF9F1239)
    FlashcardCategories.BIOMEDICAL_WASTE -> Color(0xFF1E3A5F)
    FlashcardCategories.ANTIDOTES -> ProGold
    else -> Color(0xFF0F766E)
}
