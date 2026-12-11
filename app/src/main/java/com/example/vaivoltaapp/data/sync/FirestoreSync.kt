package com.example.vaivoltaapp.data.sync

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.example.vaivoltaapp.BuildConfig
import com.example.vaivoltaapp.data.local.ItemEntity
import com.example.vaivoltaapp.data.local.LoanEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Liga/desliga a sincronização. Só aparece em Perfil quando há um google-services.json no build. */
@Singleton
class SyncSettings @Inject constructor(private val store: DataStore<Preferences>) {
    private val key = booleanPreferencesKey("cloud_sync_enabled")
    val available: Boolean get() = BuildConfig.FIREBASE_CONFIGURED
    val enabled: Flow<Boolean> = store.data.map { available && (it[key] ?: false) }
    suspend fun setEnabled(value: Boolean) { store.edit { it[key] = value } }
}

/**
 * Espelha anúncios e empréstimos no Firestore do projeto Firebase que você configurar.
 * Desligado por padrão. Não envia nome, e-mail, telefone nem fotos: só ids, textos do anúncio e datas.
 * O Firestore guarda as escritas offline e envia quando houver rede.
 */
@Singleton
class FirestoreSync @Inject constructor(private val settings: SyncSettings) : SyncGateway {

    override suspend fun itemChanged(item: ItemEntity) = write("items", item.id) {
        mapOf(
            "ownerId" to item.ownerId, "categoryId" to item.categoryId, "title" to item.title,
            "description" to item.description, "dailyPriceCents" to item.dailyPriceCents,
            "lateFeeCents" to item.lateFeeCents, "city" to item.city, "active" to item.active,
            "createdAt" to item.createdAt,
        )
    }

    override suspend fun loanChanged(loan: LoanEntity) = write("loans", loan.id) {
        mapOf(
            "itemId" to loan.itemId, "ownerId" to loan.ownerId, "borrowerId" to loan.borrowerId,
            "startEpochDay" to loan.startEpochDay, "endEpochDay" to loan.endEpochDay, "status" to loan.status.name,
            "dailyPriceCents" to loan.dailyPriceCents, "lateFeeCents" to loan.lateFeeCents,
            "requestedAt" to loan.requestedAt, "returnedEpochDay" to loan.returnedEpochDay,
        )
    }

    private suspend fun write(collection: String, id: String, data: () -> Map<String, Any?>) {
        if (!settings.enabled.first()) return
        runCatching { FirebaseFirestore.getInstance().collection(collection).document(id).set(data()) }
            .onFailure { Log.w("FirestoreSync", "Não sincronizou $collection/$id: ${it.javaClass.simpleName}") }
    }
}
