package com.sherif.smartsuite.vault

import com.sherif.smartsuite.ui.VaultNode

/** Instant search over the vault graph: matches the account email or any of its services. */
object VaultSearch {
    fun filter(nodes: List<VaultNode>, query: String): List<VaultNode> {
        val needle = query.trim()
        if (needle.isEmpty()) return nodes
        return nodes.filter { node ->
            node.email.contains(needle, ignoreCase = true) ||
                node.services.any { it.contains(needle, ignoreCase = true) }
        }
    }
}
