package com.example.vaivoltaapp.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Destinos tipados (Navigation 3). Argumentos viajam na própria chave; a pilha sobrevive à morte do processo. */
sealed interface Route : NavKey

@Serializable data object Login : Route
@Serializable data object Register : Route

@Serializable data object Home : Route
@Serializable data class Search(val categoryId: String? = null) : Route
@Serializable data object Loans : Route
@Serializable data object Profile : Route

@Serializable data class ItemDetail(val itemId: String) : Route
@Serializable data class RequestLoan(val itemId: String) : Route
@Serializable data class LoanDetail(val loanId: String) : Route
@Serializable data class Chat(val loanId: String) : Route
@Serializable data class EditItem(val itemId: String? = null) : Route
@Serializable data object MyItems : Route
@Serializable data object Favorites : Route
@Serializable data object EditProfile : Route
@Serializable data object ChangePassword : Route

/** Abas da barra inferior. Search sem categoria é a aba; com categoria é uma tela empilhada. */
val Route.isTopLevel: Boolean get() = this == Home || this == Loans || this == Profile || (this is Search && categoryId == null)
