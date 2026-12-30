package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SpeechUiState
import com.example.data.curriculum.AmharicFidelData
import com.example.data.curriculum.CoreVocabulary
import com.example.data.curriculum.CoreVocabularyMore
import com.example.data.curriculum.EnglishCurriculum
import com.example.data.curriculum.OromoAlphabetData
import com.example.data.model.Difficulty
import com.example.data.model.GameType
import com.example.data.model.LearningLanguage
import com.example.data.model.LessonCategory
import com.example.ui.components.LessonIllustration
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.SpeakingNoticeBanner
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.TryAgainAmber
import com.example.ui.theme.TryAgainAmberSoft
import com.example.ui.theme.WarmOutline
import com.example.ui.theme.ethiopicTextStyle

private data class GameOption(
    val label: String,
    val isEthiopic: Boolean = false,
    val colorHex: Long? = null,
    val illustrationKey: String? = null,
    val speakText: String = label,
    val speakLang: LearningLanguage = LearningLanguage.ENGLISH
)

private data class GameRound(
    val instruction: String,
    val headline: String? = null,
    val headlineEthiopic: Boolean = false,
    val illustrationKey: String? = null,
    val colorHex: Long? = null,
    val numberValue: Int? = null,
    val speakText: String? = null,
    val speakLang: LearningLanguage = LearningLanguage.ENGLISH,
    val phoneticHint: String? = null,
    val options: List<GameOption>,
    val correctIndex: Int,
    val celebrationText: String
)

private fun buildRounds(
    gameType: GameType,
    language: LearningLanguage,
    difficulty: Difficulty
): List<GameRound> {
    val total = difficulty.rounds
    val optCount = difficulty.optionCount.coerceIn(2, 4)

    return when (gameType) {
        GameType.PICTURE_MATCH -> {
            val pool = CoreVocabularyMore.allLessons.filter {
                it.category in listOf(
                    LessonCategory.ANIMALS,
                    LessonCategory.FRUITS,
                    LessonCategory.VEGETABLES,
                    LessonCategory.FOOD,
                    LessonCategory.EVERYDAY_OBJECTS,
                    LessonCategory.TRANSPORTATION,
                    LessonCategory.NATURE,
                    LessonCategory.SCHOOL,
                    LessonCategory.VOCABULARY
                )
            }.shuffled()
            pool.take(total).map { target ->
                val choices = (listOf(target) + pool.filter { it.id != target.id }.shuffled().take(optCount - 1)).shuffled()
                GameRound(
                    instruction = if (language == LearningLanguage.AMHARIC) "ሥዕሉን ተመልከትና ትክክለኛውን የአማርኛ ቃል ምረጥ!" else "Look at the picture and pick its ${language.displayName} word!",
                    illustrationKey = target.illustrationKey,
                    speakText = target.textFor(language),
                    speakLang = language,
                    phoneticHint = target.phoneticFor(language),
                    options = choices.map {
                        GameOption(
                            label = it.textFor(language),
                            isEthiopic = language == LearningLanguage.AMHARIC,
                            speakText = it.textFor(language),
                            speakLang = language
                        )
                    },
                    correctIndex = choices.indexOfFirst { it.id == target.id },
                    celebrationText = if (language == LearningLanguage.AMHARIC) {
                        "${target.amharic} — ${target.english} — ${target.oromo}"
                    } else {
                        "${target.english} · ${target.amharic} · ${target.oromo}"
                    }
                )
            }
        }

        GameType.LETTER_RECOG -> {
            when (language) {
                LearningLanguage.ENGLISH -> {
                    val pool = EnglishCurriculum.letters.shuffled()
                    pool.take(total).map { target ->
                        val choices = (listOf(target) + pool.filter { it.upper != target.upper }.shuffled().take(optCount - 1)).shuffled()
                        GameRound(
                            instruction = "Find the letter that starts '${target.exampleWord}'!",
                            illustrationKey = target.illustrationKey,
                            colorHex = target.colorHex,
                            speakText = target.exampleWord,
                            speakLang = LearningLanguage.ENGLISH,
                            options = choices.map {
                                GameOption(
                                    label = "${it.upper} ${it.lower}",
                                    speakText = "${it.upper}",
                                    speakLang = LearningLanguage.ENGLISH
                                )
                            },
                            correctIndex = choices.indexOfFirst { it.upper == target.upper },
                            celebrationText = "${target.upper} is for ${target.exampleWord}!"
                        )
                    }
                }
                LearningLanguage.AMHARIC -> {
                    val pool = AmharicFidelData.fidelRows.shuffled()
                    pool.take(total).map { target ->
                        val choices = (listOf(target) + pool.filter { it.baseName != target.baseName }.shuffled().take(optCount - 1)).shuffled()
                        GameRound(
                            instruction = "የትኛው ፊደል «${target.orders.first().syllable}» የሚለውን ድምፅ ያሰማል?",
                            headline = target.orders.first().syllable,
                            speakText = target.orders.first().glyph,
                            speakLang = LearningLanguage.AMHARIC,
                            phoneticHint = target.orders.first().syllable,
                            options = choices.map {
                                GameOption(
                                    label = it.orders.first().glyph,
                                    isEthiopic = true,
                                    speakText = it.orders.first().glyph,
                                    speakLang = LearningLanguage.AMHARIC
                                )
                            },
                            correctIndex = choices.indexOfFirst { it.baseName == target.baseName },
                            celebrationText = "${target.orders.first().glyph} የ «${target.orders.first().syllable}» ድምፅ ነው።"
                        )
                    }
                }
                LearningLanguage.OROMO -> {
                    val pool = OromoAlphabetData.letters.shuffled()
                    pool.take(total).map { target ->
                        val choices = (listOf(target) + pool.filter { it.upper != target.upper }.shuffled().take(optCount - 1)).shuffled()
                        GameRound(
                            instruction = "Which Qubee letter starts '${target.exampleWord}' (${target.englishMeaning})?",
                            headline = target.exampleWord,
                            speakText = target.exampleWord,
                            speakLang = LearningLanguage.OROMO,
                            phoneticHint = target.soundHint,
                            options = choices.map {
                                GameOption(
                                    label = "${it.upper} (${it.lower})",
                                    speakText = it.upper,
                                    speakLang = LearningLanguage.OROMO
                                )
                            },
                            correctIndex = choices.indexOfFirst { it.upper == target.upper },
                            celebrationText = "${target.upper} starts ${target.exampleWord}!"
                        )
                    }
                }
            }
        }

        GameType.LISTEN_CHOOSE -> {
            val pool = CoreVocabularyMore.allLessons.filter {
                it.category in listOf(LessonCategory.ANIMALS, LessonCategory.FRUITS, LessonCategory.BODY, LessonCategory.SCHOOL)
            }.shuffled()
            pool.take(total).map { target ->
                val choices = (listOf(target) + pool.filter { it.id != target.id }.shuffled().take(optCount - 1)).shuffled()
                GameRound(
                    instruction = if (language == LearningLanguage.AMHARIC) "ድምፁን ለማዳመጥ «አዳምጥ»ን ተጫን፤ ከዚያ ተመሳሳዩን ቃል ምረጥ።" else "Tap Listen! Then pick the matching ${language.displayName} word.",
                    headline = if (language == LearningLanguage.AMHARIC) "አዳምጥ፦ «${target.phoneticFor(language)}»" else "Listen: \"${target.phoneticFor(language)}\"",
                    speakText = target.textFor(language),
                    speakLang = language,
                    phoneticHint = target.phoneticFor(language),
                    options = choices.map {
                        GameOption(
                            label = it.textFor(language),
                            isEthiopic = language == LearningLanguage.AMHARIC,
                            illustrationKey = it.illustrationKey,
                            speakText = it.textFor(language),
                            speakLang = language
                        )
                    },
                    correctIndex = choices.indexOfFirst { it.id == target.id },
                    celebrationText = if (language == LearningLanguage.AMHARIC) {
                        "ትክክል አዳመጥክ! ${target.textFor(language)} — ${target.english}"
                    } else {
                        "Great ears! ${target.textFor(language)} = ${target.english}!"
                    }
                )
            }
        }

        GameType.NUMBER_CHALLENGE -> {
            val pool = CoreVocabulary.numbers.shuffled()
            pool.take(total).map { target ->
                val choices = (listOf(target) + pool.filter { it.id != target.id }.shuffled().take(optCount - 1)).shuffled()
                GameRound(
                    instruction = if (language == LearningLanguage.AMHARIC) "የሚታዩትን ከዋክብት ቁጠር። ስንት ናቸው?" else "Count the bright stars! How many do you see?",
                    illustrationKey = "number",
                    numberValue = target.numberValue,
                    speakText = target.textFor(language),
                    speakLang = language,
                    phoneticHint = target.phoneticFor(language),
                    options = choices.map {
                        GameOption(
                            label = "${it.numberValue} · ${it.textFor(language)}",
                            isEthiopic = language == LearningLanguage.AMHARIC,
                            speakText = it.textFor(language),
                            speakLang = language
                        )
                    },
                    correctIndex = choices.indexOfFirst { it.id == target.id },
                    celebrationText = if (language == LearningLanguage.AMHARIC) {
                        "${target.numberValue} በአማርኛ ${target.textFor(language)} ይባላል።"
                    } else {
                        "${target.numberValue} is ${target.textFor(language)}!"
                    }
                )
            }
        }

        GameType.COLOR_RECOG -> {
            val pool = CoreVocabulary.colors.shuffled()
            pool.take(total).map { target ->
                val choices = (listOf(target) + pool.filter { it.id != target.id }.shuffled().take(optCount - 1)).shuffled()
                GameRound(
                    instruction = if (language == LearningLanguage.AMHARIC) "«${target.textFor(language)}» የትኛው ቀለም ነው?" else "Which color splash is '${target.textFor(language)}'?",
                    headline = target.textFor(language),
                    headlineEthiopic = language == LearningLanguage.AMHARIC,
                    speakText = target.textFor(language),
                    speakLang = language,
                    phoneticHint = target.phoneticFor(language),
                    options = choices.map {
                        GameOption(
                            label = it.textFor(language),
                            isEthiopic = language == LearningLanguage.AMHARIC,
                            colorHex = it.colorHex,
                            speakText = it.textFor(language),
                            speakLang = language
                        )
                    },
                    correctIndex = choices.indexOfFirst { it.id == target.id },
                    celebrationText = if (language == LearningLanguage.AMHARIC) {
                        "${target.amharic} ቀለም ነው። (${target.english})"
                    } else {
                        "${target.english} · ${target.amharic} · ${target.oromo}!"
                    }
                )
            }
        }

        else -> {
            // THREE_LANG challenge
            val pool = CoreVocabularyMore.allLessons.filter {
                it.category in listOf(LessonCategory.ANIMALS, LessonCategory.FRUITS, LessonCategory.COLORS, LessonCategory.FAMILY, LessonCategory.GREETINGS)
            }.shuffled()
            pool.take(total).mapIndexed { idx, target ->
                val pairMode = idx % 3
                val sourceLang = when (pairMode) {
                    0 -> LearningLanguage.ENGLISH
                    1 -> LearningLanguage.AMHARIC
                    else -> LearningLanguage.OROMO
                }
                val targetLang = when (pairMode) {
                    0 -> LearningLanguage.AMHARIC
                    1 -> LearningLanguage.OROMO
                    else -> LearningLanguage.ENGLISH
                }
                val choices = (listOf(target) + pool.filter { it.id != target.id }.shuffled().take(optCount - 1)).shuffled()
                GameRound(
                    instruction = "Match ${sourceLang.displayName} → ${targetLang.displayName}!",
                    headline = target.textFor(sourceLang),
                    headlineEthiopic = sourceLang == LearningLanguage.AMHARIC,
                    illustrationKey = target.illustrationKey,
                    colorHex = target.colorHex,
                    speakText = target.textFor(targetLang),
                    speakLang = targetLang,
                    phoneticHint = target.phoneticFor(targetLang),
                    options = choices.map {
                        GameOption(
                            label = it.textFor(targetLang),
                            isEthiopic = targetLang == LearningLanguage.AMHARIC,
                            speakText = it.textFor(targetLang),
                            speakLang = targetLang
                        )
                    },
                    correctIndex = choices.indexOfFirst { it.id == target.id },
                    celebrationText = "${target.english} = ${target.amharic} = ${target.oromo}"
                )
            }
        }
    }
}

/**
 * This screen requests speech through [onSpeak]. Actual Android TextToSpeech setup,
 * voice availability, audio focus, and language-data installation belong to the
 * audio layer that supplies this callback.
 */
@Composable
fun MultipleChoiceGamePlayer(
    gameType: GameType,
    language: LearningLanguage,
    difficulty: Difficulty,
    speechState: SpeechUiState,
    onSpeak: (String, LearningLanguage, String?) -> Unit,
    onGameComplete: (score: Int, maxScore: Int) -> Unit,
    onBack: () -> Unit
) {
    val accent = Color(gameType.accentHex)
    var sessionSeed by remember { mutableIntStateOf(0) }
    val rounds = remember(gameType, language, difficulty, sessionSeed) {
        buildRounds(gameType, language, difficulty)
    }

    var roundIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var score by remember(sessionSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(sessionSeed, roundIndex) { mutableStateOf<Int?>(null) }
    var finished by remember(sessionSeed) { mutableStateOf(false) }

    if (finished) {
        val stars = (score.coerceAtLeast(1) + difficulty.starBonus).coerceAtMost(10)
        GameCelebrationCard(
            gameTitle = gameType.title,
            score = score,
            maxScore = rounds.size,
            starsEarned = stars,
            onPlayAgain = { sessionSeed += 1 },
            onBackToGames = onBack,
            onCelebrateSpeak = {
                if (speechState.soundEnabled && speechState.volume > 0.01f) {
                    onSpeak(
                        "Yay! Great job! You finished ${gameType.title} and earned $stars stars!",
                        LearningLanguage.ENGLISH,
                        null
                    )
                }
            }
        )
        return
    }

    val current = rounds[roundIndex]
    val answered = selectedOption != null
    val isCorrect = selectedOption == current.correctIndex

    LaunchedEffect(sessionSeed, roundIndex) {
        if (speechState.soundEnabled && speechState.volume > 0.01f) {
            val autoText = current.speakText ?: current.instruction
            val autoLang = if (current.speakText != null) current.speakLang else language
            onSpeak(autoText, autoLang, current.phoneticHint)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GameTopProgress(
            title = gameType.title,
            subtitle = "${language.displayName} · ${difficulty.label}",
            accent = accent,
            score = score,
            roundIndex = roundIndex,
            totalRounds = rounds.size,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.25f)),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = current.instruction,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        SpeakerIconButton(
                            state = speechState.stateForKey(
                                com.example.audio.VoiceMatcher.normalizeAudioKey(current.instruction),
                                language
                            ),
                            accentColor = accent,
                            contentDescriptionText = if (language == LearningLanguage.AMHARIC) "መመሪያውን አዳምጥ" else "Listen to instruction",
                            onClick = {
                                onSpeak(current.instruction, language, null)
                            },
                            modifier = Modifier.testTag("game_instruction_speaker")
                        )
                    }

                    if (current.illustrationKey != null) {
                        Box(
                            modifier = Modifier
                                .size(128.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(accent.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            LessonIllustration(
                                key = current.illustrationKey,
                                contentDescriptionText = current.headline ?: gameType.title,
                                size = 108.dp,
                                colorHex = current.colorHex,
                                numberValue = current.numberValue
                            )
                        }
                    }

                    if (!current.headline.isNullOrBlank()) {
                        Text(
                            text = current.headline,
                            style = if (current.headlineEthiopic) {
                                ethiopicTextStyle(MaterialTheme.typography.displayMedium)
                            } else {
                                MaterialTheme.typography.headlineLarge
                            },
                            color = InkDark,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (current.speakText != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = current.speakLang.softContainer,
                            modifier = Modifier
                                .clickable {
                                    onSpeak(current.speakText, current.speakLang, current.phoneticHint)
                                }
                                .testTag("game_listen_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (language == LearningLanguage.AMHARIC) "አዳምጥ" else "Listen",
                                    tint = current.speakLang.accent
                                )
                                Text(
                                    text = if (language == LearningLanguage.AMHARIC) "አዳምጥ" else "Listen",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = current.speakLang.accent
                                )
                            }
                        }
                    }
                }
            }

            SpeakingNoticeBanner(message = speechState.noticeMessage)

            // Options list
            current.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOption == idx
                val isRightOpt = idx == current.correctIndex
                val bg = when {
                    answered && isRightOpt -> CorrectGreenSoft
                    answered && isSelected && !isRightOpt -> TryAgainAmberSoft
                    else -> MaterialTheme.colorScheme.surface
                }
                val border = when {
                    answered && isRightOpt -> CorrectGreen
                    answered && isSelected && !isRightOpt -> TryAgainAmber
                    else -> WarmOutline
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 62.dp)
                        .clickable(enabled = !answered) {
                            selectedOption = idx
                            if (idx == current.correctIndex) {
                                score += 1
                            }
                            if (speechState.soundEnabled && speechState.volume > 0.01f) {
                                onSpeak(opt.speakText, opt.speakLang, null)
                            }
                        }
                        .testTag("game_option_$idx"),
                    shape = RoundedCornerShape(20.dp),
                    color = bg,
                    border = BorderStroke(if (answered && (isRightOpt || isSelected)) 2.dp else 1.2.dp, border),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (opt.colorHex != null) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(opt.colorHex))
                            )
                        } else if (opt.illustrationKey != null) {
                            LessonIllustration(
                                key = opt.illustrationKey,
                                contentDescriptionText = opt.label,
                                size = 44.dp
                            )
                        }
                        Text(
                            text = opt.label,
                            style = if (opt.isEthiopic) {
                                ethiopicTextStyle(MaterialTheme.typography.titleLarge)
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        SpeakerIconButton(
                            state = speechState.stateForKey(
                                com.example.audio.VoiceMatcher.normalizeAudioKey(opt.speakText),
                                opt.speakLang
                            ),
                            accentColor = opt.speakLang.accent,
                            contentDescriptionText = if (language == LearningLanguage.AMHARIC) "${opt.label}ን አዳምጥ" else "Listen to ${opt.label}",
                            onClick = { onSpeak(opt.speakText, opt.speakLang, null) },
                            modifier = Modifier.testTag("game_option_speaker_$idx")
                        )
                    }
                }
            }

            if (answered) {
                RoundFeedbackBanner(
                    isCorrect = isCorrect,
                    message = if (isCorrect) {
                        if (language == LearningLanguage.AMHARIC) "በጣም ጥሩ! ${current.celebrationText}" else "Awesome! ${current.celebrationText}"
                    } else {
                        if (language == LearningLanguage.AMHARIC) "ጥሩ ሙከራ! ትክክለኛው መልስ፦ ${current.celebrationText}" else "Nice try! Answer: ${current.celebrationText}"
                    },
                    accent = accent
                )

                Button(
                    onClick = {
                        if (roundIndex < rounds.lastIndex) {
                            roundIndex += 1
                        } else {
                            onGameComplete(score, rounds.size)
                            finished = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isCorrect) BrandGreen else BrandBlue),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("game_next_round_button")
                ) {
                    Text(if (language == LearningLanguage.AMHARIC) { if (roundIndex < rounds.lastIndex) "ቀጣይ ጥያቄ" else "ኮከቦቼን እይ" } else { if (roundIndex < rounds.lastIndex) "Next Question" else "See My Stars!" })
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
