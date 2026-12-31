package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.corpus.TheologicalSchoolCategory
import com.example.data.corpus.TheologicalSchoolProfile
import com.example.data.corpus.TheologicalSchoolsCatalog
import com.example.ui.theme.EditorialSerifFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheologicalSchoolsScreen(
    initialReference: String = "",
    onBack: () -> Unit,
    onAnalyzeInAiStudy: (String) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var referenceInput by rememberSaveable { mutableStateOf(initialReference) }
    var selectedCategory by rememberSaveable { mutableStateOf<TheologicalSchoolCategory?>(null) }
    val expandedState = remember {
        mutableStateMapOf<String, Boolean>().apply {
            TheologicalSchoolsCatalog.allSchools.take(2).forEach { put(it.id, true) }
        }
    }

    val filteredSchools = remember(selectedCategory, searchQuery) {
        TheologicalSchoolsCatalog.filter(selectedCategory, searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("schools_back_button")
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
                            text = "Escolas Teológicas",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${TheologicalSchoolsCatalog.allSchools.size} escolas · Crítica · Exegese · Hermenêutica · Teologia",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header card
                item(key = "intro_banner") {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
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
                                    imageVector = Icons.Outlined.AccountBalance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "COMPÊNDIO COMPARATIVO OFFLINE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 0.9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Compare tradições teológicas, escolas hermenêuticas, métodos de análise crítica, correntes escatológicas e exegese judaica nos 4 eixos fundamentais — e envie qualquer passagem para análise aprofundada com IA.",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            OutlinedTextField(
                                value = referenceInput,
                                onValueChange = { referenceInput = it },
                                singleLine = true,
                                label = { Text("Passagem para analisar (opcional)") },
                                placeholder = { Text("Ex.: Romanos 8:1, Zacarias 12:10, João 1:1") },
                                trailingIcon = {
                                    if (referenceInput.isNotBlank()) {
                                        IconButton(onClick = { referenceInput = "" }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Limpar passagem",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("schools_reference_input")
                            )
                        }
                    }
                }

                // Search input
                item(key = "search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Limpar busca",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        placeholder = { Text("Buscar escola, método ou autor (ex.: Calvino, Crítica Textual)…") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schools_search_input")
                    )
                }

                // Category filters
                item(key = "category_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Todas (${TheologicalSchoolsCatalog.allSchools.size})") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("schools_cat_all")
                        )
                        TheologicalSchoolCategory.entries.forEach { category ->
                            val count = TheologicalSchoolsCatalog.countByCategory(category)
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = if (selectedCategory == category) null else category
                                },
                                label = { Text("${category.shortLabel} ($count)") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("schools_cat_${category.name.lowercase()}")
                            )
                        }
                    }
                }

                // Category description
                selectedCategory?.let { cat ->
                    item(key = "cat_desc_${cat.name}") {
                        Text(
                            text = "${cat.label} — ${cat.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                if (filteredSchools.isEmpty()) {
                    item(key = "empty_state") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Nenhuma escola encontrada",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tente limpar o filtro ou buscar por outro termo, autor ou categoria.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(items = filteredSchools, key = { it.id }) { school ->
                        val isExpanded = expandedState[school.id] ?: false
                        SchoolCatalogCard(
                            school = school,
                            expanded = isExpanded,
                            onToggleExpand = { expandedState[school.id] = !isExpanded },
                            onAnalyze = {
                                onAnalyzeInAiStudy(school.buildAiAnalysisPrompt(referenceInput))
                            }
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SchoolCatalogCard(
    school: TheologicalSchoolProfile,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onAnalyze: () -> Unit
) {
    val badgeBg: Color
    val badgeFg: Color
    val accent: Color
    val icon: ImageVector
    when (school.category) {
        TheologicalSchoolCategory.THEOLOGICAL -> {
            badgeBg = MaterialTheme.colorScheme.primaryContainer
            badgeFg = MaterialTheme.colorScheme.onPrimaryContainer
            accent = MaterialTheme.colorScheme.primary
            icon = Icons.Outlined.Balance
        }
        TheologicalSchoolCategory.HERMENEUTICAL -> {
            badgeBg = MaterialTheme.colorScheme.secondaryContainer
            badgeFg = MaterialTheme.colorScheme.onSecondaryContainer
            accent = MaterialTheme.colorScheme.secondary
            icon = Icons.Outlined.Psychology
        }
        TheologicalSchoolCategory.CRITICAL -> {
            badgeBg = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
            badgeFg = MaterialTheme.colorScheme.onErrorContainer
            accent = MaterialTheme.colorScheme.error
            icon = Icons.Outlined.FactCheck
        }
        TheologicalSchoolCategory.ESCHATOLOGICAL -> {
            badgeBg = MaterialTheme.colorScheme.tertiaryContainer
            badgeFg = MaterialTheme.colorScheme.onTertiaryContainer
            accent = MaterialTheme.colorScheme.tertiary
            icon = Icons.Outlined.Schedule
        }
        TheologicalSchoolCategory.JEWISH_SECOND_TEMPLE -> {
            badgeBg = MaterialTheme.colorScheme.surfaceContainerHighest
            badgeFg = MaterialTheme.colorScheme.onSurface
            accent = MaterialTheme.colorScheme.primary
            icon = Icons.AutoMirrored.Outlined.MenuBook
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("school_catalog_card_${school.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = accent.copy(alpha = 0.65f),
                        size = Size(3.5.dp.toPx(), size.height)
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = school.category.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = badgeFg
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Recolher detalhes" else "Expandir detalhes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = school.name,
                    fontFamily = EditorialSerifFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.5.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = school.originPeriod,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = school.corePrinciple,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    CatalogAxisBlock(
                        label = "ANÁLISE CRÍTICA",
                        content = school.criticalAnalysisFocus,
                        color = MaterialTheme.colorScheme.error
                    )
                    CatalogAxisBlock(
                        label = "MÉTODO DE EXEGESE",
                        content = school.exegesisMethod,
                        color = MaterialTheme.colorScheme.primary
                    )
                    CatalogAxisBlock(
                        label = "CHAVE HERMENÊUTICA",
                        content = school.hermeneuticalKey,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    CatalogAxisBlock(
                        label = "ÊNFASE TEOLÓGICA",
                        content = school.theologicalEmphasis,
                        color = accent
                    )
                    CatalogAxisBlock(
                        label = "AUTORES E REFERÊNCIAS",
                        content = school.keyRepresentatives,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CatalogAxisBlock(
                        label = "TENSÕES E LIMITAÇÕES",
                        content = school.tensionsAndLimits,
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    FilledTonalButton(
                        onClick = onAnalyze,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = accent.copy(alpha = 0.14f),
                            contentColor = accent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("school_analyze_ai_${school.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analisar passagem com esta escola (IA)")
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogAxisBlock(
    label: String,
    content: String,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.6.sp,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.5.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
