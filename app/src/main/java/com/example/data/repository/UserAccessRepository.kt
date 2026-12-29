package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AccessStatus
import com.example.data.model.AppAccessConfig
import com.example.data.model.BOOTSTRAP_ADMIN_EMAIL
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

class UserAccessRepository(context: Context) {

    private val databaseId: String = context.getString(R.string.firestore_database_id)
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    private val usersCol = db.collection("users")
    private val adminsCol = db.collection("admins")
    private val configDoc = db.collection("app_config").document("access")
    private val registerMutex = Mutex()

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Sessão expirada. Faça login novamente.")

    fun isBootstrapAdmin(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.isEmailVerified &&
            user.email?.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) == true
    }

    fun observeCurrentUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val docPath = "users/$uid"
        val registration = usersCol.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docPath)
                close(error)
                return@addSnapshotListener
            }
            val profile = snapshot?.takeIf { it.exists() }?.toUserProfile()
            trySend(profile)
        }
        awaitClose { registration.remove() }
    }

    fun observeAccessConfig(): Flow<AppAccessConfig> = callbackFlow {
        val docPath = "app_config/access"
        val registration = configDoc.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, docPath)
                trySend(AppAccessConfig(requireApproval = true))
                return@addSnapshotListener
            }
            val config = snapshot?.takeIf { it.exists() }?.toAccessConfig()
                ?: AppAccessConfig(requireApproval = true)
            trySend(config)
        }
        awaitClose { registration.remove() }
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = callbackFlow {
        val registration = usersCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "users")
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().map { it.toUserProfile() }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun getUserProfileOnce(uid: String): Result<UserProfile?> = runCatchingFirestore(
        operationType = OperationType.GET,
        path = "users/$uid"
    ) {
        val snap = usersCol.document(uid).get().await()
        if (snap.exists()) snap.toUserProfile() else null
    }

    suspend fun registerOrTouchUser(
        firebaseUser: FirebaseUser,
        displayName: String,
        churchOrGroup: String?,
        accessNote: String?
    ): Result<UserProfile> = registerMutex.withLock {
        runCatchingFirestore(
            operationType = OperationType.WRITE,
            path = "users/${firebaseUser.uid}"
        ) {
            val uid = requireUserId()
            val email = firebaseUser.email?.trim()
                ?: throw IllegalStateException("A conta Google não retornou um e-mail válido.")
            val cleanName = displayName.trim().ifBlank {
                firebaseUser.displayName?.trim().orEmpty()
            }.ifBlank {
                email.substringBefore("@")
            }.take(120)
            val cleanPhoto = firebaseUser.photoUrl?.toString()?.take(512)
                ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            val cleanChurch = churchOrGroup?.trim()?.takeIf { it.isNotEmpty() }?.take(120)
            val cleanNote = accessNote?.trim()?.takeIf { it.isNotEmpty() }?.take(400)

            val userRef = usersCol.document(uid)
            val existingSnap = try {
                userRef.get(Source.SERVER).await()
            } catch (_: Exception) {
                userRef.get().await()
            }
            val bootstrapAdmin = isBootstrapAdmin(firebaseUser)

            if (!existingSnap.exists()) {
                val requireApproval = if (bootstrapAdmin) {
                    false
                } else {
                    try {
                        val cfgSnap = configDoc.get(Source.SERVER).await()
                        if (cfgSnap.exists()) cfgSnap.getBoolean("requireApproval") ?: true else true
                    } catch (_: Exception) {
                        true
                    }
                }

                val role = if (bootstrapAdmin) UserRole.ADMIN else UserRole.USER
                val status = when {
                    bootstrapAdmin -> AccessStatus.ACTIVE
                    !requireApproval -> AccessStatus.ACTIVE
                    else -> AccessStatus.PENDING
                }

                val data = buildMap<String, Any?> {
                    put("userId", uid)
                    put("email", email)
                    put("displayName", cleanName)
                    put("photoUrl", cleanPhoto)
                    put("churchOrGroup", cleanChurch)
                    put("accessNote", cleanNote)
                    put("role", role)
                    put("status", status)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                    put("lastLoginAt", FieldValue.serverTimestamp())
                }.filterValues { it != null }

                val batch = db.batch()
                batch.set(userRef, data)
                if (bootstrapAdmin) {
                    val adminRef = adminsCol.document(uid)
                    val adminExists = try {
                        adminRef.get(Source.SERVER).await().exists()
                    } catch (_: Exception) {
                        false
                    }
                    if (!adminExists) {
                        batch.set(
                            adminRef,
                            mapOf(
                                "userId" to uid,
                                "email" to email,
                                "grantedBy" to uid,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.commit().await()
            } else {
                val existingRole = existingSnap.getString("role") ?: UserRole.USER
                val existingStatus = existingSnap.getString("status") ?: AccessStatus.PENDING
                val updateMap = buildMap<String, Any?> {
                    put("displayName", cleanName)
                    put("photoUrl", cleanPhoto)
                    put("churchOrGroup", cleanChurch)
                    put("accessNote", cleanNote)
                    if (bootstrapAdmin && (existingRole != UserRole.ADMIN || existingStatus != AccessStatus.ACTIVE)) {
                        put("role", UserRole.ADMIN)
                        put("status", AccessStatus.ACTIVE)
                    }
                    put("lastLoginAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }.filterValues { it != null }

                userRef.update(updateMap).await()

                if (bootstrapAdmin) {
                    val adminRef = adminsCol.document(uid)
                    val adminSnap = try {
                        adminRef.get(Source.SERVER).await()
                    } catch (_: Exception) {
                        adminRef.get().await()
                    }
                    if (!adminSnap.exists()) {
                        adminRef.set(
                            mapOf(
                                "userId" to uid,
                                "email" to email,
                                "grantedBy" to uid,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            val refreshed = try {
                userRef.get(Source.SERVER).await()
            } catch (_: Exception) {
                userRef.get().await()
            }
            refreshed.toUserProfile()
        }
    }

    suspend fun updateUserAccess(
        targetUser: UserProfile,
        newStatus: String,
        newRole: String,
        adminNote: String?
    ): Result<Unit> = runCatchingFirestore(
        operationType = OperationType.UPDATE,
        path = "users/${targetUser.userId}"
    ) {
        val actorUid = requireUserId()
        if (targetUser.userId == actorUid && (newStatus != targetUser.status || newRole != targetUser.role)) {
            throw IllegalArgumentException("Você não pode alterar seu próprio status ou nível de administrador.")
        }

        val userRef = usersCol.document(targetUser.userId)
        val adminRef = adminsCol.document(targetUser.userId)
        val cleanAdminNote = adminNote?.trim()?.take(400)

        val userUpdates = mutableMapOf<String, Any>(
            "status" to newStatus,
            "role" to newRole,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanAdminNote != null) {
            userUpdates["adminNote"] = cleanAdminNote
        }

        val batch = db.batch()
        batch.update(userRef, userUpdates)
        if (newRole == UserRole.ADMIN && targetUser.role != UserRole.ADMIN) {
            batch.set(
                adminRef,
                mapOf(
                    "userId" to targetUser.userId,
                    "email" to targetUser.email,
                    "grantedBy" to actorUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        } else if (newRole != UserRole.ADMIN && targetUser.role == UserRole.ADMIN) {
            batch.delete(adminRef)
        }
        batch.commit().await()
    }

    suspend fun updateAccessConfig(
        requireApproval: Boolean,
        welcomeMessage: String?
    ): Result<Unit> = runCatchingFirestore(
        operationType = OperationType.WRITE,
        path = "app_config/access"
    ) {
        val actorUid = requireUserId()
        val data = buildMap<String, Any?> {
            put("requireApproval", requireApproval)
            put("welcomeMessage", welcomeMessage?.trim()?.take(300))
            put("updatedBy", actorUid)
            put("updatedAt", FieldValue.serverTimestamp())
        }.filterValues { it != null }
        configDoc.set(data).await()
    }

    suspend fun deleteUserProfile(targetUser: UserProfile): Result<Unit> = runCatchingFirestore(
        operationType = OperationType.DELETE,
        path = "users/${targetUser.userId}"
    ) {
        val actorUid = requireUserId()
        if (targetUser.userId == actorUid) {
            throw IllegalArgumentException("Você não pode excluir sua própria conta de administrador.")
        }
        val batch = db.batch()
        batch.delete(usersCol.document(targetUser.userId))
        if (targetUser.role == UserRole.ADMIN) {
            batch.delete(adminsCol.document(targetUser.userId))
        }
        batch.commit().await()
    }

    private suspend fun <T> runCatchingFirestore(
        operationType: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operationType, path)
            Result.failure(e)
        }
    }

    private fun DocumentSnapshot.toUserProfile(): UserProfile {
        val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        return UserProfile(
            id = id,
            userId = getString("userId") ?: id,
            email = getString("email").orEmpty(),
            displayName = getString("displayName").orEmpty(),
            photoUrl = getString("photoUrl"),
            churchOrGroup = getString("churchOrGroup"),
            accessNote = getString("accessNote"),
            role = getString("role") ?: UserRole.USER,
            status = getString("status") ?: AccessStatus.PENDING,
            adminNote = getString("adminNote"),
            createdAt = getTimestamp("createdAt", behavior),
            updatedAt = getTimestamp("updatedAt", behavior),
            lastLoginAt = getTimestamp("lastLoginAt", behavior)
        )
    }

    private fun DocumentSnapshot.toAccessConfig(): AppAccessConfig {
        val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        return AppAccessConfig(
            id = id,
            requireApproval = getBoolean("requireApproval") ?: true,
            welcomeMessage = getString("welcomeMessage"),
            updatedBy = getString("updatedBy").orEmpty(),
            updatedAt = getTimestamp("updatedAt", behavior)
        )
    }
}
