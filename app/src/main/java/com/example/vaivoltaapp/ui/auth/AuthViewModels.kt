package com.example.vaivoltaapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.repository.AuthResult
import com.example.vaivoltaapp.data.repository.SessionRepository
import com.example.vaivoltaapp.domain.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(private val session: SessionRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }

    fun signIn() {
        val s = _state.value
        when {
            !Validators.email(s.email) -> _state.update { it.copy(error = "Digite um e-mail válido, como nome@exemplo.com.") }
            s.password.isEmpty() -> _state.update { it.copy(error = "Digite sua senha.") }
            else -> run { session.signIn(s.email, s.password) }
        }
    }

    fun signInDemo() = run { session.signInDemo() }

    private fun run(block: suspend () -> AuthResult) {
        if (_state.value.loading) return
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = block()
            // Em caso de sucesso a sessão muda e o app troca de navegação sozinho.
            _state.update { it.copy(loading = false, error = (result as? AuthResult.Failure)?.message) }
        }
    }
}

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val password: String = "",
    val confirm: String = "",
    val showErrors: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
) {
    val nameError get() = "Digite seu nome e sobrenome.".takeIf { name.trim().split(" ").filter { it.isNotBlank() }.size < 2 }
    val emailError get() = "Digite um e-mail válido.".takeIf { !Validators.email(email) }
    val phoneError get() = "Digite o telefone com DDD (10 ou 11 dígitos).".takeIf { !Validators.phone(phone) }
    val cityError get() = "Digite sua cidade.".takeIf { city.isBlank() }
    val passwordError get() = "Use 8 caracteres ou mais, com letras e números.".takeIf { !Validators.password(password) }
    val confirmError get() = "As senhas não são iguais.".takeIf { confirm != password }
    val isValid get() = listOf(nameError, emailError, phoneError, cityError, passwordError, confirmError).all { it == null }
}

@HiltViewModel
class RegisterViewModel @Inject constructor(private val session: SessionRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun update(transform: RegisterUiState.() -> RegisterUiState) = _state.update { it.transform().copy(error = null) }

    fun submit() {
        val s = _state.value
        if (!s.isValid) { _state.update { it.copy(showErrors = true) }; return }
        if (s.loading) return
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            val result = session.register(s.name, s.email, s.phone, s.city, s.password)
            _state.update { it.copy(loading = false, error = (result as? AuthResult.Failure)?.message) }
        }
    }
}
