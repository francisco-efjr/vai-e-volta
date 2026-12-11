package com.example.vaivoltaapp.ui.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.data.local.LoanEntity
import com.example.vaivoltaapp.data.local.ReviewWithAuthor
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.data.repository.LoanRepository
import com.example.vaivoltaapp.ui.CurrentUser
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ItemDetailUiState(
    val loading: Boolean = true,
    val card: ItemCard? = null,
    val isOwner: Boolean = false,
    val reviews: List<ReviewWithAuthor> = emptyList(),
    val booked: List<LoanEntity> = emptyList(),
    /** Pedido aberto do usuário para este objeto (para mostrar "Ver Meu Pedido" em vez de pedir de novo). */
    val myOpenLoan: LoanEntity? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = ItemDetailViewModel.Factory::class)
class ItemDetailViewModel @AssistedInject constructor(
    @Assisted private val itemId: String,
    private val currentUser: CurrentUser,
    private val items: ItemRepository,
    loans: LoanRepository,
) : ViewModel() {

    @AssistedFactory interface Factory { fun create(itemId: String): ItemDetailViewModel }

    init {
        viewModelScope.launch { items.registerView(itemId) }
    }

    val state: StateFlow<ItemDetailUiState> = currentUser.id.flatMapLatest { uid ->
        combine(items.item(uid, itemId), items.reviews(itemId), loans.holdingLoans(itemId), loans.openLoanFor(itemId, uid)) { card, reviews, booked, mine ->
            ItemDetailUiState(false, card, card?.item?.ownerId == uid, reviews, booked, mine)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemDetailUiState())

    fun toggleFavorite() = viewModelScope.launch { items.toggleFavorite(currentUser.get(), itemId) }
    fun setActive(active: Boolean) = viewModelScope.launch { items.setActive(currentUser.get(), itemId, active) }
}
