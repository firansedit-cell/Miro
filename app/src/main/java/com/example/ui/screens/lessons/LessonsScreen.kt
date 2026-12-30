package com.example.ui.screens.lessons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SpeechNoticeAction
import com.example.audio.SpeechUiState
import com.example.audio.VoiceMatcher
import com.example.data.curriculum.CoreVocabularyMore
import com.example.data.curriculum.EnglishCurriculum
import com.example.data.curriculum.EverydayPhrasesContent
import com.example.data.model.LessonCategory
import com.example.ui.components.SpeakingNoticeBanner

/**
 * Modular English Learning Hub:
 * 0 = Vocabulary (14 categories)
 * 1 = Phonics (A–Z)
 * 2 = Phrases (Everyday natural English)
 */
@Composable
fun LessonsScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    showPhonetics: Boolean,
    autoSpeak: Boolean,
    masteredIds: Set<String>,
    speechState: SpeechUiState,
    onSpeak: (String, Float?) -> Unit,
    onPracticeItem: (itemId: String, categoryId: String, markMastered: Boolean) -> Unit,
    onNoticeAction: (SpeechNoticeAction) -> Unit,
    onDismissNotice: () -> Unit
) {
    val tabs = listOf("Vocabulary", "Phonics", "Phrases")
    var selectedCategory by remember { mutableStateOf<LessonCategory?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Learn English",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val active = selectedTab == index
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { onSelectTab(index) }
                                .testTag("learn_tab_$index"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (active) 1.dp else 0.dp
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            SpeakingNoticeBanner(
                message = speechState.noticeMessage,
                action = speechState.noticeAction,
                onAction = { onNoticeAction(speechState.noticeAction) },
                onDismiss = onDismissNotice
            )
        }

        when (selectedTab) {
            0 -> {
                val filtered = remember(selectedCategory) {
                    if (selectedCategory == null) CoreVocabularyMore.allLessons
                    else CoreVocabularyMore.allLessons.filter { it.category == selectedCategory }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    item {
                        CategoryFilterChip(
                            label = "All (${CoreVocabularyMore.allLessons.size})",
                            selected = selectedCategory == null,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = { selectedCategory = null }
                        )
                    }
                    items(LessonCategory.entries) { category ->
                        CategoryFilterChip(
                            label = category.title,
                            selected = selectedCategory == category,
                            accent = Color(category.accentHex),
                            onClick = { selectedCategory = category }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val key = VoiceMatcher.normalizeAudioKey(item.english)
                        VocabularyWordCard(
                            item = item,
                            isMastered = item.id in masteredIds,
                            showPhonetics = showPhonetics,
                            audioState = speechState.stateForKey(key),
                            onListen = {
                                onSpeak(item.english, null)
                                onPracticeItem(item.id, item.category.id, false)
                            },
                            onListenSlow = {
                                onSpeak(item.english, 0.72f)
                                onPracticeItem(item.id, item.category.id, false)
                            },
                            onMarkMastered = {
                                if (autoSpeak) onSpeak(item.english, null)
                                onPracticeItem(item.id, item.category.id, true)
                            }
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(EnglishCurriculum.letters, key = { it.upper }) { letter ->
                        val spoken = "${letter.upper}. ${letter.exampleWord}"
                        val key = VoiceMatcher.normalizeAudioKey(spoken)
                        PhonicsLetterCard(
                            letter = letter,
                            audioState = speechState.stateForKey(key),
                            onListen = {
                                onSpeak(spoken, null)
                                onPracticeItem("alpha_${letter.upper}", "alphabet", false)
                            }
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(EverydayPhrasesContent.phrases, key = { it.id }) { phrase ->
                        val key = VoiceMatcher.normalizeAudioKey(phrase.text)
                        UsefulPhraseCard(
                            phrase = phrase,
                            showPhonetics = showPhonetics,
                            audioState = speechState.stateForKey(key),
                            onListen = {
                                onSpeak(phrase.text, null)
                                onPracticeItem(phrase.id, "phrases", false)
                            },
                            onListenSlow = {
                                onSpeak(phrase.text, 0.74f)
                                onPracticeItem(phrase.id, "phrases", false)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
