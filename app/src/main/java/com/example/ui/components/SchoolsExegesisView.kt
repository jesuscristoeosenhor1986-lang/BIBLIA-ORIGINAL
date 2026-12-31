package com.example.ui.components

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.SchoolPerspective
import com.example.data.remote.SchoolsAnalysisLens
import com.example.data.remote.SchoolsExegesis
import com.example.ui.theme.EditorialSerifFamily

@Composable
fun SchoolsExegesisView(
    exegesis: SchoolsExegesis,
    accentColor: Color,
    activeLens: SchoolsAnalysisLens = exegesis.lens,
    onSelectLens: ((SchoolsAnalysisLens) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val availableCategories = remember(exegesis.perspectives) {
        exegesis.perspectives.map { it.category }.distinct()
    }
    var selectedCategory by remember(exegesis.reference, activeLens) { mutableStateOf<String?>(null) }
    val expandedState = remember(exegesis.reference, activeLens) {
        mutableStateMapOf<String, Boolean>().apply {
            exegesis.perspectives.forEachIndexed { idx, p ->
                put(p.schoolName, idx < 3)
            }
        }
    }

    val visiblePerspectives = remember(exegesis.perspectives, selectedCategory) {
        if (selectedCategory == null) {
            exegesis.perspectives
        } else {
            exegesis.perspectives.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("schools_exegesis_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Lens selector (4 axes: Geral, Crítica, Exegese, Hermenêutica, Teológica)
        if (onSelectLens != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "EIXO DE ANÁLISE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SchoolsAnalysisLens.entries.forEach { lens ->
                        FilterChip(
                            selected = activeLens == lens,
                            onClick = { onSelectLens(lens) },
                            label = {
                                Text(
                                    text = lens.shortLabel,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("schools_lens_${lens.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // General historical-grammatical consensus
        if (exegesis.generalConsensusPt.isNotBlank()) {
            Surface(
                color = accentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawRect(
                                color = accentColor,
                                size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height)
                            )
                        }
                        .padding(start = 18.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "CONSENSO GERAL (HISTÓRICO-GRAMATICAL)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accentColor
                        )
                    }
                    Text(
                        text = exegesis.generalConsensusPt,
                        fontFamily = EditorialSerifFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Hermeneutical & critical pivot
        if (exegesis.hermeneuticalNotePt.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HistoryEdu,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Eixo crítico e hermenêutico do debate",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = exegesis.hermeneuticalNotePt,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (exegesis.eschatologicalRelevancePt.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Relevância escatológica",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = exegesis.eschatologicalRelevancePt,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Category filter chips
        if (availableCategories.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = {
                        Text(
                            text = "Todas (${exegesis.perspectives.size})",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("schools_filter_all")
                )
                availableCategories.forEach { category ->
                    val count = exegesis.perspectives.count { it.category == category }
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = if (selectedCategory == category) null else category
                        },
                        label = {
                            Text(
                                text = "$category ($count)",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("schools_filter_${category.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // School perspective cards
        visiblePerspectives.forEach { perspective ->
            val isExpanded = expandedState[perspective.schoolName] ?: false
            SchoolPerspectiveCard(
                perspective = perspective,
                expanded = isExpanded,
                accentColor = accentColor,
                onToggleExpand = {
                    expandedState[perspective.schoolName] = !isExpanded
                }
            )
        }

        // Comparative synthesis card
        if (exegesis.convergenceSummaryPt.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Balance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Síntese comparativa: convergência e divergência",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        text = exegesis.convergenceSummaryPt,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun SchoolPerspectiveCard(
    perspective: SchoolPerspective,
    expanded: Boolean,
    accentColor: Color,
    onToggleExpand: () -> Unit
) {
    val badgeBg: Color
    val badgeFg: Color
    val categoryIcon: ImageVector
    when (perspective.category) {
        "Análise Crítica" -> {
            badgeBg = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
            badgeFg = MaterialTheme.colorScheme.onErrorContainer
            categoryIcon = Icons.Outlined.FactCheck
        }
        "Hermenêutica" -> {
            badgeBg = MaterialTheme.colorScheme.secondaryContainer
            badgeFg = MaterialTheme.colorScheme.onSecondaryContainer
            categoryIcon = Icons.Outlined.Psychology
        }
        "Escatológica" -> {
            badgeBg = MaterialTheme.colorScheme.tertiaryContainer
            badgeFg = MaterialTheme.colorScheme.onTertiaryContainer
            categoryIcon = Icons.Outlined.Schedule
        }
        "Acadêmica / Geral" -> {
            badgeBg = MaterialTheme.colorScheme.secondaryContainer
            badgeFg = MaterialTheme.colorScheme.onSecondaryContainer
            categoryIcon = Icons.Outlined.HistoryEdu
        }
        "Judaica / 2º Templo" -> {
            badgeBg = MaterialTheme.colorScheme.primaryContainer
            badgeFg = MaterialTheme.colorScheme.onPrimaryContainer
            categoryIcon = Icons.AutoMirrored.Outlined.MenuBook
        }
        else -> {
            badgeBg = accentColor.copy(alpha = 0.14f)
            badgeFg = accentColor
            categoryIcon = Icons.Outlined.Balance
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("school_card_${perspective.schoolName}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                imageVector = categoryIcon,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = perspective.category,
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
                    text = perspective.schoolName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = perspective.stanceSummaryPt,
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
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (perspective.criticalAnalysisPt.isNotBlank()) {
                        PerspectiveDetailBlock(
                            label = "ANÁLISE CRÍTICA",
                            content = perspective.criticalAnalysisPt,
                            labelColor = MaterialTheme.colorScheme.error
                        )
                    }
                    if (perspective.textualBasisPt.isNotBlank()) {
                        PerspectiveDetailBlock(
                            label = "EXEGESE E BASE TEXTUAL",
                            content = perspective.textualBasisPt,
                            labelColor = accentColor
                        )
                    }
                    if (perspective.hermeneuticsPt.isNotBlank()) {
                        PerspectiveDetailBlock(
                            label = "HERMENÊUTICA",
                            content = perspective.hermeneuticsPt,
                            labelColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (perspective.theologyNotePt.isNotBlank()) {
                        PerspectiveDetailBlock(
                            label = "SÍNTESE TEOLÓGICA",
                            content = perspective.theologyNotePt,
                            labelColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (perspective.keyRepresentativesPt.isNotBlank()) {
                        PerspectiveDetailBlock(
                            label = "AUTORES / TRADIÇÕES ASSOCIADAS",
                            content = perspective.keyRepresentativesPt,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (perspective.critiqueOrTensionPt.isNotBlank()) {
                        PerspectiveDetailBlock(
                            label = "TENSÃO OU CONTRAPONTO",
                            content = perspective.critiqueOrTensionPt,
                            labelColor = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PerspectiveDetailBlock(
    label: String,
    content: String,
    labelColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.6.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = labelColor
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
