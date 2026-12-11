package com.example.vaivoltaapp.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.data.local.SeedData
import com.example.vaivoltaapp.data.local.UserDao
import com.example.vaivoltaapp.data.local.UserEntity
import com.example.vaivoltaapp.domain.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AuthResult {
    data class Success(val userId: String) : AuthResult
    data class Failure(val message: String) : AuthResult
}

/**
 * Sessão 100% local. O "login mock" de antes virou a conta demo: um usuário de verdade no Room,
 * com senha em hash, que entra com um toque. Contas novas também ficam só no aparelho.
 */
interface SessionRepository {
    val currentUserId: Flow<String?>
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signInDemo(): AuthResult
    suspend fun register(name: String, email: String, phone: String, city: String, password: String): AuthResult
    suspend fun changePassword(userId: String, current: String, new: String): AuthResult
    suspend fun signOut()
}

@Singleton
class LocalSessionRepository @Inject constructor(
    private val store: DataStore<Preferences>,
    private val users: UserDao,
    private val seed: SeedData,
    private val clock: AppClock,
) : SessionRepository {

    private val key = stringPreferencesKey("user_id")

    override val currentUserId: Flow<String?> = store.data.map { it[key] }

    override suspend fun signIn(email: String, password: String): AuthResult {
        seed.seedIfEmpty()
        val user = users.byEmail(email.trim())
        val ok = user != null && withContext(Dispatchers.Default) {
            PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)
        }
        if (!ok) return AuthResult.Failure("E-mail ou senha não conferem. Confira e tente de novo.")
        return start(user.id)
    }

    override suspend fun signInDemo(): AuthResult {
        seed.seedIfEmpty()
        return start(SeedData.DEMO_USER_ID)
    }

    override suspend fun register(name: String, email: String, phone: String, city: String, password: String): AuthResult {
        seed.seedIfEmpty()
        if (users.byEmail(email.trim()) != null) {
            return AuthResult.Failure("Já existe uma conta com esse e-mail neste aparelho. Entre com ela ou use outro e-mail.")
        }
        val salt = PasswordHasher.newSalt()
        val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(password, salt) }
        val user = UserEntity(
            id = "u-" + UUID.randomUUID(), name = name.trim(), email = email.trim(), phone = phone.trim(),
            city = city.trim(), passwordHash = hash, passwordSalt = salt, createdAt = clock.nowMillis(),
        )
        users.insert(user)
        return start(user.id)
    }

    override suspend fun changePassword(userId: String, current: String, new: String): AuthResult {
        val user = users.get(userId) ?: return AuthResult.Failure("Sessão expirada. Entre de novo.")
        val ok = withContext(Dispatchers.Default) { PasswordHasher.verify(current, user.passwordSalt, user.passwordHash) }
        if (!ok) return AuthResult.Failure("A senha atual não confere.")
        val salt = PasswordHasher.newSalt()
        val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(new, salt) }
        users.upsert(user.copy(passwordHash = hash, passwordSalt = salt))
        return AuthResult.Success(userId)
    }

    override suspend fun signOut() {
        store.edit { it.remove(key) }
    }

    private suspend fun start(userId: String): AuthResult {
        store.edit { it[key] = userId }
        return AuthResult.Success(userId)
    }
}
