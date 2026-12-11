package com.example.vaivoltaapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.local.SeedData
import com.example.vaivoltaapp.data.repository.LoanRepository
import com.example.vaivoltaapp.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val userId: String) : SessionState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AppViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    loans: LoanRepository,
    seed: SeedData,
) : ViewModel() {

    init {
        viewModelScope.launch { seed.seedIfEmpty() }
    }

    val session: StateFlow<SessionState> = sessionRepository.currentUserId
        .map { id -> if (id == null) SessionState.SignedOut else SessionState.SignedIn(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    /** Pedidos esperando resposta do dono: vira o selo da aba Empréstimos. */
    val pendingRequests: StateFlow<Int> = sessionRepository.currentUserId
        .flatMapLatest { id -> if (id == null) flowOf(0) else loans.pendingRequests(id) }
        .onStart { emit(0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
