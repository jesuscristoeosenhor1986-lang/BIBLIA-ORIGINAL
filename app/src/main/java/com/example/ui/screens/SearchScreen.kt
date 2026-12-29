package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BibleWordCounter
import com.example.data.model.BibleCatalog
import com.example.data.model.SearchHit
import com.example.data.model.SearchLanguageScope
import com.example.data.model.Testament
import com.example.data.model.WordCountSummary
import com.example.data.model.WordMatchMode
import com.example.ui.components.TestamentBadge
import com.example.ui.components.testamentAccentColor
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.components.TransliterationLine
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily

private data class OriginalKeyTerm(
    val script: String,
    val translit: String,
    val meaningPt: String,
    val strongCode: String
)

private val hebrewKeyTerms = listOf(
    OriginalKeyTerm("שָׁלוֹם", "shalom", "Paz", "H7965"),
    OriginalKeyTerm("חֶסֶד", "chesed", "Amor leal", "H2617"),
    OriginalKeyTerm("בְּרִית", "berit", "Aliança", "H1285"),
    OriginalKeyTerm("תּוֹרָה", "torah", "Lei / Instrução", "H8451"),
    OriginalKeyTerm("רוּחַ", "ruach", "Espírito / Sopro", "H7307"),
    OriginalKeyTerm("אֱמֶת", "emet", "Verdade / Fidelidade", "H571"),
    OriginalKeyTerm("כָּבוֹד", "kavod", "Glória", "H3519"),
    OriginalKeyTerm("קָדוֹשׁ", "qadosh", "Santo", "H6918"),
    OriginalKeyTerm("אֱלֹהִים", "elohim", "Deus", "H430"),
    OriginalKeyTerm("דָּבָר", "davar", "Palavra", "H1697"),
    OriginalKeyTerm("צְדָקָה", "tsedaqah", "Justiça", "H6666"),
    OriginalKeyTerm("לֵב", "lev", "Coração", "H3820")
)

private val greekKeyTerms = listOf(
    OriginalKeyTerm("λόγος", "logos", "Palavra", "G3056"),
    OriginalKeyTerm("ἀγάπη", "agapē", "Amor", "G26"),
    OriginalKeyTerm("χάρις", "charis", "Graça", "G5485"),
    OriginalKeyTerm("πίστις", "pistis", "Fé", "G4102"),
    OriginalKeyTerm("πνεῦμα", "pneuma", "Espírito", "G4151"),
    OriginalKeyTerm("εἰρήνη", "eirēnē", "Paz", "G1515"),
    OriginalKeyTerm("δικαιοσύνη", "dikaiosynē", "Justiça", "G1343"),
    OriginalKeyTerm("ἀλήθεια", "alētheia", "Verdade", "G225"),
    OriginalKeyTerm("κύριος", "kyrios", "Senhor", "G2962"),
    OriginalKeyTerm("βασιλεία", "basileia", "Reino", "G932"),
    OriginalKeyTerm("σωτηρία", "sōtēria", "Salvação", "G4991"),
    OriginalKeyTerm("ἐκκλησία", "ekklēsia", "Igreja", "G1577")
)

private val suggestedTerms = listOf(
    "Amor",
    "Fé",
    "Graça",
    "Paz",
    "Shalom",
    "Chesed",
    "Logos",
    "Agapē",
    "H7965",
    "G3056"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    results: List<SearchHit>,
    totalMatches: Int = results.size,
    wordCountSummary: WordCountSummary? = null,
    wordMatchMode: WordMatchMode = WordMatchMode.EXACT_WORD,
    testamentFilter: Testament? = null,
    bookFilter: Int? = null,
    languageScope: SearchLanguageScope = SearchLanguageScope.AUTO,
    isSearching: Boolean = false,
    onQueryChange: (String) -> Unit,
    onMatchModeChange: (WordMatchMode) -> Unit = {},
    onLanguageScopeChange: (SearchLanguageScope) -> Unit = {},
    onTestamentFilterChange: (Testament?) -> Unit = {},
    onBookFilterChange: (Int?) -> Unit = {},
    onOpenThematicConcordance: () -> Unit = {},
    onOpenVerse: (String, String) -> Unit
) {
    var showFullRankingSheet by remember { mutableStateOf(false) }

    val parsedStrong = remember(query) { BibleWordCounter.parseStrongQuery(query) }
    val isStrongQuery = parsedStrong != null
    val normalizedQuery = remember(query) { BibleWordCounter.normalize(query.trim()) }
    val isOriginalScriptQuery = remember(query) { BibleWordCounter.isOriginalScriptText(query.trim()) }
    val isGreekMode = languageScope == SearchLanguageScope.GREEK_NT
    val isHebrewMode = languageScope == SearchLanguageScope.HEBREW_OT
    val isGreekScript = remember(query) { BibleWordCounter.isGreekScriptText(query.trim()) }
    val isHebrewScript = remember(query) { BibleWordCounter.isHebrewScriptText(query.trim()) }
    val wholeWord = wordMatchMode == WordMatchMode.EXACT_WORD
    val filteredBookName = remember(bookFilter) { bookFilter?.let { BibleCatalog.getBook(it)?.namePt } }

    val ptHighlightBg = MaterialTheme.colorScheme.primaryContainer
    val ptHighlightFg = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = "BUSCA, CONTAGEM E CONCORDÂNCIA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Pesquisar",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input"),
                        placeholder = {
                            Text(
                                when {
                                    isHebrewMode -> "Hebraico (ex.: שָׁלוֹם, shalom, chesed ou H7965)"
                                    isGreekMode -> "Grego (ex.: λόγος, logos, agape ou G3056)"
                                    else -> "Português, hebraico, grego ou Strong (H7965/G3056)"
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Pesquisar"
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Limpar busca"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Mode & testament filter chips (horizontal scroll, >= 48dp touch target)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isStrongQuery) {
                            FilterChip(
                                selected = wordMatchMode == WordMatchMode.EXACT_WORD,
                                onClick = { onMatchModeChange(WordMatchMode.EXACT_WORD) },
                                label = { Text(WordMatchMode.EXACT_WORD.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("match_mode_exact")
                            )
                            FilterChip(
                                selected = wordMatchMode == WordMatchMode.CONTAINS,
                                onClick = { onMatchModeChange(WordMatchMode.CONTAINS) },
                                label = { Text(WordMatchMode.CONTAINS.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("match_mode_contains")
                            )
                        }

                        if (!isStrongQuery) {
                            FilterChip(
                                selected = isHebrewMode,
                                onClick = {
                                    onLanguageScopeChange(
                                        if (isHebrewMode) SearchLanguageScope.AUTO else SearchLanguageScope.HEBREW_OT
                                    )
                                },
                                label = { Text("Hebraico (AT)") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("search_filter_hebrew")
                            )
                            FilterChip(
                                selected = isGreekMode,
                                onClick = {
                                    onLanguageScopeChange(
                                        if (isGreekMode) SearchLanguageScope.AUTO else SearchLanguageScope.GREEK_NT
                                    )
                                },
                                label = { Text("Grego (NT)") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("search_filter_greek")
                            )
                            if (!isGreekMode && !isHebrewMode) {
                                FilterChip(
                                    selected = testamentFilter == null,
                                    onClick = { onTestamentFilterChange(null) },
                                    label = { Text("Toda a Bíblia") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("search_filter_all")
                                )
                                FilterChip(
                                    selected = testamentFilter == Testament.OLD,
                                    onClick = { onTestamentFilterChange(Testament.OLD) },
                                    label = { Text("AT") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("search_filter_ot")
                                )
                                FilterChip(
                                    selected = testamentFilter == Testament.NEW,
                                    onClick = { onTestamentFilterChange(Testament.NEW) },
                                    label = { Text("NT") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("search_filter_nt")
                                )
                                FilterChip(
                                    selected = testamentFilter == Testament.APOCRYPHA,
                                    onClick = { onTestamentFilterChange(Testament.APOCRYPHA) },
                                    label = { Text("Apócrifos") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("search_filter_apocrypha")
                                )
                            }
                        } else {
                            val strongTestamentLabel = if (parsedStrong?.first == true) {
                                "Strong Hebraico · AT"
                            } else {
                                "Strong Grego · NT"
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .testTag("search_strong_scope_chip")
                            ) {
                                Text(
                                    text = strongTestamentLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        if (filteredBookName != null && bookFilter != null) {
                            InputChip(
                                selected = true,
                                onClick = { onBookFilterChange(null) },
                                label = { Text("Livro: $filteredBookName") },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remover filtro de livro",
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("clear_book_filter_chip")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    AssistChip(
                        onClick = onOpenThematicConcordance,
                        label = { Text("Concordância Temática & Paralelos") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AccountTree,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_open_thematic_concordance")
                    )
                }
            }

            if (query.isBlank()) {
                if (isHebrewMode) {
                    item(key = "hebrew_suggestions") {
                        OriginalKeyTermsSection(
                            title = "Palavras hebraicas chave (Antigo Testamento)",
                            subtitle = "Toque em um termo para pesquisar todas as formas (com prefixos e sufixos) nos 39 livros do Antigo Testamento via código Strong.",
                            terms = hebrewKeyTerms,
                            isHebrew = true,
                            onSelectTerm = { term -> onQueryChange(term.strongCode) }
                        )
                    }
                }
                if (isGreekMode) {
                    item(key = "greek_suggestions") {
                        OriginalKeyTermsSection(
                            title = "Palavras gregas chave (Novo Testamento)",
                            subtitle = "Toque em um termo para pesquisar todas as flexões dessa palavra nos 27 livros do Novo Testamento via código Strong.",
                            terms = greekKeyTerms,
                            isHebrew = false,
                            onSelectTerm = { term -> onQueryChange(term.strongCode) }
                        )
                    }
                }
                item(key = "suggestions") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = "Termos-chave para contar e explorar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Digite qualquer palavra em português, termo original (hebraico ou grego) ou código Strong para ver o total de ocorrências, divisão AT/NT e ranking por livro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            suggestedTerms.forEach { term ->
                                AssistChip(
                                    onClick = { onQueryChange(term) },
                                    label = { Text(term) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("suggestion_$term")
                                )
                            }
                        }
                    }
                }
                if (!isHebrewMode) {
                    item(key = "hebrew_suggestions") {
                        Spacer(modifier = Modifier.height(8.dp))
                        OriginalKeyTermsSection(
                            title = "Palavras hebraicas chave (Antigo Testamento)",
                            subtitle = "Toque em um termo para pesquisar todas as formas (com prefixos e sufixos) nos 39 livros do Antigo Testamento via código Strong.",
                            terms = hebrewKeyTerms,
                            isHebrew = true,
                            onSelectTerm = { term -> onQueryChange(term.strongCode) }
                        )
                    }
                }
                if (!isGreekMode) {
                    item(key = "greek_suggestions") {
                        Spacer(modifier = Modifier.height(8.dp))
                        OriginalKeyTermsSection(
                            title = "Palavras gregas chave (Novo Testamento)",
                            subtitle = "Toque em um termo para pesquisar todas as flexões dessa palavra nos 27 livros do Novo Testamento via código Strong.",
                            terms = greekKeyTerms,
                            isHebrew = false,
                            onSelectTerm = { term -> onQueryChange(term.strongCode) }
                        )
                    }
                }
            } else if (isSearching) {
                item(key = "loading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            text = when {
                                isHebrewMode || isHebrewScript -> "Pesquisando palavras hebraicas nos 39 livros do AT..."
                                isGreekMode || isGreekScript -> "Pesquisando palavras gregas nos 27 livros do NT..."
                                else -> "Contando ocorrências em toda a Bíblia..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (results.isEmpty()) {
                item(key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Nenhum resultado encontrado",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when {
                                isHebrewMode || isHebrewScript ->
                                    "Não encontramos “${query.trim()}” nos 39 livros do Antigo Testamento. Tente em hebraico (ex.: שָׁלוֹם, חֶסֶד), transliteração (ex.: shalom, chesed, torah) ou código Strong (ex.: H7965)."
                                isGreekMode || isGreekScript ->
                                    "Não encontramos “${query.trim()}” nos 27 livros do Novo Testamento. Tente em grego (ex.: λόγος, ἀγάπη), transliteração (ex.: logos, agape, charis) ou código Strong (ex.: G3056)."
                                wordMatchMode == WordMatchMode.EXACT_WORD && !isStrongQuery ->
                                    "Não encontramos a palavra exata “${query.trim()}”. Tente incluir trechos para achar palavras derivadas ou com prefixos (ex.: amor/amores ou shalom/beshalom)."
                                else ->
                                    "Tente buscar por outra palavra em português, hebraico (ex.: שָׁלוֹם, shalom), grego (ex.: λόγος, logos) ou código Strong (ex.: H7965, G3056)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (wordMatchMode == WordMatchMode.EXACT_WORD && !isStrongQuery) {
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = { onMatchModeChange(WordMatchMode.CONTAINS) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("try_contains_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Tentar incluindo trechos")
                            }
                        }
                    }
                }
            } else {
                if (wordCountSummary != null) {
                    item(key = "summary_card") {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            WordCountSummaryCard(
                                summary = wordCountSummary,
                                selectedBookFilter = bookFilter,
                                onSelectBook = { bookOrder -> onBookFilterChange(bookOrder) },
                                onOpenFullRanking = { showFullRankingSheet = true }
                            )
                        }
                    }
                }

                item(key = "count") {
                    val filterNote = buildString {
                        if (filteredBookName != null) append(" em $filteredBookName")
                        else if (testamentFilter == Testament.OLD) append(" no AT")
                        else if (testamentFilter == Testament.NEW) append(" no NT")
                        else if (testamentFilter == Testament.APOCRYPHA) append(" nos Apócrifos")
                    }
                    val countLabel = if (totalMatches > results.size) {
                        "${formatNumberPt(totalMatches)} versículos$filterNote (exibindo os ${results.size} primeiros)"
                    } else {
                        "${formatNumberPt(totalMatches)} ${if (totalMatches == 1) "versículo" else "versículos"}$filterNote"
                    }
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(items = results, key = { it.verse.id }) { hit ->
                    val accent = testamentAccentColor(hit.passage.testament)
                    val isOriginalOrStrongHit = isOriginalScriptQuery ||
                        isStrongQuery ||
                        hit.matchReason.startsWith("Hebraico") ||
                        hit.matchReason.startsWith("Grego") ||
                        hit.matchReason.startsWith("Strong")
                    val highlightedOriginal = remember(
                        hit.verse.originalText,
                        hit.highlightedOriginalTerms,
                        normalizedQuery,
                        isOriginalScriptQuery,
                        wholeWord,
                        accent
                    ) {
                        buildHighlightedOriginalText(
                            originalText = hit.verse.originalText,
                            highlightedTerms = hit.highlightedOriginalTerms,
                            normalizedQuery = if (isOriginalScriptQuery) normalizedQuery else "",
                            wholeWord = wholeWord,
                            highlightBg = accent.copy(alpha = 0.22f),
                            highlightFg = accent
                        )
                    }
                    val highlightedPt = remember(
                        hit.verse.ptBrText,
                        normalizedQuery,
                        isOriginalOrStrongHit,
                        wholeWord,
                        ptHighlightBg,
                        ptHighlightFg
                    ) {
                        if (!isOriginalOrStrongHit && normalizedQuery.isNotEmpty()) {
                            buildHighlightedText(
                                text = hit.verse.ptBrText,
                                normalizedQuery = normalizedQuery,
                                wholeWord = wholeWord,
                                highlightBg = ptHighlightBg,
                                highlightFg = ptHighlightFg
                            )
                        } else {
                            AnnotatedString(hit.verse.ptBrText)
                        }
                    }

                    Surface(
                        onClick = { onOpenVerse(hit.passage.id, hit.verse.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_result_${hit.verse.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    TestamentBadge(testament = hit.passage.testament, compact = true)
                                    Text(
                                        text = "${hit.passage.bookNamePt} ${hit.passage.chapter}:${hit.verse.number}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (hit.matchCount > 1) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.testTag("match_count_badge_${hit.verse.id}")
                                        ) {
                                            Text(
                                                text = "${hit.matchCount}×",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = hit.matchReason,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (hit.passage.testament == Testament.OLD) {
                                    LayoutDirection.Rtl
                                } else {
                                    LayoutDirection.Ltr
                                }
                            ) {
                                Text(
                                    text = highlightedOriginal,
                                    fontFamily = if (hit.passage.testament == Testament.OLD) {
                                        HebrewScriptFamily
                                    } else {
                                        GreekScriptFamily
                                    },
                                    fontSize = if (hit.passage.testament == Testament.OLD) 19.sp else 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (hit.verse.transliteration.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                TransliterationLine(
                                    text = hit.verse.transliteration,
                                    color = accent,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = highlightedPt,
                                fontFamily = EditorialSerifFamily,
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullRankingSheet && wordCountSummary != null) {
        BookRankingBottomSheet(
            summary = wordCountSummary,
            selectedBookFilter = bookFilter,
            onSelectBook = { bookOrder -> onBookFilterChange(bookOrder) },
            onDismiss = { showFullRankingSheet = false }
        )
    }
}

private fun buildHighlightedText(
    text: String,
    normalizedQuery: String,
    wholeWord: Boolean,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString {
    val ranges = BibleWordCounter.findRanges(text, normalizedQuery, wholeWord)
    if (ranges.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        ranges.forEach { range ->
            addStyle(
                style = SpanStyle(
                    background = highlightBg,
                    color = highlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = range.start,
                end = range.endExclusive
            )
        }
    }
}

private fun buildHighlightedOriginalText(
    originalText: String,
    highlightedTerms: Set<String>,
    normalizedQuery: String,
    wholeWord: Boolean,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString {
    if (highlightedTerms.isNotEmpty()) {
        val style = SpanStyle(
            background = highlightBg,
            color = highlightFg,
            fontWeight = FontWeight.Bold
        )
        return buildAnnotatedString {
            append(originalText)
            highlightedTerms.forEach { term ->
                val cleanTerm = term.trim()
                if (cleanTerm.isEmpty()) return@forEach
                var searchFrom = 0
                while (searchFrom < originalText.length) {
                    val idx = originalText.indexOf(cleanTerm, startIndex = searchFrom)
                    if (idx < 0) break
                    addStyle(style, idx, (idx + cleanTerm.length).coerceAtMost(originalText.length))
                    searchFrom = idx + cleanTerm.length
                }
            }
        }
    }
    if (normalizedQuery.isNotEmpty()) {
        return buildHighlightedText(
            text = originalText,
            normalizedQuery = normalizedQuery,
            wholeWord = wholeWord,
            highlightBg = highlightBg,
            highlightFg = highlightFg
        )
    }
    return AnnotatedString(originalText)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OriginalKeyTermsSection(
    title: String,
    subtitle: String,
    terms: List<OriginalKeyTerm>,
    isHebrew: Boolean,
    onSelectTerm: (OriginalKeyTerm) -> Unit
) {
    val scriptFamily = if (isHebrew) HebrewScriptFamily else GreekScriptFamily
    val tagPrefix = if (isHebrew) "hebrew_suggestion_" else "greek_suggestion_"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            terms.forEach { term ->
                Surface(
                    onClick = { onSelectTerm(term) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("$tagPrefix${term.strongCode}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isHebrew) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = term.script,
                                    fontFamily = scriptFamily,
                                    fontSize = if (isHebrew) 17.sp else 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "· ${term.translit}",
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = "${term.meaningPt} · ${term.strongCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}


