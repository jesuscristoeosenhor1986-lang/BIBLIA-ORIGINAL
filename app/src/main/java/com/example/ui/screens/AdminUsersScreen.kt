package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccessStatus
import com.example.data.model.AdminUserFilter
import com.example.data.model.BOOTSTRAP_ADMIN_EMAIL
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.AdminPanelUiState
import com.example.ui.theme.EditorialSerifFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    currentUserId: String,
    state: AdminPanelUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (AdminUserFilter) -> Unit,
    onToggleRequireApproval: (Boolean) -> Unit,
    onSetUserStatus: (UserProfile, String) -> Unit,
    onToggleAdminRole: (UserProfile) -> Unit,
    onSaveAdminNote: (UserProfile, String) -> Unit,
    onDeleteUser: (UserProfile) -> Unit,
    onClearFeedback: () -> Unit,
    onRefreshUsers: () -> Unit = {},
    onEnsureLoaded: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        onEnsureLoaded()
    }

    var noteTarget by remember { mutableStateOf<UserProfile?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<UserProfile?>(null) }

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
                            text = "Controle de Usuários",
                            fontFamily = EditorialSerifFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Painel do administrador",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefreshUsers,
                        enabled = !state.isLoading,
                        modifier = Modifier.testTag("admin_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Atualizar lista de usuários"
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
                item(key = "stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatCard("Total", state.users.size, colorScheme.surfaceContainerHigh, colorScheme.onSurface, Modifier.weight(1f))
                        AdminStatCard("Pendentes", state.pendingCount, colorScheme.secondaryContainer, colorScheme.onSecondaryContainer, Modifier.weight(1f))
                        AdminStatCard("Ativos", state.activeCount, colorScheme.tertiaryContainer, colorScheme.onTertiaryContainer, Modifier.weight(1f))
                        AdminStatCard("Bloq.", state.blockedCount, colorScheme.errorContainer, colorScheme.onErrorContainer, Modifier.weight(1f))
                    }
                }

                item(key = "policy_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(0.75.dp, colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Exigir aprovação manual",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = if (state.accessConfig.requireApproval) {
                                        "Novos cadastros ficam pendentes até você aprovar."
                                    } else {
                                        "Novos cadastros entram automaticamente como ativos."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.accessConfig.requireApproval,
                                onCheckedChange = onToggleRequireApproval,
                                enabled = !state.isSavingConfig,
                                modifier = Modifier.testTag("admin_require_approval_switch")
                            )
                        }
                    }
                }

                if (!state.feedbackMessage.isNullOrBlank() || !state.error.isNullOrBlank()) {
                    item(key = "feedback_banner") {
                        val isError = !state.error.isNullOrBlank()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isError) colorScheme.errorContainer else colorScheme.tertiaryContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.error ?: state.feedbackMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isError) colorScheme.onErrorContainer else colorScheme.onTertiaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = onClearFeedback) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Fechar aviso",
                                            tint = if (isError) colorScheme.onErrorContainer else colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (isError) {
                                    TextButton(
                                        onClick = onRefreshUsers,
                                        modifier = Modifier.testTag("admin_retry_button")
                                    ) {
                                        Text(
                                            text = "Tentar novamente",
                                            color = colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "search_and_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Buscar por nome, e-mail ou igreja…") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Limpar busca")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_search_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminUserFilter.entries.forEach { filter ->
                                val count = when (filter) {
                                    AdminUserFilter.ALL -> state.users.size
                                    AdminUserFilter.PENDING -> state.pendingCount
                                    AdminUserFilter.ACTIVE -> state.activeCount
                                    AdminUserFilter.BLOCKED -> state.blockedCount
                                    AdminUserFilter.ADMINS -> state.adminCount
                                }
                                FilterChip(
                                    selected = state.selectedFilter == filter,
                                    onClick = { onSelectFilter(filter) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_filter_${filter.name.lowercase()}"),
                                    label = { Text("${filter.label} ($count)") }
                                )
                            }
                        }
                    }
                }

                if (state.isLoading && state.users.isEmpty()) {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (state.filteredUsers.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (state.users.isEmpty()) {
                                        "Nenhum usuário carregado ainda."
                                    } else {
                                        "Nenhum usuário encontrado para este filtro."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = onRefreshUsers,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_empty_refresh_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Atualizar lista")
                                }
                            }
                        }
                    }
                } else {
                    items(state.filteredUsers, key = { it.id.ifBlank { it.userId } }) { user ->
                        val isSelf = user.userId == currentUserId
                        val isBootstrap = user.isBootstrapAdmin
                        AdminUserCard(
                            user = user,
                            isSelf = isSelf,
                            isBootstrap = isBootstrap,
                            isBusy = user.userId in state.busyUserIds,
                            onApprove = { onSetUserStatus(user, AccessStatus.ACTIVE) },
                            onSetPending = { onSetUserStatus(user, AccessStatus.PENDING) },
                            onBlock = { onSetUserStatus(user, AccessStatus.BLOCKED) },
                            onToggleAdmin = { onToggleAdminRole(user) },
                            onEditNote = {
                                noteDraft = user.adminNote.orEmpty()
                                noteTarget = user
                            },
                            onDelete = { deleteTarget = user }
                        )
                    }
                }
            }
        }
    }

    noteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { noteTarget = null },
            title = { Text("Observação do administrador") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = target.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.primary
                    )
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it.take(400) },
                        label = { Text("Observação (opcional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveAdminNote(target, noteDraft)
                    noteTarget = null
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteTarget = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Remover cadastro?") },
            text = {
                Text("Deseja remover o registro de acesso de ${target.displayName} (${target.email})? Ele precisará se cadastrar novamente para pedir acesso.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("Remover")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: Int,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminUserCard(
    user: UserProfile,
    isSelf: Boolean,
    isBootstrap: Boolean,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onSetPending: () -> Unit,
    onBlock: () -> Unit,
    onToggleAdmin: () -> Unit,
    onEditNote: () -> Unit,
    onDelete: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val initials = user.displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { token ->
            val cp = token.codePointAt(0)
            String(Character.toChars(cp)).uppercase()
        }
        .ifBlank {
            user.email.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        }

    val (statusLabel, statusBg, statusFg) = when (user.normalizedStatus) {
        AccessStatus.ACTIVE -> Triple("Ativo", colorScheme.tertiaryContainer, colorScheme.onTertiaryContainer)
        AccessStatus.BLOCKED -> Triple("Bloqueado", colorScheme.errorContainer, colorScheme.onErrorContainer)
        else -> Triple("Pendente", colorScheme.secondaryContainer, colorScheme.onSecondaryContainer)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surface,
        border = BorderStroke(0.75.dp, colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_user_card_${user.userId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (user.hasAdminPrivilege) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (user.hasAdminPrivilege) colorScheme.onPrimaryContainer else colorScheme.onSurface
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.displayName.ifBlank { "Usuário" },
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSelf) {
                            Surface(
                                color = colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Você",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (user.hasAdminPrivilege || !user.churchOrGroup.isNullOrBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.hasAdminPrivilege) {
                        Surface(
                            color = colorScheme.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isBootstrap) "Admin principal" else "Admin",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colorScheme.primary
                                )
                            }
                        }
                    }
                    if (!user.churchOrGroup.isNullOrBlank()) {
                        Text(
                            text = user.churchOrGroup,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (!user.accessNote.isNullOrBlank()) {
                Text(
                    text = "Motivo: ${user.accessNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
            if (!user.adminNote.isNullOrBlank()) {
                Surface(
                    color = colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nota do admin: ${user.adminNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (isBusy) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("Atualizando…", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isSelf && !isBootstrap) {
                        when (user.normalizedStatus) {
                            AccessStatus.PENDING -> {
                                Button(
                                    onClick = onApprove,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_approve_${user.userId}")
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Aprovar")
                                }
                                OutlinedButton(
                                    onClick = onBlock,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_block_${user.userId}")
                                ) {
                                    Icon(Icons.Outlined.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bloquear")
                                }
                            }
                            AccessStatus.ACTIVE -> {
                                OutlinedButton(
                                    onClick = onBlock,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_block_${user.userId}")
                                ) {
                                    Icon(Icons.Outlined.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bloquear")
                                }
                                OutlinedButton(
                                    onClick = onSetPending,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_pending_${user.userId}")
                                ) {
                                    Icon(Icons.Outlined.HourglassTop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pendente")
                                }
                            }
                            else -> {
                                Button(
                                    onClick = onApprove,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_reactivate_${user.userId}")
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reativar")
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onToggleAdmin,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_toggle_admin_${user.userId}")
                        ) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (user.normalizedRole == UserRole.ADMIN) "Tirar Admin" else "Tornar Admin")
                        }
                    }

                    IconButton(
                        onClick = onEditNote,
                        modifier = Modifier.testTag("admin_note_${user.userId}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = "Editar observação"
                        )
                    }

                    if (!isSelf && !isBootstrap) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("admin_delete_${user.userId}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remover usuário",
                                tint = colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
