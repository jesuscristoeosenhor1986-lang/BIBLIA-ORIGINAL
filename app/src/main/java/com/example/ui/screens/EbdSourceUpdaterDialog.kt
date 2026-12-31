package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.EbdDiscoveredLink
import com.example.data.remote.EbdSourceUpdater
import com.example.ui.theme.EditorialSerifFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EbdSourceUiState(
    val activeUrl: String = EbdSourceUpdater.DEFAULT_SOURCE_URL,
    val lastCheckedAt: Long = 0L,
    val lastPageTitle: String = "",
    val discoveredQuarterlies: List<EbdDiscoveredLink> = emptyList(),
    val discoveredLessons: List<EbdDiscoveredLink> = emptyList(),
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EbdSourceUpdaterDialog(
    state: EbdSourceUiState,
    onRefreshSource: (String) -> Unit,
    onResetDefault: () -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var urlInput by remember(state.activeUrl) { mutableStateOf(state.activeUrl) }
    val isUrlValid = remember(urlInput) { EbdSourceUpdater.isSafeHttpsUrlSyntax(urlInput) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = null,
                            tint = colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Atualizar Fonte da Revista",
                                fontFamily = EditorialSerifFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 19.sp,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Links diretos e próximos trimestres/semestres",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("ebd_source_dialog_close")
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Fechar")
                    }
                }

                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "url_editor") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                label = { Text("Link direto da revista (HTTPS)") },
                                placeholder = { Text("https://escola-ebd.com.br/...") },
                                leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null) },
                                isError = urlInput.isNotBlank() && !isUrlValid,
                                supportingText = {
                                    Text(
                                        if (urlInput.isNotBlank() && !isUrlValid) {
                                            "Informe um endereço público válido começando com https://"
                                        } else {
                                            "Cole aqui o link de qualquer novo trimestre ou semestre quando for publicado."
                                        }
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ebd_source_url_input")
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onRefreshSource(urlInput.trim()) },
                                    enabled = isUrlValid && !state.isRefreshing,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ebd_source_refresh_button")
                                ) {
                                    if (state.isRefreshing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = colorScheme.onPrimary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = if (state.isRefreshing) " Atualizando…" else " Atualizar da Fonte",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onOpenExternalUrl(urlInput.trim()) },
                                    enabled = isUrlValid,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ebd_source_open_browser_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(" Abrir link")
                                }

                                TextButton(
                                    onClick = {
                                        urlInput = EbdSourceUpdater.DEFAULT_SOURCE_URL
                                        onResetDefault()
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ebd_source_reset_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Restore,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(" Restaurar 1º Trim 2027")
                                }
                            }
                        }
                    }

                    item(key = "status_box") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (!state.errorMessage.isNullOrBlank()) {
                                colorScheme.errorContainer.copy(alpha = 0.6f)
                            } else {
                                colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (state.lastCheckedAt > 0L) {
                                        "Última verificação: ${formatEbdTimestamp(state.lastCheckedAt)}"
                                    } else {
                                        "Ainda não verificado online"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.onSurface
                                )
                                if (state.lastPageTitle.isNotBlank()) {
                                    Text(
                                        text = "Página: ${state.lastPageTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!state.statusMessage.isNullOrBlank()) {
                                    Text(
                                        text = state.statusMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.primary
                                    )
                                }
                                if (!state.errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = state.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    item(key = "quarterlies_header") {
                        Text(
                            text = "Próximos Trimestres / Semestres Detectados (${state.discoveredQuarterlies.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.primary
                        )
                    }

                    if (state.discoveredQuarterlies.isEmpty()) {
                        item(key = "quarterlies_empty") {
                            Text(
                                text = "Toque em “Atualizar da Fonte” para buscar automaticamente novas revistas e semestres disponíveis no site.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.discoveredQuarterlies, key = { "q_${it.url}" }) { item ->
                            DiscoveredLinkRow(
                                item = item,
                                onUseAsSource = {
                                    urlInput = item.url
                                    onRefreshSource(item.url)
                                },
                                onOpen = { onOpenExternalUrl(item.url) }
                            )
                        }
                    }

                    if (state.discoveredLessons.isNotEmpty()) {
                        item(key = "lessons_header") {
                            Text(
                                text = "Links Diretos das Lições na Fonte (${state.discoveredLessons.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(state.discoveredLessons, key = { "l_${it.url}" }) { item ->
                            DiscoveredLinkRow(
                                item = item,
                                onUseAsSource = null,
                                onOpen = { onOpenExternalUrl(item.url) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveredLinkRow(
    item: EbdDiscoveredLink,
    onUseAsSource: (() -> Unit)?,
    onOpen: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (item.badge.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colorScheme.secondaryContainer
                ) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colorScheme.onSurface
            )
            Text(
                text = item.url,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onUseAsSource != null) {
                    OutlinedButton(
                        onClick = onUseAsSource,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Usar como fonte")
                    }
                }
                TextButton(
                    onClick = onOpen,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(" Abrir")
                }
            }
        }
    }
}

internal fun formatEbdTimestamp(millis: Long): String {
    if (millis <= 0L) return ""
    val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"))
    return fmt.format(Date(millis))
}
