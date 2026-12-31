package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

const val BOOTSTRAP_ADMIN_EMAIL = "erivaldosantosbacelar@gmail.com"

object UserRole {
    const val USER = "user"
    const val ADMIN = "admin"
}

object AccessStatus {
    const val PENDING = "pending"
    const val ACTIVE = "active"
    const val BLOCKED = "blocked"
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val churchOrGroup: String? = null,
    val accessNote: String? = null,
    val role: String = UserRole.USER,
    val status: String = AccessStatus.PENDING,
    val adminNote: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
    val lastLoginAt: Timestamp? = null
) {
    val normalizedRole: String
        get() = role.trim().lowercase().let { if (it == UserRole.ADMIN) UserRole.ADMIN else UserRole.USER }

    val normalizedStatus: String
        get() = when (status.trim().lowercase()) {
            AccessStatus.ACTIVE -> AccessStatus.ACTIVE
            AccessStatus.BLOCKED -> AccessStatus.BLOCKED
            else -> AccessStatus.PENDING
        }

    val isBootstrapAdmin: Boolean
        get() = email.trim().equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)

    val hasAdminPrivilege: Boolean
        get() = isBootstrapAdmin || (normalizedRole == UserRole.ADMIN && normalizedStatus != AccessStatus.BLOCKED)

    val canEnterApp: Boolean
        get() = isBootstrapAdmin || (normalizedStatus == AccessStatus.ACTIVE && normalizedStatus != AccessStatus.BLOCKED)
}

@Keep
@IgnoreExtraProperties
data class AppAccessConfig(
    @DocumentId val id: String = "access",
    val requireApproval: Boolean = true,
    val welcomeMessage: String? = null,
    val updatedBy: String = "",
    val updatedAt: Timestamp? = null
)

sealed interface AuthGateState {
    data object Checking : AuthGateState
    data object SignedOut : AuthGateState
    data class NeedsRegistration(
        val uid: String,
        val email: String,
        val suggestedName: String,
        val photoUrl: String?
    ) : AuthGateState
    data class PendingApproval(
        val profile: UserProfile,
        val welcomeMessage: String? = null
    ) : AuthGateState
    data class Blocked(
        val profile: UserProfile
    ) : AuthGateState
    data class Approved(
        val profile: UserProfile
    ) : AuthGateState
    data class Error(
        val message: String,
        val canSignOut: Boolean = true
    ) : AuthGateState
}

enum class AuthTabMode(val label: String) {
    LOGIN("Entrar"),
    SIGNUP("Cadastrar")
}

enum class AdminUserFilter(val label: String) {
    ALL("Todos"),
    PENDING("Pendentes"),
    ACTIVE("Ativos"),
    BLOCKED("Bloqueados"),
    ADMINS("Admins")
}
