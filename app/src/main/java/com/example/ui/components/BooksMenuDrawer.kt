package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BibleWordCounter
import com.example.data.model.BibleBook
import com.example.data.model.BibleCatalog
import com.example.data.model.CanonSection
import com.example.data.model.Testament
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BooksMenuDrawerSheet(
    allBooks: List<BibleBook>,
    activePassageId: String,
    curatedChaptersByBook: Map<Int, Set<Int>>,
    onSelectChapter: (Int, Int) -> Unit,
    loadVerseNumbers: (suspend (Int, Int) -> List<Int>)? = null,
    onSelectVerse: ((Int, Int, Int) -> Unit)? = null,
    onClose: () -> Unit
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var testamentFilter by rememberSaveable { mutableStateOf<Testament?>(null) }
    val activePair = remember(activePassageId) { BibleCatalog.parseChapterId(activePassageId) }
    var expandedBookOrder by rememberSaveable(activePair?.first) {
        mutableStateOf<Int?>(null)
    }
    var selectedChapterPair by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var drawerVerseNumbers by remember { mutableStateOf<List<Int>>(emptyList()) }
    var isLoadingDrawerVerses by remember { mutableStateOf(false) }
    val supportsVerseStep = loadVerseNumbers != null && onSelectVerse != null

    LaunchedEffect(selectedChapterPair) {
        val target = selectedChapterPair ?: return@LaunchedEffect
        if (loadVerseNumbers == null) return@LaunchedEffect
        isLoadingDrawerVerses = true
        drawerVerseNumbers = loadVerseNumbers(target.first, target.second)
        isLoadingDrawerVerses = false
    }

    val groupedBooks = remember(allBooks, testamentFilter, searchText) {
        val normQuery = BibleWordCounter.normalize(searchText.trim())
        val rawTrim = searchText.trim()
        val filtered = allBooks.filter { book ->
            val matchesTestament = testamentFilter == null || book.testament == testamentFilter
            val matchesQuery = normQuery.isEmpty() ||
                BibleWordCounter.normalize(book.namePt).contains(normQuery) ||
                BibleWordCounter.normalize(book.translit).contains(normQuery) ||
                book.nameOriginal.contains(rawTrim, ignoreCase = true) ||
                book.order.toString() == rawTrim
            matchesTestament && matchesQuery
        }
        CanonSection.entries.mapNotNull { section ->
            val sectionBooks = filtered.filter { it.section == section }
            if (sectionBooks.isEmpty()) null else section to sectionBooks
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .widthIn(min = 300.dp, max = 360.dp)
            .fillMaxHeight()
            .testTag("books_menu_drawer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Drawer Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MENU DE LIVROS · ${allBooks.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Livros da Bíblia",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_books_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Fechar menu de livros"
                    )
                }
            }

            // Quick search field
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("drawer_books_search_input"),
                placeholder = { Text("Buscar livro…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(
                            onClick = { searchText = "" },
                            modifier = Modifier.testTag("drawer_books_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Limpar busca"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )

            // Testament filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = testamentFilter == null,
                    onClick = { testamentFilter = null },
                    label = { Text("Todos (${allBooks.size})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("drawer_filter_all")
                )
                FilterChip(
                    selected = testamentFilter == Testament.OLD,
                    onClick = { testamentFilter = Testament.OLD },
                    label = { Text("AT (${allBooks.count { it.testament == Testament.OLD }})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("drawer_filter_ot")
                )
                FilterChip(
                    selected = testamentFilter == Testament.NEW,
                    onClick = { testamentFilter = Testament.NEW },
                    label = { Text("NT (${allBooks.count { it.testament == Testament.NEW }})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("drawer_filter_nt")
                )
                FilterChip(
                    selected = testamentFilter == Testament.APOCRYPHA,
                    onClick = { testamentFilter = Testament.APOCRYPHA },
                    label = { Text("Apócrifos (${allBooks.count { it.testament == Testament.APOCRYPHA }})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("drawer_filter_apocrypha")
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = 6.dp)
            )

            if (groupedBooks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum livro encontrado para “${searchText.trim()}”.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("drawer_books_list"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    groupedBooks.forEach { (section, booksInSection) ->
                        item(key = "section_${section.name}") {
                            val sectionColor = testamentAccentColor(section.testament)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TestamentBadge(testament = section.testament, compact = true)
                                Text(
                                    text = section.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 0.8.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = sectionColor
                                )
                            }
                        }

                        items(
                            items = booksInSection,
                            key = { "drawer_book_${it.order}" }
                        ) { book ->
                            val isActiveBook = activePair?.first == book.order
                            val isExpanded = expandedBookOrder == book.order
                            val accent = testamentAccentColor(book.testament)
                            val curatedChapters = curatedChaptersByBook[book.order].orEmpty()

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (book.chapterCount == 1 && !supportsVerseStep) {
                                                onSelectChapter(book.order, 1)
                                            } else if (book.chapterCount == 1 && supportsVerseStep) {
                                                if (isExpanded && selectedChapterPair == (book.order to 1)) {
                                                    expandedBookOrder = null
                                                    selectedChapterPair = null
                                                } else {
                                                    expandedBookOrder = book.order
                                                    selectedChapterPair = book.order to 1
                                                }
                                            } else {
                                                expandedBookOrder = if (isExpanded) null else book.order
                                                selectedChapterPair = null
                                            }
                                        }
                                        .testTag("drawer_book_item_${book.order}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isExpanded -> accent.copy(alpha = 0.12f)
                                        isActiveBook -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = if (isExpanded || isActiveBook) {
                                        BorderStroke(0.75.dp, accent.copy(alpha = 0.45f))
                                    } else {
                                        null
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = book.order.toString().padStart(2, '0'),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = accent
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = book.namePt,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = if (isActiveBook || isExpanded) FontWeight.SemiBold else FontWeight.Medium
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${book.chapterCount} ${if (book.chapterCount == 1) "capítulo" else "capítulos"}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = book.nameOriginal,
                                                fontFamily = if (book.testament == Testament.OLD) {
                                                    HebrewScriptFamily
                                                } else {
                                                    GreekScriptFamily
                                                },
                                                fontSize = if (book.testament == Testament.OLD) 15.sp else 11.sp,
                                                color = accent.copy(alpha = 0.85f),
                                                maxLines = 1
                                            )
                                            if (book.chapterCount > 1) {
                                                Icon(
                                                    imageVector = if (isExpanded) {
                                                        Icons.Outlined.ExpandLess
                                                    } else {
                                                        Icons.Outlined.ExpandMore
                                                    },
                                                    contentDescription = if (isExpanded) "Recolher capítulos" else "Mostrar capítulos",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isExpanded && (book.chapterCount > 1 || supportsVerseStep),
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    val activeVerseChapter = selectedChapterPair?.takeIf { it.first == book.order }?.second
                                    if (activeVerseChapter != null && supportsVerseStep) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (book.chapterCount > 1) {
                                                    TextButton(
                                                        onClick = { selectedChapterPair = null },
                                                        modifier = Modifier
                                                            .heightIn(min = 48.dp)
                                                            .testTag("drawer_back_to_chapters_${book.order}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                            contentDescription = "Voltar aos capítulos",
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Cap. $activeVerseChapter")
                                                    }
                                                } else {
                                                    Text(
                                                        text = "Versículos",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = accent,
                                                        modifier = Modifier.padding(start = 4.dp)
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        selectedChapterPair = null
                                                        onSelectChapter(book.order, activeVerseChapter)
                                                    },
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("drawer_whole_chapter_${book.order}_$activeVerseChapter"),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text("Cap. inteiro")
                                                }
                                            }

                                            if (isLoadingDrawerVerses) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(22.dp),
                                                        strokeWidth = 2.dp,
                                                        color = accent
                                                    )
                                                }
                                            } else {
                                                FlowRow(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    drawerVerseNumbers.forEach { verseNum ->
                                                        Surface(
                                                            onClick = {
                                                                selectedChapterPair = null
                                                                onSelectVerse?.invoke(book.order, activeVerseChapter, verseNum)
                                                            },
                                                            modifier = Modifier
                                                                .size(48.dp)
                                                                .testTag("drawer_verse_${book.order}_${activeVerseChapter}_$verseNum"),
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Text(
                                                                    text = "$verseNum",
                                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                                        fontWeight = FontWeight.Medium,
                                                                        fontFeatureSettings = "tnum"
                                                                    ),
                                                                    color = MaterialTheme.colorScheme.onSurface
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            for (ch in 1..book.chapterCount) {
                                                val isCurrentChapter = isActiveBook && activePair?.second == ch
                                                val hasNotes = ch in curatedChapters
                                                Surface(
                                                    onClick = {
                                                        if (supportsVerseStep) {
                                                            selectedChapterPair = book.order to ch
                                                        } else {
                                                            onSelectChapter(book.order, ch)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("drawer_chapter_${book.order}_$ch"),
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = when {
                                                        isCurrentChapter -> accent
                                                        hasNotes -> accent.copy(alpha = 0.14f)
                                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                                    },
                                                    border = BorderStroke(
                                                        width = if (isCurrentChapter || hasNotes) 1.dp else 0.5.dp,
                                                        color = if (isCurrentChapter || hasNotes) {
                                                            accent.copy(alpha = if (isCurrentChapter) 1f else 0.5f)
                                                        } else {
                                                            MaterialTheme.colorScheme.outlineVariant
                                                        }
                                                    )
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "$ch",
                                                            style = MaterialTheme.typography.labelLarge.copy(
                                                                fontWeight = if (isCurrentChapter || hasNotes) {
                                                                    FontWeight.Bold
                                                                } else {
                                                                    FontWeight.Medium
                                                                },
                                                                fontFeatureSettings = "tnum"
                                                            ),
                                                            color = if (isCurrentChapter) {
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

                        item(key = "section_spacer_${section.name}") {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}
