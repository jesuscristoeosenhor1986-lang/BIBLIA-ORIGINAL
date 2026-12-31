package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BibleBook
import com.example.data.model.BibleCatalog
import com.example.data.model.Testament
import com.example.ui.components.TestamentBadge
import com.example.ui.components.testamentAccentColor
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterPickerSheet(
    book: BibleBook,
    currentChapter: Int?,
    currentVerse: Int? = null,
    curatedChapters: Set<Int>,
    onSelectChapter: (Int) -> Unit,
    loadVerseNumbers: (suspend (Int, Int) -> List<Int>)? = null,
    onSelectVerse: ((Int, Int) -> Unit)? = null,
    onOpenBooksMenu: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = testamentAccentColor(book.testament)
    val chapters = remember(book.chapterCount) { (1..book.chapterCount).toList() }
    val supportsVerseStep = loadVerseNumbers != null && onSelectVerse != null

    var selectedChapterForVerses by remember(book.order) { mutableStateOf<Int?>(null) }
    var verseNumbers by remember(book.order) { mutableStateOf<List<Int>>(emptyList()) }
    var isLoadingVerses by remember(book.order) { mutableStateOf(false) }

    LaunchedEffect(selectedChapterForVerses) {
        val ch = selectedChapterForVerses ?: return@LaunchedEffect
        if (loadVerseNumbers == null) return@LaunchedEffect
        isLoadingVerses = true
        verseNumbers = loadVerseNumbers(book.order, ch)
        isLoadingVerses = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TestamentBadge(testament = book.testament, compact = true)
                    Text(
                        text = "${book.order.toString().padStart(2, '0')} · ${book.section.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = book.nameOriginal,
                    fontFamily = if (book.testament == Testament.OLD) HebrewScriptFamily else GreekScriptFamily,
                    fontSize = if (book.testament == Testament.OLD) 20.sp else 14.sp,
                    color = accent
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            AnimatedContent(
                targetState = selectedChapterForVerses,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "chapter_to_verse_picker"
            ) { activeChapter ->
                if (activeChapter == null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = book.namePt,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${book.translit} · ${book.chapterCount} ${if (book.chapterCount == 1) "capítulo" else "capítulos"}",
                            fontFamily = GreekScriptFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (curatedChapters.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(accent, CircleShape)
                                )
                                Text(
                                    text = "Capítulos com ponto têm notas de estudo e glosas em português",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 54.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 420.dp)
                                .testTag("chapter_picker_grid"),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(items = chapters, key = { it }) { chapter ->
                                val isSelected = chapter == currentChapter
                                val hasCurated = chapter in curatedChapters
                                Surface(
                                    onClick = {
                                        if (supportsVerseStep) {
                                            selectedChapterForVerses = chapter
                                        } else {
                                            onSelectChapter(chapter)
                                        }
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("pick_chapter_${book.order}_$chapter"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isSelected -> accent
                                        hasCurated -> accent.copy(alpha = 0.12f)
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected || hasCurated) 1.dp else 0.5.dp,
                                        color = if (isSelected || hasCurated) {
                                            accent.copy(alpha = if (isSelected) 1f else 0.5f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$chapter",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = if (isSelected || hasCurated) FontWeight.Bold else FontWeight.Medium,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.surface
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        if (hasCurated && !isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(5.dp)
                                                    .size(6.dp)
                                                    .background(accent, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (onOpenBooksMenu != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onOpenBooksMenu()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("chapter_picker_open_books_menu"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ver lista completa de livros (${BibleCatalog.TOTAL_BOOKS})")
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { selectedChapterForVerses = null },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chapter_picker_back_to_chapters")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar aos capítulos",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Capítulos")
                            }
                            Text(
                                text = "Passo 2 de 2",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${book.namePt} $activeChapter",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isLoadingVerses) {
                                "Carregando versículos…"
                            } else {
                                "Escolha o versículo (${verseNumbers.size} ${if (verseNumbers.size == 1) "versículo" else "versículos"})"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onSelectChapter(activeChapter) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pick_whole_chapter_${book.order}_$activeChapter"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Abrir capítulo inteiro (v. 1)")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isLoadingVerses) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = accent)
                            }
                        } else if (verseNumbers.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Não foi possível listar os versículos deste capítulo. Use o botão acima para abrir o capítulo inteiro.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 54.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .heightIn(max = 380.dp)
                                    .testTag("verse_picker_grid"),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(items = verseNumbers, key = { it }) { verseNum ->
                                    val isCurrentVerse = activeChapter == currentChapter && verseNum == currentVerse
                                    Surface(
                                        onClick = { onSelectVerse?.invoke(activeChapter, verseNum) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("pick_verse_${book.order}_${activeChapter}_$verseNum"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isCurrentVerse) {
                                            accent
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        border = BorderStroke(
                                            width = if (isCurrentVerse) 1.dp else 0.5.dp,
                                            color = if (isCurrentVerse) accent else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$verseNum",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (isCurrentVerse) FontWeight.Bold else FontWeight.Medium,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = if (isCurrentVerse) {
                                                    MaterialTheme.colorScheme.surface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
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
    }
}
