package com.sherif.smartsuite

import com.sherif.smartsuite.ui.VaultNode
import com.sherif.smartsuite.vault.VaultSearch
import org.junit.Assert.assertEquals
import org.junit.Test

class VaultSearchTest {

    private val nodes = listOf(
        VaultNode(1, "sherif@example.com", listOf("Gmail", "Drive")),
        VaultNode(2, "work@company.com", listOf("Slack", "Notion"))
    )

    @Test
    fun `blank query returns everything`() {
        assertEquals(nodes, VaultSearch.filter(nodes, "   "))
    }

    @Test
    fun `query matches the account email`() {
        val result = VaultSearch.filter(nodes, "company")
        assertEquals(1, result.size)
        assertEquals("work@company.com", result.first().email)
    }

    @Test
    fun `query matches a service name regardless of case`() {
        val result = VaultSearch.filter(nodes, "gmail")
        assertEquals(1, result.size)
        assertEquals("sherif@example.com", result.first().email)
    }

    @Test
    fun `unmatched query returns nothing`() {
        assertEquals(emptyList<VaultNode>(), VaultSearch.filter(nodes, "telegram"))
    }
}
