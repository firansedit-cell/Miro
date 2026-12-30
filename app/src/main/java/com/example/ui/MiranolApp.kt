package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ads.AdsController
import com.example.ads.NoOpAdsController
import com.example.ui.screens.games.GamesHubScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.lessons.LessonsScreen
import com.example.ui.screens.practice.PracticeHubScreen
import com.example.ui.screens.progress.ProgressScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.viewmodel.MiranolViewModel

private enum class MiroDestination(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val labelRes: Int,
    val tag: String
) {
    HOME(Icons.Rounded.Home, Icons.Outlined.Home, R.string.nav_home, "nav_home"),
    LEARN(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, R.string.nav_learn, "nav_lessons"),
    PRACTICE(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, R.string.nav_practice, "nav_talk"),
    GAMES(Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, R.string.nav_games, "nav_games"),
    PROGRESS(Icons.Rounded.BarChart, Icons.Outlined.BarChart, R.string.nav_progress, "nav_progress")
}

@Composable
fun MiranolApp(
    viewModel: MiranolViewModel = viewModel(),
    adsController: AdsController = remember { NoOpAdsController() }
) {
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var lessonsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var practiceSubTab by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = showSettings) { showSettings = false }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!showSettings && !useRail) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            MiroDestination.entries.forEachIndexed { index, dest ->
                                val selected = currentTab == index
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (currentTab != index && index != MiroDestination.PRACTICE.ordinal) {
                                            viewModel.stopLiveConversation()
                                        }
                                        currentTab = index
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!showSettings && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        MiroDestination.entries.forEachIndexed { index, dest ->
                            val selected = currentTab == index
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (currentTab != index && index != MiroDestination.PRACTICE.ordinal) {
                                        viewModel.stopLiveConversation()
                                    }
                                    currentTab = index
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (showSettings) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { showSettings = false },
                                    modifier = Modifier.testTag("settings_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.title_settings),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SettingsScreen(
                                settings = appState.settings,
                                speechState = speechState,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetDailyGoal = viewModel::setDailyGoalTarget,
                                onSetSoundEnabled = viewModel::setSoundEnabled,
                                onSetVolume = viewModel::setVolume,
                                onSetSpeechRate = viewModel::setSpeechRate,
                                onSetAutoSpeak = viewModel::setAutoSpeak,
                                onSetShowPhonetics = viewModel::setShowPhonetics,
                                onSetPreferredEngine = viewModel::setPreferredEnglishEngine,
                                onSetLearnerName = viewModel::setLearnerName,
                                onTestVoice = {
                                    viewModel.speak(
                                        "Hello! Welcome to Miro. Let's practice clear English together.",
                                        isDiagnosticTest = true
                                    )
                                },
                                onPauseSpeaking = viewModel::pauseSpeaking,
                                onResumeSpeaking = viewModel::resumeSpeaking,
                                onStopSpeaking = viewModel::stopSpeaking,
                                onRefreshEngines = viewModel::refreshTtsEngines,
                                onInstallTtsData = viewModel.speechEngine::openInstallTtsData,
                                onOpenTtsSettings = viewModel.speechEngine::openTtsSettings,
                                onResetProgress = viewModel::resetAllProgress
                            )
                        }
                    } else {
                        when (currentTab) {
                            0 -> HomeScreen(
                                appState = appState,
                                speechState = speechState,
                                adsController = adsController,
                                onOpenLearn = { subTab ->
                                    lessonsSubTab = subTab
                                    currentTab = MiroDestination.LEARN.ordinal
                                },
                                onOpenPractice = { subTab ->
                                    practiceSubTab = subTab
                                    currentTab = MiroDestination.PRACTICE.ordinal
                                },
                                onOpenGames = { currentTab = MiroDestination.GAMES.ordinal },
                                onOpenProgress = { currentTab = MiroDestination.PROGRESS.ordinal },
                                onOpenSettings = { showSettings = true },
                                onSpeak = { text, rate -> viewModel.speak(text, overrideRate = rate) },
                                onNoticeAction = viewModel::handleSpeechNoticeAction,
                                onDismissNotice = viewModel::dismissSpeechNotice
                            )
                            1 -> LessonsScreen(
                                selectedTab = lessonsSubTab,
                                onSelectTab = { lessonsSubTab = it },
                                showPhonetics = appState.settings.showPhoneticGuides,
                                autoSpeak = appState.settings.autoSpeak,
                                masteredIds = appState.masteredIds,
                                speechState = speechState,
                                onSpeak = { text, rate -> viewModel.speak(text, overrideRate = rate) },
                                onPracticeItem = viewModel::recordLessonPractice,
                                onNoticeAction = viewModel::handleSpeechNoticeAction,
                                onDismissNotice = viewModel::dismissSpeechNotice
                            )
                            2 -> PracticeHubScreen(
                                selectedTab = practiceSubTab,
                                onSelectTab = { practiceSubTab = it },
                                showPhonetics = appState.settings.showPhoneticGuides,
                                isOnline = appState.isOnline,
                                speechState = speechState,
                                liveState = liveState,
                                onStartLive = viewModel::startLiveConversation,
                                onStopLive = viewModel::stopLiveConversation,
                                onToggleLiveMute = viewModel::toggleLiveMute,
                                onSendLiveText = viewModel::sendLiveText,
                                onClearLiveTranscript = viewModel::clearLiveTranscript,
                                onSpeak = { text, rate -> viewModel.speak(text, overrideRate = rate) },
                                onPracticeItem = viewModel::recordLessonPractice,
                                onNoticeAction = viewModel::handleSpeechNoticeAction,
                                onDismissNotice = viewModel::dismissSpeechNotice,
                                onOpenSettings = { showSettings = true }
                            )
                            3 -> GamesHubScreen(
                                appState = appState,
                                speechState = speechState,
                                adsController = adsController,
                                onSpeak = { text, rate -> viewModel.speak(text, overrideRate = rate) },
                                onRecordGameComplete = viewModel::recordGameComplete,
                                onNoticeAction = viewModel::handleSpeechNoticeAction,
                                onDismissNotice = viewModel::dismissSpeechNotice
                            )
                            4 -> ProgressScreen(
                                appState = appState,
                                adsController = adsController,
                                onOpenSettings = { showSettings = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
