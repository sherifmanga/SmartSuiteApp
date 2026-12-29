package com.sherif.smartsuite.vault

import android.content.Context
import androidx.room.Room
import com.sherif.smartsuite.ui.VaultNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

class VaultRepository(private val context: Context) {

    private val passphrase: ByteArray by lazy { VaultKeyStore.passphrase(context) }

    private val database: VaultDatabase by lazy {
        val factory = SupportFactory(
            SQLiteDatabase.getBytes(passphrase.map { it.toInt().toChar() }.toCharArray())
        )
        Room.databaseBuilder(context, VaultDatabase::class.java, "smartsuite_vault.db")
            .openHelperFactory(factory)
            .build()
    }

    fun keystoreReady(): Boolean = VaultKeyStore.isReady(context)

    suspend fun load(): List<VaultNode> = withContext(Dispatchers.IO) {
        database.vaultDao().accountsWithServices().map { row ->
            VaultNode(
                id = row.account.id,
                email = row.account.email,
                services = row.services.map { it.name }
            )
        }
    }

    suspend fun add(email: String, services: List<String>): Long = withContext(Dispatchers.IO) {
        val dao = database.vaultDao()
        val accountId = dao.insertAccount(AccountEntity(email = email))
        if (services.isNotEmpty()) {
            dao.insertServices(services.map { ServiceEntity(accountId = accountId, name = it) })
        }
        accountId
    }

    suspend fun count(): Int = withContext(Dispatchers.IO) {
        database.vaultDao().accountCount()
    }
}
