package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PhoneticPronunciationEngine
import com.example.data.local.ReaderSettings
import com.example.data.model.AlphabetEntry
import com.example.data.model.Testament
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.PhoneticGuideText
import com.example.ui.components.TransliterationLine
import com.example.ui.components.testamentAccentColor
import com.example.ui.components.testamentContainerColor
import com.example.ui.components.testamentOnContainerColor
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily
import com.example.ui.theme.PronunciationSansFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlphabetGuideScreen(
    initialTestament: Testament,
    hebrewAlphabet: List<AlphabetEntry>,
    greekAlphabet: List<AlphabetEntry>,
    settings: ReaderSettings = ReaderSettings(),
    audioState: AudioPlaybackState = AudioPlaybackState(),
    onSpeakEntry: (AlphabetEntry, Testament) -> Unit = { _, _ -> },
    onCycleSpeechRate: () -> Unit = {},
    onRetryAudio: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onBack: () -> Unit
) {
    var selectedTab by remember(initialTestament) {
        mutableIntStateOf(if (initialTestament == Testament.NEW) 1 else 0)
    }

    val currentTestament = if (selectedTab == 0) Testament.OLD else Testament.NEW
    val entries = if (selectedTab == 0) hebrewAlphabet else greekAlphabet
    val accent = testamentAccentColor(currentTestament)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("alphabet_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Guia de Alfabetos e Voz",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Pronúncia em texto PT-BR e áudio de cada letra",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            AudioMiniPlayerBar(
                audioState = audioState,
                onCycleSpeed = onCycleSpeechRate,
                onRetry = onRetryAudio,
                onStop = onStopAudio,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.widthIn(max = 680.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Hebraico (Alefbet)") },
                    modifier = Modifier.testTag("tab_hebrew")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Grego (Koinê)") },
                    modifier = Modifier.testTag("tab_greek")
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "intro") {
                    Surface(
                        color = testamentContainerColor(currentTestament),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (selectedTab == 0) {
                                "O hebraico é lido da direita para a esquerda (←). Toque no botão de áudio em qualquer letra para ouvir a pronúncia da palavra bíblica de exemplo."
                            } else {
                                "O grego koinê é lido da esquerda para a direita (→). Toque no botão de áudio em qualquer letra para ouvir a pronúncia conforme a tradição selecionada."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 19.sp,
                            color = testamentOnContainerColor(currentTestament),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                items(items = entries, key = { "${currentTestament.shortLabel}_${it.name}" }) { entry ->
                    val targetId = "letter:${currentTestament.shortLabel}:${entry.name}"
                    val isLoading = audioState.targetId == targetId && audioState.status == AudioStatus.LOADING
                    val isPlaying = audioState.targetId == targetId && audioState.status == AudioStatus.PLAYING
                    val examplePhonetic = remember(
                        entry.exampleOriginal,
                        currentTestament,
                        settings.hebrewPronunciation,
                        settings.greekPronunciation
                    ) {
                        PhoneticPronunciationEngine.pronounce(
                            originalText = entry.exampleOriginal,
                            testament = currentTestament,
                            hebrewStyle = settings.hebrewPronunciation,
                            greekStyle = settings.greekPronunciation
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isPlaying) 1.5.dp else 0.75.dp,
                            color = if (isPlaying) accent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = testamentContainerColor(currentTestament),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (entry.finalForm != null) {
                                                "${entry.symbol} ${entry.finalForm}"
                                            } else {
                                                entry.symbol
                                            },
                                            fontFamily = if (selectedTab == 0) {
                                                HebrewScriptFamily
                                            } else {
                                                GreekScriptFamily
                                            },
                                            fontSize = if (entry.symbol.length > 2) 18.sp else if (entry.finalForm != null) 22.sp else 28.sp,
                                            color = testamentOnContainerColor(currentTestament),
                                            textAlign = TextAlign.Center
                                        )
                                        if (entry.finalForm != null) {
                                            Text(
                                                text = "final",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = PronunciationSansFamily,
                                                    fontSize = 10.sp
                                                ),
                                                color = testamentOnContainerColor(currentTestament).copy(alpha = 0.78f)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = entry.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = PronunciationSansFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            color = accent.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = entry.transliteration,
                                                fontFamily = PronunciationSansFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                letterSpacing = 0.3.sp,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = entry.pronunciationPt,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = PronunciationSansFamily,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeakEntry(entry, currentTestament) },
                                    modifier = Modifier.testTag("alphabet_listen_${entry.name}")
                                ) {
                                    when {
                                        isLoading -> {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                color = accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        isPlaying -> {
                                            Icon(
                                                imageVector = Icons.Filled.Stop,
                                                contentDescription = "Parar pronúncia de ${entry.name}",
                                                tint = accent,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        else -> {
                                            Icon(
                                                imageVector = Icons.Outlined.VolumeUp,
                                                contentDescription = "Ouvir pronúncia de ${entry.name}",
                                                tint = accent,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Dedicated clear example card stacked below so letters never crowd
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CompositionLocalProvider(
                                            LocalLayoutDirection provides if (selectedTab == 0) {
                                                LayoutDirection.Rtl
                                            } else {
                                                LayoutDirection.Ltr
                                            }
                                        ) {
                                            Text(
                                                text = entry.exampleOriginal,
                                                fontFamily = if (selectedTab == 0) {
                                                    HebrewScriptFamily
                                                } else {
                                                    GreekScriptFamily
                                                },
                                                fontSize = if (selectedTab == 0) 20.sp else 17.sp,
                                                lineHeight = if (selectedTab == 0) 28.sp else 23.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Text(
                                            text = "“${entry.exampleMeaning}”",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = PronunciationSansFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (examplePhonetic.isNotBlank()) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Como ler:",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = PronunciationSansFamily,
                                                    fontSize = 12.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            PhoneticGuideText(
                                                phoneticText = examplePhonetic,
                                                accentColor = accent,
                                                fontSize = 15.5.sp,
                                                lineHeight = 22.sp
                                            )
                                        }
                                    }
                                    TransliterationLine(
                                        text = "Transliteração: ${entry.exampleTranslit}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp,
                                        fontWeight = FontWeight.Normal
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
