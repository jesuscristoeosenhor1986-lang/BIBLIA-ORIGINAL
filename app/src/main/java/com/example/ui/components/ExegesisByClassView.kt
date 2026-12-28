package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Testament
import com.example.data.remote.MorphologicalWordAnalysis
import com.example.data.remote.StructuredExegesis
import com.example.data.remote.WordClassGroup
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.GreekScriptFamily
import com.example.ui.theme.HebrewScriptFamily

@Composable
fun ExegesisByClassView(
    exegesis: StructuredExegesis,
    testament: Testament,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var selectedClassFilter by remember(exegesis.reference) { mutableStateOf<String?>(null) }
    val expandedState = remember(exegesis.reference) {
        mutableStateMapOf<String, Boolean>().apply {
            exegesis.groups.forEach { put(it.className, true) }
        }
    }

    val visibleGroups = remember(exegesis.groups, selectedClassFilter) {
        if (selectedClassFilter == null) {
            exegesis.groups
        } else {
            exegesis.groups.filter { it.className == selectedClassFilter }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exegesis_by_class_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Literal translation quote card
        if (exegesis.literalTranslationPt.isNotBlank()) {
            Surface(
                color = accentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(accentColor)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TRADUÇÃO LITERAL BASEADA NO ORIGINAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = accentColor
                        )
                        Text(
                            text = exegesis.literalTranslationPt,
                            fontFamily = EditorialSerifFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.5.sp,
                            lineHeight = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Author's primary intent card
        if (exegesis.authorIntentSummaryPt.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exegesis_author_intent_card")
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
                            imageVector = Icons.Outlined.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "INTENÇÃO DO AUTOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = exegesis.authorIntentSummaryPt,
                        fontFamily = EditorialSerifFamily,
                        fontSize = 15.sp,
                        lineHeight = 22.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Filter chips by grammatical class
        if (exegesis.groups.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedClassFilter == null,
                    onClick = { selectedClassFilter = null },
                    label = { Text("Todas (${exegesis.groups.size})") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("exegesis_class_filter_all")
                )
                exegesis.groups.forEachIndexed { idx, group ->
                    FilterChip(
                        selected = selectedClassFilter == group.className,
                        onClick = {
                            selectedClassFilter = if (selectedClassFilter == group.className) {
                                null
                            } else {
                                group.className
                            }
                        },
                        label = { Text("${group.className} (${group.words.size})") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("exegesis_class_filter_$idx")
                    )
                }
            }
        }

        // Separated cards per grammatical/morphological class
        visibleGroups.forEach { group ->
            val classAccent = resolveWordClassColor(group.className, accentColor)
            val isExpanded = expandedState[group.className] ?: true
            WordClassGroupCard(
                group = group,
                testament = testament,
                classAccent = classAccent,
                isExpanded = isExpanded,
                onToggleExpand = { expandedState[group.className] = !isExpanded }
            )
        }

        // Syntax & flow card
        if (exegesis.literarySyntaxNotePt.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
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
                            imageVector = Icons.Outlined.AccountTree,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "SINTAXE E ARTICULAÇÃO ENTRE AS CLASSES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = accentColor
                        )
                    }
                    Text(
                        text = exegesis.literarySyntaxNotePt,
                        fontFamily = EditorialSerifFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Clear comprehension card
        if (exegesis.clearComprehensionPt.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exegesis_clear_comprehension_card")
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
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "COMPREENSÃO CLARA DO TEXTO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = exegesis.clearComprehensionPt,
                        fontFamily = EditorialSerifFamily,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun WordClassGroupCard(
    group: WordClassGroup,
    testament: Testament,
    classAccent: Color,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, classAccent.copy(alpha = 0.4f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .background(classAccent.copy(alpha = 0.08f))
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = group.className.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = classAccent
                    )
                    Surface(
                        color = classAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${group.words.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = classAccent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "Recolher classe" else "Expandir classe",
                    tint = classAccent,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (group.classSummaryPt.isNotBlank()) {
                        Text(
                            text = group.classSummaryPt,
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }

                    group.words.forEachIndexed { index, word ->
                        WordClassItemRow(
                            word = word,
                            testament = testament,
                            classAccent = classAccent
                        )
                        if (index < group.words.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordClassItemRow(
    word: MorphologicalWordAnalysis,
    testament: Testament,
    classAccent: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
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
                if (word.original.isNotBlank()) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (testament == Testament.OLD) {
                            LayoutDirection.Rtl
                        } else {
                            LayoutDirection.Ltr
                        }
                    ) {
                        Text(
                            text = word.original,
                            fontFamily = if (testament == Testament.OLD) {
                                HebrewScriptFamily
                            } else {
                                GreekScriptFamily
                            },
                            fontSize = if (testament == Testament.OLD) 21.sp else 16.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (word.transliteration.isNotBlank()) {
                    Text(
                        text = word.transliteration,
                        fontFamily = GreekScriptFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.5.sp,
                        color = classAccent
                    )
                }
            }
            if (word.strongCode.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = word.strongCode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (word.glossPt.isNotBlank()) {
            Text(
                text = "Glosa literal: “${word.glossPt}”",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (word.morphologyParsing.isNotBlank()) {
            Surface(
                color = classAccent.copy(alpha = 0.08f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = word.morphologyParsing,
                    style = MaterialTheme.typography.labelMedium,
                    color = classAccent,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        if (word.roleAndIntentPt.isNotBlank()) {
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = word.roleAndIntentPt,
                fontFamily = EditorialSerifFamily,
                fontSize = 14.5.sp,
                lineHeight = 21.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun resolveWordClassColor(className: String, fallbackAccent: Color): Color {
    val norm = className.lowercase()
    return when {
        norm.contains("verbo") || norm.contains("particípio") || norm.contains("participio") || norm.contains("infinitivo") ->
            MaterialTheme.colorScheme.primary
        norm.contains("substantivo") || norm.contains("nome") ->
            MaterialTheme.colorScheme.secondary
        norm.contains("adjetivo") || norm.contains("qualificador") ->
            MaterialTheme.colorScheme.tertiary
        norm.contains("pronome") ->
            fallbackAccent
        else ->
            MaterialTheme.colorScheme.onSurfaceVariant
    }
}
