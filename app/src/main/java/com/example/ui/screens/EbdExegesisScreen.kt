package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.corpus.EbdZechariah2027Catalog
import com.example.data.model.EbdExegeticalLesson
import com.example.data.model.HebrewKeyTerm
import com.example.data.remote.EbdSourceUpdater
import com.example.ui.components.TransliterationLine
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.HebrewScriptFamily

private enum class EbdDetailViewMode(val label: String) {
    ALL("Completa"),
    TEXT_EXEGESIS("Texto + Exegese"),
    LENSES("Lentes"),
    PRACTICAL("Aula Prática")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EbdExegesisScreen(
    fullTextState: EbdLessonFullTextState,
    sourceState: EbdSourceUiState,
    onLoadLessonFullText: (EbdExegeticalLesson) -> Unit,
    onRefreshSource: (String) -> Unit,
    onResetSource: () -> Unit,
    onOpenBibleVerse: (bookOrder: Int, chapter: Int, verse: Int) -> Unit,
    onOpenZechariahVerse: (chapter: Int, verse: Int) -> Unit,
    onAnalyzeLessonInAiStudy: (String) -> Unit,
    onOpenTheologicalSchools: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedLesson by remember { mutableStateOf<EbdExegeticalLesson?>(null) }
    var showSourceDialog by remember { mutableStateOf(false) }

    val openSafeExternalUrl: (String) -> Unit = { rawUrl ->
        if (EbdSourceUpdater.isSafeHttpsUrlSyntax(rawUrl)) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim()))
                context.startActivity(intent)
            } catch (_: Exception) {
                // Ignore if no browser activity is installed.
            }
        }
    }

    if (showSourceDialog) {
        EbdSourceUpdaterDialog(
            state = sourceState,
            onRefreshSource = onRefreshSource,
            onResetDefault = onResetSource,
            onOpenExternalUrl = openSafeExternalUrl,
            onDismiss = { showSourceDialog = false }
        )
    }

    val lesson = selectedLesson
    if (lesson != null) {
        val liveLessonLink = remember(sourceState.discoveredLessons, lesson.number) {
            sourceState.discoveredLessons.firstOrNull {
                it.badge.equals("Lição ${lesson.number}", ignoreCase = true)
            }
        }
        EbdLessonDetailScreen(
            lesson = lesson,
            fullTextState = fullTextState,
            liveLessonLink = liveLessonLink,
            onLoadLessonFullText = onLoadLessonFullText,
            onOpenSourceDialog = { showSourceDialog = true },
            onOpenExternalUrl = openSafeExternalUrl,
            onOpenBibleVerse = onOpenBibleVerse,
            onOpenZechariahVerse = onOpenZechariahVerse,
            onAnalyzeLessonInAiStudy = onAnalyzeLessonInAiStudy,
            onOpenTheologicalSchools = onOpenTheologicalSchools,
            onNavigateLesson = { nextNumber ->
                selectedLesson = EbdZechariah2027Catalog.getLesson(nextNumber)
            },
            onBack = { selectedLesson = null }
        )
        return
    }

    BackHandler(onBack = onBack)

    val metadata = EbdZechariah2027Catalog.metadata
    val allLessons = EbdZechariah2027Catalog.allLessons
    var searchQuery by remember { mutableStateOf("") }
    var selectedBlock by remember { mutableStateOf(0) } // 0 = Todas, 1 = Caps 1-6, 2 = Caps 7-8, 3 = Caps 9-14
    var showProlegomena by remember { mutableStateOf(false) }

    val filteredLessons = remember(searchQuery, selectedBlock) {
        val q = searchQuery.trim().lowercase()
        allLessons.filter { item ->
            val matchesBlock = when (selectedBlock) {
                1 -> item.number in 1..9
                2 -> item.number in 10..11
                3 -> item.number in 12..13
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.readingRef.lowercase().contains(q) ||
                item.goldenText.lowercase().contains(q) ||
                item.synthesisText.lowercase().contains(q) ||
                item.magazineTopics.any {
                    it.title.lowercase().contains(q) || it.summaryAndApplication.lowercase().contains(q)
                } ||
                item.classroomCaseStudy.lowercase().contains(q) ||
                item.weeklyChallenge.lowercase().contains(q) ||
                item.keyTerms.any {
                    it.translit.lowercase().contains(q) ||
                        it.strong.lowercase().contains(q) ||
                        it.analysis.lowercase().contains(q)
                }
            matchesBlock && matchesQuery
        }
    }

    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    titleContentColor = colorScheme.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = "Exegese Doutoral · EBD",
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "${metadata.quarterLabel} · ${metadata.biblicalBookPt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ebd_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSourceDialog = true },
                        modifier = Modifier.testTag("ebd_source_update_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = "Atualizar link da fonte e próximos semestres"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "hero_cover") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ebd_zacarias_2027),
                                contentDescription = "Capa da Revista Lições Bíblicas Adultos 1º Trimestre 2027 — Zacarias",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0x55121820),
                                                Color(0xCC121820),
                                                Color(0xF2121820)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${metadata.publisher} · ${metadata.quarterLabel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFFF6EFE2),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = metadata.title,
                                    fontFamily = EditorialSerifFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 21.sp,
                                    lineHeight = 26.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "${metadata.subtitle} · Comentários: ${metadata.commentator}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE7DFD0)
                                )
                            }
                        }
                    }
                }

                item(key = "source_updater_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.75.dp, colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Sync,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Fonte Direta & Próximos Semestres",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (sourceState.lastCheckedAt > 0L) {
                                                "Verificado em ${formatEbdTimestamp(sourceState.lastCheckedAt)} · ${sourceState.discoveredQuarterlies.size} período(s) detectado(s)"
                                            } else {
                                                sourceState.activeUrl
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showSourceDialog = true },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ebd_source_card_button")
                                ) {
                                    Text("Atualizar")
                                }
                            }
                            if (!sourceState.statusMessage.isNullOrBlank()) {
                                Text(
                                    text = sourceState.statusMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item(key = "prolegomena_card") {
                    Surface(
                        onClick = { showProlegomena = !showProlegomena },
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ebd_prolegomena_toggle")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.School,
                                        contentDescription = null,
                                        tint = colorScheme.primary
                                    )
                                    Column {
                                        Text(
                                            text = metadata.prolegomenaTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colorScheme.onSurface
                                        )
                                        Text(
                                            text = "13 lições · Aula Prática (50 min) · Exegese · Hebraico · Escolas",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (showProlegomena) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = if (showProlegomena) "Recolher" else "Expandir",
                                    tint = colorScheme.onSurfaceVariant
                                )
                            }
                            AnimatedVisibility(visible = showProlegomena) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    metadata.prolegomenaSummary.forEach { (heading, body) ->
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = heading,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colorScheme.primary
                                            )
                                            Text(
                                                text = body,
                                                style = MaterialTheme.typography.bodySmall,
                                                lineHeight = 19.sp,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "search_and_blocks") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar lição, termo hebraico ou Strong (ex: H7725)…") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Limpar busca")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ebd_search_input")
                        )

                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val blocks = listOf(
                                0 to "Todas (13)",
                                1 to "Visões (1–9)",
                                2 to "Jejuns (10–11)",
                                3 to "Oráculos (12–13)"
                            )
                            blocks.forEach { (id, label) ->
                                FilterChip(
                                    selected = selectedBlock == id,
                                    onClick = { selectedBlock = id },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ebd_filter_$id"),
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }

                if (filteredLessons.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Nenhuma lição encontrada para “$searchQuery”.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredLessons, key = { it.number }) { item ->
                        EbdLessonSummaryCard(
                            lesson = item,
                            onClick = { selectedLesson = item }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EbdLessonSummaryCard(
    lesson: EbdExegeticalLesson,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val firstTerm = lesson.keyTerms.firstOrNull()

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ebd_lesson_card_${lesson.number}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = lesson.number.toString().padStart(2, '0'),
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colorScheme.onPrimaryContainer
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${lesson.dateLabel} · ${lesson.readingRef}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lesson.title,
                        fontFamily = EditorialSerifFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        color = colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Abrir exegese",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = "Verdade Prática: ${lesson.synthesisText}",
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariant
            )

            if (lesson.practicalClassSteps.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "Aula prática · 50 min",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${lesson.magazineTopics.size} tópicos · Estudo de caso",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (firstTerm != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = firstTerm.translit,
                                style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                                color = colorScheme.primary
                            )
                            Text(
                                text = "${firstTerm.strong} · ${firstTerm.morphology}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = firstTerm.hebrew,
                                fontFamily = HebrewScriptFamily,
                                fontSize = 18.sp,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EbdLessonDetailScreen(
    lesson: EbdExegeticalLesson,
    fullTextState: EbdLessonFullTextState,
    liveLessonLink: com.example.data.model.EbdDiscoveredLink?,
    onLoadLessonFullText: (EbdExegeticalLesson) -> Unit,
    onOpenSourceDialog: () -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    onOpenBibleVerse: (bookOrder: Int, chapter: Int, verse: Int) -> Unit,
    onOpenZechariahVerse: (chapter: Int, verse: Int) -> Unit,
    onAnalyzeLessonInAiStudy: (String) -> Unit,
    onOpenTheologicalSchools: (String) -> Unit,
    onNavigateLesson: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colorScheme = MaterialTheme.colorScheme
    var viewMode by remember(lesson.number) { mutableStateOf(EbdDetailViewMode.ALL) }
    var readingModeIndex by remember(lesson.number) { mutableStateOf(0) }

    LaunchedEffect(lesson.number) {
        onLoadLessonFullText(lesson)
    }

    val showFullTextAndExegesis =
        viewMode == EbdDetailViewMode.ALL || viewMode == EbdDetailViewMode.TEXT_EXEGESIS
    val showLenses =
        viewMode == EbdDetailViewMode.ALL || viewMode == EbdDetailViewMode.LENSES
    val showPractical =
        viewMode == EbdDetailViewMode.ALL || viewMode == EbdDetailViewMode.PRACTICAL
    val showDoctoral =
        viewMode == EbdDetailViewMode.ALL || viewMode == EbdDetailViewMode.TEXT_EXEGESIS

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    titleContentColor = colorScheme.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = "Lição ${lesson.number} · ${lesson.readingRef}",
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = lesson.dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ebd_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar para lista de lições"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenSourceDialog,
                        modifier = Modifier.testTag("ebd_detail_source_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = "Atualizar link da fonte"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "title_block") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(0.75.dp, colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = lesson.title,
                                fontFamily = EditorialSerifFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                color = colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = lesson.goldenTextLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colorScheme.primary
                            )
                            Text(
                                text = lesson.goldenText,
                                fontFamily = EditorialSerifFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 15.5.sp,
                                lineHeight = 23.sp,
                                color = colorScheme.onPrimaryContainer
                            )
                            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Text(
                                text = "${lesson.synthesisLabel}: ${lesson.synthesisText}",
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp,
                                color = colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                item(key = "verse_links") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Abrir texto bíblico no Interlinear (Hebraico + Strong)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            lesson.verseLinks.forEach { link ->
                                AssistChip(
                                    onClick = { onOpenZechariahVerse(link.chapter, link.verse) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ebd_open_verse_${link.chapter}_${link.verse}"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(link.label) }
                                )
                            }
                        }
                    }
                }

                if (liveLessonLink != null) {
                    item(key = "live_source_banner") {
                        EbdLiveSourceLessonBanner(
                            lessonNumber = lesson.number,
                            url = liveLessonLink.url,
                            title = liveLessonLink.title,
                            onOpenUrl = onOpenExternalUrl
                        )
                    }
                }

                item(key = "detail_view_mode") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EbdDetailViewMode.entries.forEach { mode ->
                            FilterChip(
                                selected = viewMode == mode,
                                onClick = { viewMode = mode },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ebd_mode_${mode.name.lowercase()}"),
                                label = { Text(mode.label) }
                            )
                        }
                    }
                }

                if (showFullTextAndExegesis) {
                    if (lesson.goldenTextGrammarNote.isNotBlank()) {
                        item(key = "golden_text_grammar") {
                            EbdGoldenTextGrammarCard(
                                languageLabel = lesson.goldenTextLanguage.ifBlank { "Hebraico / Grego" },
                                goldenVerse = fullTextState.goldenVerse,
                                isLoading = fullTextState.isLoading,
                                grammarNote = lesson.goldenTextGrammarNote,
                                onOpenInReader = onOpenBibleVerse
                            )
                        }
                    }

                    item(key = "full_biblical_header") {
                        val modeLabel = when (readingModeIndex) {
                            1 -> "Interlinear palavra a palavra"
                            2 -> "Português completo"
                            else -> "Original + Transliteração + PT"
                        }
                        EbdFullBiblicalTextHeaderCard(
                            readingRef = lesson.readingRef,
                            state = fullTextState,
                            displayModeLabel = modeLabel,
                            selectedModeIndex = readingModeIndex,
                            onSelectMode = { readingModeIndex = it }
                        )
                    }

                    items(
                        items = fullTextState.readingVerses,
                        key = { "fv_${lesson.number}_${it.bookOrder}_${it.chapter}_${it.verse.number}" }
                    ) { loadedVerse ->
                        EbdFullVerseCard(
                            item = loadedVerse,
                            modeIndex = readingModeIndex,
                            onOpenInReader = onOpenBibleVerse
                        )
                    }
                }

                if (showLenses) {
                    if (lesson.theologicalLenses.isNotEmpty()) {
                        item(key = "theological_lenses") {
                            EbdLensesSectionCard(
                                title = "Lentes Teológicas (${lesson.theologicalLenses.size} tradições)",
                                subtitle = "Leituras comparadas sem resumo sobre esta lição",
                                isEschatological = false,
                                lenses = lesson.theologicalLenses
                            )
                        }
                    }
                    if (lesson.eschatologicalLenses.isNotEmpty()) {
                        item(key = "eschatological_lenses") {
                            EbdLensesSectionCard(
                                title = "Lentes Escatológicas (${lesson.eschatologicalLenses.size} escolas)",
                                subtitle = "Comparativo Dispensacionalista, Histórico, Amilenista e Pós-Milenista",
                                isEschatological = true,
                                lenses = lesson.eschatologicalLenses
                            )
                        }
                    }
                }

                if (showPractical) {
                    if (lesson.lessonObjectives.isNotEmpty()) {
                        item(key = "lesson_objectives") {
                            EbdObjectivesCard(objectives = lesson.lessonObjectives)
                        }
                    }

                    if (lesson.magazineTopics.isNotEmpty()) {
                        item(key = "magazine_topics") {
                            EbdLessonTopicsCard(
                                topics = lesson.magazineTopics,
                                sourceNote = lesson.topicsSourceNote
                            )
                        }
                    }

                    if (lesson.practicalClassSteps.isNotEmpty()) {
                        item(key = "practical_plan") {
                            EbdPracticalPlanCard(steps = lesson.practicalClassSteps)
                        }
                    }

                    if (lesson.classroomCaseStudy.isNotBlank()) {
                        item(key = "case_study") {
                            EbdCaseStudyCard(caseStudy = lesson.classroomCaseStudy)
                        }
                    }

                    if (lesson.weeklyChallenge.isNotBlank()) {
                        item(key = "weekly_challenge") {
                            EbdWeeklyChallengeCard(challenge = lesson.weeklyChallenge)
                        }
                    }
                }

                if (lesson.theologicalSchoolsNote.isNotBlank()) {
                    item(key = "theological_schools") {
                        EbdTheologicalSchoolsCard(
                            lessonNumber = lesson.number,
                            note = lesson.theologicalSchoolsNote,
                            onAnalyzeWithAi = {
                                onAnalyzeLessonInAiStudy(lesson.buildTheologicalSchoolsAiPrompt())
                            },
                            onOpenCatalog = {
                                onOpenTheologicalSchools(lesson.readingRef)
                            }
                        )
                    }
                }

                if (showDoctoral) {
                    item(key = "doctoral_divider") {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "APARATO EXEGÉTICO DOUTORAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colorScheme.primary
                            )
                            Text(
                                text = "Contexto histórico, crítica textual (TM × LXX × 4QXII), sintaxe hebraica e teologia canônica",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item(key = "historical") {
                        ExegeticalSectionCard(
                            icon = Icons.Outlined.HistoryEdu,
                            label = "1. Contexto Histórico-Cronológico",
                            body = lesson.dateAndHistoricalContext
                        )
                    }

                    item(key = "structure") {
                        ExegeticalSectionCard(
                            icon = Icons.AutoMirrored.Outlined.MenuBook,
                            label = "2. Estrutura Literária e Gênero",
                            body = lesson.literaryStructureAndGenre
                        )
                    }

                    item(key = "textual_criticism") {
                        ExegeticalSectionCard(
                            icon = Icons.Outlined.Translate,
                            label = "3. Crítica Textual (TM / WLC × LXX × 4QXII)",
                            body = lesson.textualCriticismAndLxx
                        )
                    }

                    item(key = "grammar") {
                        ExegeticalSectionCard(
                            icon = Icons.Outlined.School,
                            label = "4. Exegese Gramatical-Sintática",
                            body = lesson.grammaticalExegesis
                        )
                    }

                    item(key = "lexicon_header") {
                        Text(
                            text = "5. Léxico Hebraico Essencial",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(lesson.keyTerms, key = { "${lesson.number}_${it.strong}_${it.translit}" }) { term ->
                        HebrewTermExegesisCard(term = term)
                    }

                    item(key = "theology") {
                        ExegeticalSectionCard(
                            icon = Icons.Outlined.School,
                            label = "6. Teologia Bíblica e Cristologia Messiânica",
                            body = lesson.canonicalAndMessianicTheology
                        )
                    }

                    item(key = "pastoral") {
                        ExegeticalSectionCard(
                            icon = Icons.Outlined.QuestionAnswer,
                            label = "7. Aplicação Pastoral e Didática (EBD)",
                            body = lesson.pastoralAndDidacticApplication
                        )
                    }

                    item(key = "questions") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "8. Questões de Seminário e Debate",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colorScheme.primary
                                )
                                lesson.seminarQuestions.forEachIndexed { idx, q ->
                                    Text(
                                        text = "${idx + 1}. $q",
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 21.sp,
                                        color = colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    item(key = "bibliography") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.5.dp, colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ÂNCORAS BIBLIOGRÁFICAS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 0.8.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                                lesson.bibliographicAnchors.forEach { ref ->
                                    Text(
                                        text = "• $ref",
                                        style = MaterialTheme.typography.bodySmall,
                                        lineHeight = 18.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "prev_next_lessons") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (lesson.number > 1) {
                            Surface(
                                onClick = { onNavigateLesson(lesson.number - 1) },
                                shape = RoundedCornerShape(14.dp),
                                color = colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ebd_prev_lesson_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("Lição ${lesson.number - 1}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (lesson.number < EbdZechariah2027Catalog.allLessons.size) {
                            Surface(
                                onClick = { onNavigateLesson(lesson.number + 1) },
                                shape = RoundedCornerShape(14.dp),
                                color = colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("ebd_next_lesson_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "Lição ${lesson.number + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExegeticalSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    body: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.primary
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HebrewTermExegesisCard(term: HebrewKeyTerm) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${term.strong} · ${term.morphology}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = term.hebrew,
                        fontFamily = HebrewScriptFamily,
                        fontSize = 22.sp,
                        color = colorScheme.onSurface
                    )
                }
            }
            TransliterationLine(
                text = term.translit,
                color = colorScheme.primary,
                fontSize = 15.sp,
                lineHeight = 20.sp
            )
            Text(
                text = term.analysis,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}
