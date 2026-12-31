package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AccessStatus
import com.example.data.model.AdminUserFilter
import com.example.data.model.AppAccessConfig
import com.example.data.model.AuthGateState
import com.example.data.model.AuthTabMode
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.GoogleAuthHelper
import com.example.data.remote.GoogleSignInResult
import com.example.data.repository.UserAccessRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminPanelUiState(
    val users: List<UserProfile> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedFilter: AdminUserFilter = AdminUserFilter.ALL,
    val accessConfig: AppAccessConfig = AppAccessConfig(requireApproval = true),
    val isSavingConfig: Boolean = false,
    val busyUserIds: Set<String> = emptySet(),
    val feedbackMessage: String? = null
) {
    val busyUserId: String? get() = busyUserIds.firstOrNull()
    val pendingCount: Int get() = users.count { it.normalizedStatus == AccessStatus.PENDING }
    val activeCount: Int get() = users.count { it.normalizedStatus == AccessStatus.ACTIVE }
    val blockedCount: Int get() = users.count { it.normalizedStatus == AccessStatus.BLOCKED }
    val adminCount: Int get() = users.count { it.hasAdminPrivilege }

    val filteredUsers: List<UserProfile>
        get() {
            val q = searchQuery.trim().lowercase()
            return users.filter { user ->
                val matchesFilter = when (selectedFilter) {
                    AdminUserFilter.ALL -> true
                    AdminUserFilter.PENDING -> user.normalizedStatus == AccessStatus.PENDING
                    AdminUserFilter.ACTIVE -> user.normalizedStatus == AccessStatus.ACTIVE
                    AdminUserFilter.BLOCKED -> user.normalizedStatus == AccessStatus.BLOCKED
                    AdminUserFilter.ADMINS -> user.hasAdminPrivilege
                }
                val matchesQuery = q.isEmpty() ||
                    user.displayName.lowercase().contains(q) ||
                    user.email.lowercase().contains(q) ||
                    user.churchOrGroup.orEmpty().lowercase().contains(q)
                matchesFilter && matchesQuery
            }
        }
}

class AuthViewModel(
    private val repository: UserAccessRepository,
    private val googleAuthHelper: GoogleAuthHelper
) : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth

    private val _gateState = MutableStateFlow<AuthGateState>(AuthGateState.Checking)
    val gateState: StateFlow<AuthGateState> = _gateState.asStateFlow()

    private val _authTab = MutableStateFlow(AuthTabMode.LOGIN)
    val authTab: StateFlow<AuthTabMode> = _authTab.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _regName = MutableStateFlow("")
    val regName: StateFlow<String> = _regName.asStateFlow()

    private val _regChurch = MutableStateFlow("")
    val regChurch: StateFlow<String> = _regChurch.asStateFlow()

    private val _regNote = MutableStateFlow("")
    val regNote: StateFlow<String> = _regNote.asStateFlow()

    private val _adminState = MutableStateFlow(AdminPanelUiState())
    val adminState: StateFlow<AdminPanelUiState> = _adminState.asStateFlow()

    private var profileJob: Job? = null
    private var configJob: Job? = null
    private var adminUsersJob: Job? = null
    private var pendingAutoRegisterFromTab: Boolean = false
    private var attemptedSilentSignIn: Boolean = false
    private var attemptedBootstrapCreateForUid: String? = null
    private var attemptedBootstrapRepairForUid: String? = null
    private var bootstrapRepairInFlight: Boolean = false

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        handleAuthUserChanged(firebaseAuth.currentUser)
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authStateListener)
        profileJob?.cancel()
        configJob?.cancel()
        adminUsersJob?.cancel()
        super.onCleared()
    }

    fun selectAuthTab(tab: AuthTabMode) {
        _authTab.value = tab
        _authError.value = null
        pendingAutoRegisterFromTab = false
    }

    fun updateRegName(value: String) {
        _regName.value = value.take(120)
    }

    fun updateRegChurch(value: String) {
        _regChurch.value = value.take(120)
    }

    fun updateRegNote(value: String) {
        _regNote.value = value.take(400)
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun attemptAutoSignIn(activityContext: Context) {
        if (attemptedSilentSignIn || auth.currentUser != null) return
        attemptedSilentSignIn = true
        viewModelScope.launch {
            when (val result = googleAuthHelper.attemptAutoSignIn(activityContext)) {
                is GoogleSignInResult.Success -> {
                    handleAuthUserChanged(result.user)
                }
                else -> {
                    if (auth.currentUser == null) {
                        _gateState.value = AuthGateState.SignedOut
                    }
                }
            }
        }
    }

    fun signInWithGoogle(activityContext: Context, fromSignupTab: Boolean) {
        if (_isBusy.value) return
        _authError.value = null
        pendingAutoRegisterFromTab = fromSignupTab
        viewModelScope.launch {
            _isBusy.value = true
            try {
                when (val result = googleAuthHelper.signInWithGoogleButton(activityContext)) {
                    is GoogleSignInResult.Success -> {
                        // AuthStateListener handles profile observation and bootstrap/signup cleanly once.
                    }
                    is GoogleSignInResult.Cancelled -> {
                        pendingAutoRegisterFromTab = false
                        _authError.value = "Login com Google cancelado. Toque novamente e selecione uma conta Google ativa no aparelho."
                    }
                    is GoogleSignInResult.NoSavedCredential -> {
                        pendingAutoRegisterFromTab = false
                        _authError.value = "Nenhuma conta Google encontrada neste dispositivo."
                    }
                    is GoogleSignInResult.Failure -> {
                        pendingAutoRegisterFromTab = false
                        _authError.value = result.message
                    }
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun completeRegistration() {
        val user = auth.currentUser ?: run {
            _gateState.value = AuthGateState.SignedOut
            return
        }
        val nameInput = _regName.value.trim().ifBlank { user.displayName?.trim().orEmpty() }
        if (nameInput.length < 2) {
            _authError.value = "Informe seu nome completo para concluir o cadastro."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            _authError.value = null
            try {
                val res = repository.registerOrTouchUser(
                    firebaseUser = user,
                    displayName = nameInput,
                    churchOrGroup = _regChurch.value,
                    accessNote = _regNote.value
                )
                res.onFailure { err ->
                    _authError.value = mapFirestoreErrorMessage(err)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun refreshAccessStatus() {
        val user = auth.currentUser ?: run {
            _gateState.value = AuthGateState.SignedOut
            return
        }
        attemptedBootstrapCreateForUid = null
        attemptedBootstrapRepairForUid = null
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.getUserProfileOnce(user.uid)
                res.onSuccess { profile ->
                    if (profile == null) {
                        _gateState.value = AuthGateState.NeedsRegistration(
                            uid = user.uid,
                            email = user.email.orEmpty(),
                            suggestedName = user.displayName.orEmpty(),
                            photoUrl = user.photoUrl?.toString()
                        )
                    } else {
                        publishProfileState(profile)
                    }
                    if (profileJob?.isActive != true) {
                        handleAuthUserChanged(user)
                    }
                }.onFailure { err ->
                    _authError.value = mapFirestoreErrorMessage(err)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _isBusy.value = true
            profileJob?.cancel()
            configJob?.cancel()
            adminUsersJob?.cancel()
            try {
                googleAuthHelper.signOut()
            } finally {
                _adminState.value = AdminPanelUiState()
                _authError.value = null
                attemptedBootstrapCreateForUid = null
                attemptedBootstrapRepairForUid = null
                bootstrapRepairInFlight = false
                _gateState.value = AuthGateState.SignedOut
                _isBusy.value = false
            }
        }
    }

    fun updateAdminSearchQuery(query: String) {
        _adminState.update { it.copy(searchQuery = query) }
    }

    fun selectAdminFilter(filter: AdminUserFilter) {
        _adminState.update { it.copy(selectedFilter = filter) }
    }

    fun clearAdminFeedback() {
        _adminState.update { it.copy(feedbackMessage = null, error = null) }
    }

    fun setUserStatus(user: UserProfile, newStatus: String) {
        val label = user.displayName.ifBlank { user.email.ifBlank { "usuário" } }
        val nextRole = if (newStatus == AccessStatus.ACTIVE || user.isBootstrapAdmin) {
            user.normalizedRole
        } else {
            UserRole.USER
        }
        updateUser(
            user = user,
            newStatus = newStatus,
            newRole = nextRole,
            adminNote = user.adminNote,
            successMessage = when (newStatus) {
                AccessStatus.ACTIVE -> "$label aprovado(a) com sucesso."
                AccessStatus.BLOCKED -> "Acesso de $label bloqueado."
                else -> "$label movido(a) para pendente."
            }
        )
    }

    fun toggleUserAdminRole(user: UserProfile) {
        val label = user.displayName.ifBlank { user.email.ifBlank { "usuário" } }
        val nextRole = if (user.normalizedRole == UserRole.ADMIN) UserRole.USER else UserRole.ADMIN
        val nextStatus = if (nextRole == UserRole.ADMIN) AccessStatus.ACTIVE else user.normalizedStatus
        updateUser(
            user = user,
            newStatus = nextStatus,
            newRole = nextRole,
            adminNote = user.adminNote,
            successMessage = if (nextRole == UserRole.ADMIN) {
                "$label promovido(a) a administrador."
            } else {
                "Privilégio de administrador removido de $label."
            }
        )
    }

    fun saveAdminNote(user: UserProfile, note: String) {
        val label = user.displayName.ifBlank { user.email.ifBlank { "usuário" } }
        updateUser(
            user = user,
            newStatus = user.normalizedStatus,
            newRole = user.normalizedRole,
            adminNote = note,
            successMessage = "Observação salva para $label."
        )
    }

    fun deleteUser(user: UserProfile) {
        val label = user.displayName.ifBlank { user.email.ifBlank { "usuário" } }
        if (user.userId in _adminState.value.busyUserIds) return
        viewModelScope.launch {
            _adminState.update {
                it.copy(
                    busyUserIds = it.busyUserIds + user.userId,
                    feedbackMessage = null,
                    error = null
                )
            }
            val result = repository.deleteUserProfile(user)
            result.onSuccess {
                _adminState.update {
                    it.copy(
                        busyUserIds = it.busyUserIds - user.userId,
                        feedbackMessage = "Cadastro de $label removido."
                    )
                }
            }.onFailure { err ->
                _adminState.update {
                    it.copy(
                        busyUserIds = it.busyUserIds - user.userId,
                        error = mapFirestoreErrorMessage(err)
                    )
                }
            }
        }
    }

    fun refreshAdminUsers() {
        stopAdminUsersListener()
        startAdminUsersListenerIfNeeded(force = true)
    }

    fun ensureAdminUsersLoaded() {
        val state = _adminState.value
        if (adminUsersJob?.isActive != true && state.error == null) {
            startAdminUsersListenerIfNeeded(force = false)
        }
    }

    fun setRequireApproval(requireApproval: Boolean) {
        val currentMsg = _adminState.value.accessConfig.welcomeMessage
        viewModelScope.launch {
            _adminState.update { it.copy(isSavingConfig = true, feedbackMessage = null, error = null) }
            val result = repository.updateAccessConfig(requireApproval, currentMsg)
            result.onSuccess {
                _adminState.update {
                    it.copy(
                        isSavingConfig = false,
                        feedbackMessage = if (requireApproval) {
                            "Aprovação manual ativada para novos cadastros."
                        } else {
                            "Novos cadastros serão liberados automaticamente."
                        }
                    )
                }
            }.onFailure { err ->
                _adminState.update {
                    it.copy(
                        isSavingConfig = false,
                        error = mapFirestoreErrorMessage(err)
                    )
                }
            }
        }
    }

    private fun updateUser(
        user: UserProfile,
        newStatus: String,
        newRole: String,
        adminNote: String?,
        successMessage: String
    ) {
        if (user.userId in _adminState.value.busyUserIds) return
        viewModelScope.launch {
            _adminState.update {
                it.copy(
                    busyUserIds = it.busyUserIds + user.userId,
                    feedbackMessage = null,
                    error = null
                )
            }
            val result = repository.updateUserAccess(
                targetUser = user,
                newStatus = newStatus,
                newRole = newRole,
                adminNote = adminNote
            )
            result.onSuccess {
                _adminState.update {
                    it.copy(
                        busyUserIds = it.busyUserIds - user.userId,
                        feedbackMessage = successMessage
                    )
                }
            }.onFailure { err ->
                _adminState.update {
                    it.copy(
                        busyUserIds = it.busyUserIds - user.userId,
                        error = mapFirestoreErrorMessage(err)
                    )
                }
            }
        }
    }

    private fun handleAuthUserChanged(user: FirebaseUser?) {
        profileJob?.cancel()
        configJob?.cancel()
        if (user == null) {
            adminUsersJob?.cancel()
            attemptedBootstrapCreateForUid = null
            attemptedBootstrapRepairForUid = null
            bootstrapRepairInFlight = false
            _adminState.value = AdminPanelUiState()
            _gateState.value = AuthGateState.SignedOut
            return
        }

        if (_regName.value.isBlank() && !user.displayName.isNullOrBlank()) {
            _regName.value = user.displayName.orEmpty()
        }

        configJob = viewModelScope.launch {
            repository.observeAccessConfig()
                .catch { /* handled in repository */ }
                .collect { cfg ->
                    _adminState.update { it.copy(accessConfig = cfg) }
                    val current = _gateState.value
                    if (current is AuthGateState.PendingApproval) {
                        _gateState.value = current.copy(welcomeMessage = cfg.welcomeMessage)
                    }
                }
        }

        profileJob = viewModelScope.launch {
            repository.observeCurrentUserProfile(user.uid)
                .catch { error ->
                    if (error is CancellationException) throw error
                    _gateState.value = AuthGateState.Error(
                        message = mapFirestoreErrorMessage(error)
                    )
                }
                .collect { profile ->
                    if (profile == null) {
                        val isBootstrap = repository.isBootstrapAdmin(user)
                        val shouldAttemptBootstrapCreate =
                            isBootstrap && attemptedBootstrapCreateForUid != user.uid
                        if (shouldAttemptBootstrapCreate || pendingAutoRegisterFromTab) {
                            val fromSignupTab = pendingAutoRegisterFromTab
                            pendingAutoRegisterFromTab = false
                            if (isBootstrap) {
                                attemptedBootstrapCreateForUid = user.uid
                            }
                            ensureUserRegisteredIfNeeded(
                                user = user,
                                forceCreate = true,
                                allowFallbackToRegistration = !isBootstrap && fromSignupTab
                            )
                        } else if (isBootstrap) {
                            // Keep error/state already shown instead of looping on snapshot re-emissions
                            if (_gateState.value is AuthGateState.Checking) {
                                _gateState.value = AuthGateState.Error(
                                    message = _authError.value
                                        ?: "Não foi possível criar o perfil de administrador. Tente atualizar."
                                )
                            }
                        } else {
                            _gateState.value = AuthGateState.NeedsRegistration(
                                uid = user.uid,
                                email = user.email.orEmpty(),
                                suggestedName = user.displayName.orEmpty(),
                                photoUrl = user.photoUrl?.toString()
                            )
                        }
                    } else {
                        publishProfileState(profile)
                    }
                }
        }
    }

    private suspend fun ensureUserRegisteredIfNeeded(
        user: FirebaseUser,
        forceCreate: Boolean,
        allowFallbackToRegistration: Boolean = false
    ) {
        val current = repository.getUserProfileOnce(user.uid).getOrNull()
        if (current != null && !forceCreate) {
            publishProfileState(current)
            return
        }
        val shouldCreate = forceCreate || repository.isBootstrapAdmin(user)
        if (current == null && shouldCreate) {
            val res = repository.registerOrTouchUser(
                firebaseUser = user,
                displayName = _regName.value.ifBlank { user.displayName.orEmpty() },
                churchOrGroup = _regChurch.value,
                accessNote = _regNote.value
            )
            res.onFailure { err ->
                val msg = mapFirestoreErrorMessage(err)
                _authError.value = msg
                if (repository.isBootstrapAdmin(user)) {
                    _gateState.value = AuthGateState.Error(message = msg)
                } else if (allowFallbackToRegistration) {
                    _gateState.value = AuthGateState.NeedsRegistration(
                        uid = user.uid,
                        email = user.email.orEmpty(),
                        suggestedName = user.displayName.orEmpty(),
                        photoUrl = user.photoUrl?.toString()
                    )
                }
            }
        } else if (current != null) {
            publishProfileState(current)
        }
    }

    private fun publishProfileState(profile: UserProfile) {
        val currentUser = auth.currentUser
        if (currentUser != null &&
            repository.isBootstrapAdmin(currentUser) &&
            (profile.normalizedRole != UserRole.ADMIN || profile.normalizedStatus != AccessStatus.ACTIVE)
        ) {
            val repaired = profile.copy(role = UserRole.ADMIN, status = AccessStatus.ACTIVE)
            _gateState.value = AuthGateState.Approved(repaired)
            if (!bootstrapRepairInFlight && attemptedBootstrapRepairForUid != currentUser.uid) {
                bootstrapRepairInFlight = true
                attemptedBootstrapRepairForUid = currentUser.uid
                viewModelScope.launch {
                    try {
                        val res = repository.registerOrTouchUser(
                            firebaseUser = currentUser,
                            displayName = profile.displayName,
                            churchOrGroup = profile.churchOrGroup,
                            accessNote = profile.accessNote
                        )
                        res.onSuccess {
                            startAdminUsersListenerIfNeeded(force = true)
                        }.onFailure { err ->
                            val msg = mapFirestoreErrorMessage(err)
                            _authError.value = msg
                            _adminState.update { it.copy(isLoading = false, error = msg) }
                        }
                    } finally {
                        bootstrapRepairInFlight = false
                    }
                }
            }
            return
        }

        when {
            profile.hasAdminPrivilege -> {
                _gateState.value = AuthGateState.Approved(profile)
                startAdminUsersListenerIfNeeded(force = false)
            }
            profile.normalizedStatus == AccessStatus.BLOCKED -> {
                stopAdminUsersListener()
                _gateState.value = AuthGateState.Blocked(profile)
            }
            profile.normalizedStatus == AccessStatus.ACTIVE -> {
                stopAdminUsersListener()
                _gateState.value = AuthGateState.Approved(profile)
            }
            else -> {
                stopAdminUsersListener()
                _gateState.value = AuthGateState.PendingApproval(
                    profile = profile,
                    welcomeMessage = _adminState.value.accessConfig.welcomeMessage
                )
            }
        }
    }

    private fun startAdminUsersListenerIfNeeded(force: Boolean = false) {
        if (adminUsersJob?.isActive == true) return
        if (!force && _adminState.value.error != null) return
        _adminState.update { it.copy(isLoading = true, error = null) }
        adminUsersJob = viewModelScope.launch {
            repository.observeAllUsers()
                .catch { error ->
                    if (error is CancellationException) throw error
                    _adminState.update {
                        it.copy(
                            isLoading = false,
                            error = mapFirestoreErrorMessage(error)
                        )
                    }
                }
                .collect { users ->
                    _adminState.update {
                        it.copy(
                            users = users,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    private fun stopAdminUsersListener() {
        adminUsersJob?.cancel()
        adminUsersJob = null
    }

    private fun mapFirestoreErrorMessage(error: Throwable): String {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return when (fsError?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Sem permissão para esta ação. Verifique seu acesso com o administrador."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Serviço temporariamente indisponível. Verifique sua conexão e tente novamente."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Sessão expirada. Faça login novamente."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Usuário não encontrado. Atualize a lista e tente novamente."
            FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
                "Não foi possível consultar os usuários no momento. Tente atualizar."
            else -> error.message ?: "Não foi possível concluir a operação."
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appContext = context.applicationContext
                AuthViewModel(
                    repository = UserAccessRepository(appContext),
                    googleAuthHelper = GoogleAuthHelper(appContext)
                )
            }
        }
    }
}
