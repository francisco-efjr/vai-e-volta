package com.example.vaivoltaapp.data.repository

import com.example.vaivoltaapp.data.local.UserDao
import com.example.vaivoltaapp.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface UserRepository {
    fun observe(userId: String): Flow<UserEntity?>
    suspend fun updateProfile(userId: String, name: String, phone: String, city: String, bio: String, avatarUri: String?)
}

class LocalUserRepository @Inject constructor(private val dao: UserDao) : UserRepository {
    override fun observe(userId: String) = dao.observe(userId)
    override suspend fun updateProfile(userId: String, name: String, phone: String, city: String, bio: String, avatarUri: String?) {
        val user = dao.get(userId) ?: return
        dao.upsert(user.copy(name = name.trim(), phone = phone.trim(), city = city.trim(), bio = bio.trim(), avatarUri = avatarUri))
    }
}
