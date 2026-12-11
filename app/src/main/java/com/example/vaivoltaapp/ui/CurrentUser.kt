package com.example.vaivoltaapp.ui

import com.example.vaivoltaapp.data.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Id do usuário logado para os ViewModels. As telas logadas só existem com sessão ativa. */
class CurrentUser @Inject constructor(session: SessionRepository) {
    val id: Flow<String> = session.currentUserId.filterNotNull()
    suspend fun get(): String = id.first()
}
