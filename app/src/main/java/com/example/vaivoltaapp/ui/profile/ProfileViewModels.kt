package com.example.vaivoltaapp.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.data.local.UserEntity
import com.example.vaivoltaapp.data.media.PhotoStorage
import com.example.vaivoltaapp.data.repository.AuthResult
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.data.repository.SessionRepository
import com.example.vaivoltaapp.data.repository.UserRepository
import com.example.vaivoltaapp.data.sync.SyncSettings
import com.example.vaivoltaapp.domain.Validators
import com.example.vaivoltaapp.ui.CurrentUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: UserEntity? = null,
    val itemCount: Int = 0,
    val favoriteCount: Int = 0,
    val syncAvailable: Boolean = false,
    val syncEnabled: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    currentUser: CurrentUser,
    users: UserRepository,
    items: ItemRepository,
    private val session: SessionRepository,
    private val sync: SyncSettings,
) : ViewModel() {
    val state: StateFlow<ProfileUiState> = currentUser.id.flatMapLatest { uid ->
        combine(users.observe(uid), items.ownedBy(uid), items.favorites(uid), sync.enabled) { u, mine, favs, syncOn ->
            ProfileUiState(u, mine.size, favs.size, sync.available, syncOn)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setSync(enabled: Boolean) = viewModelScope.launch { sync.setEnabled(enabled) }
    fun signOut() = viewModelScope.launch { session.signOut() }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MyItemsViewModel @Inject constructor(currentUser: CurrentUser, items: ItemRepository) : ViewModel() {
    val items: StateFlow<List<ItemCard>?> = currentUser.id.flatMapLatest { items.ownedBy(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FavoritesViewModel @Inject constructor(private val currentUser: CurrentUser, private val repo: ItemRepository) : ViewModel() {
    val items: StateFlow<List<ItemCard>?> = currentUser.id.flatMapLatest { repo.favorites(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun toggle(itemId: String) = viewModelScope.launch { repo.toggleFavorite(currentUser.get(), itemId) }
}

data class EditProfileUiState(
    val loading: Boolean = true,
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val city: String = "",
    val bio: String = "",
    val avatar: String? = null,
    val showErrors: Boolean = false,
    val saving: Boolean = false,
) {
    val nameError get() = "Digite seu nome.".takeIf { name.isBlank() }
    val phoneError get() = "Digite o telefone com DDD.".takeIf { !Validators.phone(phone) }
    val cityError get() = "Digite sua cidade.".takeIf { city.isBlank() }
    val isValid get() = nameError == null && phoneError == null && cityError == null
}

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val currentUser: CurrentUser,
    private val users: UserRepository,
    private val photos: PhotoStorage,
) : ViewModel() {
    private val _state = MutableStateFlow(EditProfileUiState())
    val state: StateFlow<EditProfileUiState> = _state.asStateFlow()
    private val _done = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val done: SharedFlow<Unit> = _done

    init {
        viewModelScope.launch {
            val u = users.observe(currentUser.get()).first() ?: return@launch
            _state.value = EditProfileUiState(false, u.email, u.name, u.phone, u.city, u.bio, u.avatarUri)
        }
    }

    fun update(t: EditProfileUiState.() -> EditProfileUiState) = _state.update(t)
    fun pickAvatar(uri: Uri?) {
        uri ?: return
        viewModelScope.launch { photos.import(uri)?.let { saved -> _state.update { it.copy(avatar = saved) } } }
    }

    fun save() {
        val s = _state.value
        if (!s.isValid) { _state.update { it.copy(showErrors = true) }; return }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val ok = try {
                users.updateProfile(currentUser.get(), s.name, s.phone, s.city, s.bio, s.avatar); true
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                false
            }
            if (ok) _done.emit(Unit) else _state.update { it.copy(saving = false, showErrors = true) }
        }
    }
}

data class ChangePasswordUiState(
    val current: String = "",
    val new: String = "",
    val confirm: String = "",
    val showErrors: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
) {
    val newError get() = "Use 8 caracteres ou mais, com letras e números.".takeIf { !Validators.password(new) }
    val confirmError get() = "As senhas não são iguais.".takeIf { confirm != new }
}

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val currentUser: CurrentUser,
    private val session: SessionRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state: StateFlow<ChangePasswordUiState> = _state.asStateFlow()
    private val _done = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val done: SharedFlow<Unit> = _done

    fun update(t: ChangePasswordUiState.() -> ChangePasswordUiState) = _state.update { it.t().copy(error = null) }

    fun save() {
        val s = _state.value
        if (s.newError != null || s.confirmError != null || s.current.isEmpty()) { _state.update { it.copy(showErrors = true) }; return }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val r = session.changePassword(currentUser.get(), s.current, s.new)) {
                is AuthResult.Success -> _done.emit(Unit)
                is AuthResult.Failure -> _state.update { it.copy(saving = false, error = r.message) }
            }
        }
    }
}
