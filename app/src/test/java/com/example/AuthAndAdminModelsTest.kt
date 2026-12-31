package com.example

import com.example.data.model.AccessStatus
import com.example.data.model.AdminUserFilter
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.AdminPanelUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthAndAdminModelsTest {

    @Test
    fun `user profile access helpers enforce approval and admin privilege`() {
        val pending = UserProfile(userId = "u1", email = "p@test.com", role = UserRole.USER, status = AccessStatus.PENDING)
        val active = UserProfile(userId = "u2", email = "a@test.com", role = UserRole.USER, status = AccessStatus.ACTIVE)
        val blocked = UserProfile(userId = "u3", email = "b@test.com", role = UserRole.USER, status = AccessStatus.BLOCKED)
        val admin = UserProfile(userId = "u4", email = "adm@test.com", role = UserRole.ADMIN, status = AccessStatus.ACTIVE)

        assertFalse(pending.canEnterApp)
        assertFalse(pending.hasAdminPrivilege)
        assertTrue(active.canEnterApp)
        assertFalse(blocked.canEnterApp)
        assertTrue(admin.canEnterApp)
        assertTrue(admin.hasAdminPrivilege)
    }

    @Test
    fun `admin panel state counts and filters users correctly`() {
        val users = listOf(
            UserProfile(userId = "1", displayName = "Erivaldo", email = "erivaldo@test.com", role = UserRole.ADMIN, status = AccessStatus.ACTIVE),
            UserProfile(userId = "2", displayName = "Ana", email = "ana@test.com", churchOrGroup = "Igreja Norte", role = UserRole.USER, status = AccessStatus.PENDING),
            UserProfile(userId = "3", displayName = "Carlos", email = "carlos@test.com", role = UserRole.USER, status = AccessStatus.BLOCKED),
            UserProfile(userId = "4", displayName = "Beatriz", email = "bia@test.com", role = UserRole.USER, status = AccessStatus.ACTIVE)
        )
        val base = AdminPanelUiState(users = users)

        assertEquals(1, base.pendingCount)
        assertEquals(2, base.activeCount)
        assertEquals(1, base.blockedCount)
        assertEquals(1, base.adminCount)
        assertEquals(4, base.filteredUsers.size)

        assertEquals(listOf("2"), base.copy(selectedFilter = AdminUserFilter.PENDING).filteredUsers.map { it.userId })
        assertEquals(listOf("3"), base.copy(selectedFilter = AdminUserFilter.BLOCKED).filteredUsers.map { it.userId })
        assertEquals(listOf("1"), base.copy(selectedFilter = AdminUserFilter.ADMINS).filteredUsers.map { it.userId })
        assertEquals(listOf("2"), base.copy(searchQuery = "norte").filteredUsers.map { it.userId })
    }

    @Test
    fun `blocked secondary admin loses entry and admin privileges while bootstrap stays active`() {
        val blockedAdmin = UserProfile(
            userId = "sec-1",
            email = "secondary@test.com",
            role = UserRole.ADMIN,
            status = AccessStatus.BLOCKED
        )
        val bootstrapAdmin = UserProfile(
            userId = "boot-1",
            email = "erivaldosantosbacelar@gmail.com",
            role = UserRole.USER,
            status = AccessStatus.PENDING
        )

        assertFalse(blockedAdmin.canEnterApp)
        assertFalse(blockedAdmin.hasAdminPrivilege)
        assertTrue(bootstrapAdmin.canEnterApp)
        assertTrue(bootstrapAdmin.hasAdminPrivilege)
    }

    @Test
    fun `admin panel normalizes status values and tracks multiple busy users independently`() {
        val users = listOf(
            UserProfile(userId = "u1", displayName = "Alice", email = "alice@test.com", role = " ADMIN ", status = " ACTIVE "),
            UserProfile(userId = "u2", displayName = "Bob", email = "bob@test.com", role = "user", status = "unknown"),
            UserProfile(userId = "u3", displayName = "Clara", email = "clara@test.com", role = "admin", status = "blocked")
        )
        val state = AdminPanelUiState(users = users, busyUserIds = setOf("u1", "u2"))

        assertEquals(1, state.activeCount)
        assertEquals(1, state.pendingCount)
        assertEquals(1, state.blockedCount)
        assertEquals(1, state.adminCount)
        assertEquals(users.size, state.activeCount + state.pendingCount + state.blockedCount)
        assertTrue("u1" in state.busyUserIds)
        assertTrue("u2" in state.busyUserIds)
        assertFalse("u3" in state.busyUserIds)
    }
}
