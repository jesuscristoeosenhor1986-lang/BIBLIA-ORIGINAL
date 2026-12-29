package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.corpus.TranslationCatalog
import com.example.data.model.ReferenceCatalogEntry
import com.example.data.model.RemoteTranslationSummary
import com.example.data.model.TranslationMetadata
import com.example.ui.RemoteCatalogUiState
import com.example.ui.theme.EditorialSerifFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TranslationsHubScreen(
    activeTranslationId: String,
    comparisonIds: Set<String>,
    ptVerseCounts: Map<String, Int>,
    cachedRemoteCounts: Map<String, Int>,
    previews: Map<String, String>,
    remoteCatalogState: RemoteCatalogUiState,
    onSetActiveTranslation: (String) -> Unit,
    onToggleComparison: (String) -> Unit,
    onFetchWorldPreview: (String) -> Unit,
    onRefreshRemoteCatalog: () -> Unit,
    onOpenSampleReader: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var worldQuery by remember { mutableStateOf("") }
    var worldLanguageFilter by remember { mutableStateOf<String?>(null) }
    var catalogFilter by remember { mutableStateOf("all") }

    val tabTitles = listOf(
        "PT-BR Offline (${TranslationCatalog.bundledPortuguese.size})",
        "Mundiais",
        "Catálogo"
    )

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
                        modifier = Modifier.testTag("translations_hub_back")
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
                            text = "Traduções e Versões",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "6 PT-BR offline · 1.500+ versões abertas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefreshRemoteCatalog,
                        modifier = Modifier.testTag("translations_hub_refresh")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Atualizar catálogo online"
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabTitles.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.testTag("translations_tab_$idx"),
                            text = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> BundledPortugueseTab(
                        activeTranslationId = activeTranslationId,
                        comparisonIds = comparisonIds,
                        ptVerseCounts = ptVerseCounts,
                        previews = previews,
                        onSetActive = {
                            onSetActiveTranslation(it)
                            onOpenSampleReader()
                        },
                        onToggleComparison = onToggleComparison
                    )

                    1 -> WorldTranslationsTab(
                        activeTranslationId = activeTranslationId,
                        comparisonIds = comparisonIds,
                        cachedRemoteCounts = cachedRemoteCounts,
                        previews = previews,
                        remoteCatalogState = remoteCatalogState,
                        query = worldQuery,
                        languageFilter = worldLanguageFilter,
                        onQueryChange = { worldQuery = it },
                        onLanguageFilterChange = { worldLanguageFilter = it },
                        onSetActive = {
                            onSetActiveTranslation(it)
                            onOpenSampleReader()
                        },
                        onToggleComparison = onToggleComparison,
                        onFetchPreview = onFetchWorldPreview,
                        onRetryCatalog = onRefreshRemoteCatalog
                    )

                    else -> ReferenceCatalogTab(
                        activeTranslationId = activeTranslationId,
                        filter = catalogFilter,
                        onFilterChange = { catalogFilter = it },
                        onUseOpenAlternative = { id ->
                            onSetActiveTranslation(id)
                            onOpenSampleReader()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BundledPortugueseTab(
    activeTranslationId: String,
    comparisonIds: Set<String>,
    ptVerseCounts: Map<String, Int>,
    previews: Map<String, String>,
    onSetActive: (String) -> Unit,
    onToggleComparison: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "intro") {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OfflinePin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Todas as 6 traduções abertas em português abaixo estão instaladas 100% offline no aplicativo. Alterne a versão principal ou marque quais aparecem na comparação por versículo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        items(TranslationCatalog.bundledPortuguese, key = { it.id }) { meta ->
            val verseCount = ptVerseCounts[meta.id] ?: 0
            TranslationMetadataCard(
                meta = meta,
                isActive = meta.id == activeTranslationId,
                isInComparison = meta.id in comparisonIds,
                badgeExtra = if (verseCount > 0) "${"%,d".format(verseCount).replace(',', '.')} vv." else "Offline",
                previewText = previews[meta.id],
                previewLabel = "João 3:16",
                onSetActive = { onSetActive(meta.id) },
                onToggleComparison = { onToggleComparison(meta.id) },
                onRequestPreview = null
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorldTranslationsTab(
    activeTranslationId: String,
    comparisonIds: Set<String>,
    cachedRemoteCounts: Map<String, Int>,
    previews: Map<String, String>,
    remoteCatalogState: RemoteCatalogUiState,
    query: String,
    languageFilter: String?,
    onQueryChange: (String) -> Unit,
    onLanguageFilterChange: (String?) -> Unit,
    onSetActive: (String) -> Unit,
    onToggleComparison: (String) -> Unit,
    onFetchPreview: (String) -> Unit,
    onRetryCatalog: () -> Unit
) {
    val languageOptions = listOf(
        null to "Todos",
        "lat" to "Latim",
        "eng" to "Inglês",
        "spa" to "Espanhol",
        "fra" to "Francês",
        "deu" to "Alemão",
        "ita" to "Italiano",
        "grc" to "Grego",
        "heb" to "Hebraico"
    )

    val filteredFeatured = remember(query, languageFilter) {
        TranslationCatalog.featuredWorldTranslations.filter { meta ->
            val matchLang = languageFilter == null || meta.languageCode == languageFilter
            val q = query.trim()
            val matchQuery = q.isEmpty() ||
                meta.name.contains(q, ignoreCase = true) ||
                meta.shortCode.contains(q, ignoreCase = true) ||
                meta.languageLabel.contains(q, ignoreCase = true)
            matchLang && matchQuery
        }
    }

    val remoteList: List<RemoteTranslationSummary> = remember(remoteCatalogState, query, languageFilter) {
        if (remoteCatalogState !is RemoteCatalogUiState.Success) emptyList()
        else {
            val featuredIds = TranslationCatalog.allKnownTranslations.map { it.id }.toSet()
            val q = query.trim()
            remoteCatalogState.translations.filter { t ->
                t.id !in featuredIds &&
                    (languageFilter == null || t.languageCode == languageFilter) &&
                    (q.isEmpty() ||
                        t.name.contains(q, ignoreCase = true) ||
                        t.englishName.contains(q, ignoreCase = true) ||
                        t.shortName.contains(q, ignoreCase = true) ||
                        t.languageEnglishName.contains(q, ignoreCase = true))
            }.take(if (q.isEmpty() && languageFilter == null) 30 else 80)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "search_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("world_translations_search"),
                    singleLine = true,
                    placeholder = { Text("Buscar KJV, Vulgata, Reina-Valera, idioma…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Limpar busca")
                            }
                        }
                    }
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    languageOptions.forEach { (code, label) ->
                        FilterChip(
                            selected = languageFilter == code,
                            onClick = { onLanguageFilterChange(code) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        if (filteredFeatured.isNotEmpty()) {
            item(key = "featured_hdr") {
                Text(
                    text = "VERSÕES HISTÓRICAS E MUNDIAIS EM DESTAQUE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(filteredFeatured, key = { "feat_${it.id}" }) { meta ->
                val cached = cachedRemoteCounts[meta.id] ?: 0
                TranslationMetadataCard(
                    meta = meta,
                    isActive = meta.id == activeTranslationId,
                    isInComparison = meta.id in comparisonIds,
                    badgeExtra = if (cached > 0) "$cached cap. offline" else "Online + cache",
                    previewText = previews[meta.id],
                    previewLabel = if (meta.coversNewTestament) "João 3:16" else "Gênesis 1:1",
                    onSetActive = { onSetActive(meta.id) },
                    onToggleComparison = { onToggleComparison(meta.id) },
                    onRequestPreview = { onFetchPreview(meta.id) }
                )
            }
        }

        item(key = "remote_hdr") {
            val totalCount = (remoteCatalogState as? RemoteCatalogUiState.Success)?.translations?.size ?: 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (totalCount > 0) {
                        "DIRETÓRIO COMPLETO ($totalCount VERSÕES ABERTAS)"
                    } else {
                        "DIRETÓRIO ONLINE (FREE USE BIBLE API)"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (remoteCatalogState) {
            is RemoteCatalogUiState.Loading, RemoteCatalogUiState.Idle -> {
                item(key = "remote_loading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Consultando catálogo aberto (bible.helloao.org)…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is RemoteCatalogUiState.Error -> {
                item(key = "remote_error") {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = remoteCatalogState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            TextButton(
                                onClick = onRetryCatalog,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Tentar novamente")
                            }
                        }
                    }
                }
            }

            is RemoteCatalogUiState.Success -> {
                items(remoteList, key = { "rem_${it.id}" }) { remote ->
                    val inComp = remote.id in comparisonIds
                    val cached = cachedRemoteCounts[remote.id] ?: 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${remote.shortName} · ${remote.name}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${remote.languageEnglishName} · ${remote.numberOfBooks} livros" +
                                            if (cached > 0) " · $cached cap. offline" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (cached > 0) Icons.Outlined.CloudDone else Icons.Outlined.CloudDownload,
                                    contentDescription = null,
                                    tint = if (cached > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onToggleComparison(remote.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = if (inComp) "Comparando" else "Comparar",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onSetActive(remote.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = if (activeTranslationId == remote.id) "Ativa" else "Ler",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReferenceCatalogTab(
    activeTranslationId: String,
    filter: String,
    onFilterChange: (String) -> Unit,
    onUseOpenAlternative: (String) -> Unit
) {
    val filters = listOf(
        "all" to "Todas",
        "pt" to "Português",
        "en" to "Inglês",
        "open" to "Abertas no app",
        "copyright" to "Direitos reservados"
    )

    val filtered = remember(filter) {
        TranslationCatalog.completeReferenceCatalog.filter { entry ->
            when (filter) {
                "pt" -> entry.languageLabel.startsWith("Português")
                "en" -> entry.languageLabel.startsWith("Inglês")
                "open" -> entry.isOpenInApp
                "copyright" -> !entry.isOpenInApp
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "catalog_notice") {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "TRANSPARÊNCIA SOBRE DIREITOS AUTORAIS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Edições comerciais protegidas (ARA, ARC, ACF, NVI, NAA, NVT, NTLH, Jerusalém, Ave-Maria, ESV, NIV etc.) não podem ser incluídas sem licença das editoras. Abaixo você vê o perfil técnico de cada tradução e abre com um toque a alternativa aberta equivalente no app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "catalog_filters") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { onFilterChange(key) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { entry ->
            ReferenceEntryCard(
                entry = entry,
                isActive = entry.openTranslationId == activeTranslationId,
                onUseAlternative = { onUseOpenAlternative(entry.openTranslationId ?: entry.equivalentOpenId) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranslationMetadataCard(
    meta: TranslationMetadata,
    isActive: Boolean,
    isInComparison: Boolean,
    badgeExtra: String,
    previewText: String?,
    previewLabel: String,
    onSetActive: () -> Unit,
    onToggleComparison: () -> Unit,
    onRequestPreview: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 0.75.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("translation_card_${meta.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                    Surface(
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = meta.shortCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = meta.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${meta.languageLabel} · ${meta.year} · $badgeExtra",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isActive) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Versão ativa",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SmallMetaPill(meta.philosophy.label)
                SmallMetaPill(meta.scopeLabel)
                SmallMetaPill(meta.licenseLabel)
            }

            Text(
                text = meta.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Base: ${meta.textualBase}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!previewText.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = previewLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "“$previewText”",
                            fontFamily = EditorialSerifFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else if (onRequestPreview != null) {
                TextButton(
                    onClick = onRequestPreview,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Carregar prévia ($previewLabel)")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleComparison,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_compare_${meta.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CompareArrows,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isInComparison) "Na comparação" else "Comparar",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                FilledTonalButton(
                    onClick = onSetActive,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("activate_translation_${meta.id}")
                ) {
                    Text(
                        text = if (isActive) "Abrir leitor" else "Usar no leitor",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReferenceEntryCard(
    entry: ReferenceCatalogEntry,
    isActive: Boolean,
    onUseAlternative: () -> Unit
) {
    val altMeta = TranslationCatalog.findById(entry.equivalentOpenId)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (entry.isOpenInApp) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = entry.shortCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (entry.isOpenInApp) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (entry.isOpenInApp) Icons.Outlined.OfflinePin else Icons.Outlined.Lock,
                    contentDescription = if (entry.isOpenInApp) "Disponível no app" else "Direitos reservados",
                    tint = if (entry.isOpenInApp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SmallMetaPill(entry.languageLabel)
                SmallMetaPill(entry.year)
                SmallMetaPill(entry.philosophy.label)
                SmallMetaPill(entry.textualBase)
            }

            Text(
                text = "${entry.publisher} · ${entry.licenseSummary}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = entry.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            val uriHandler = LocalUriHandler.current
            OutlinedButton(
                onClick = onUseAlternative,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = when {
                        entry.isOpenInApp && isActive -> "Ativa — abrir no leitor"
                        entry.isOpenInApp -> "Ler ${entry.shortCode} no leitor"
                        else -> "Abrir equivalente aberta: ${altMeta?.shortCode ?: entry.equivalentOpenId}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!entry.isOpenInApp && !entry.officialUrl.isNullOrBlank()) {
                TextButton(
                    onClick = { runCatching { uriHandler.openUri(entry.officialUrl) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("catalog_open_online_${entry.shortCode.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Abrir online (${entry.shortCode})",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallMetaPill(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
