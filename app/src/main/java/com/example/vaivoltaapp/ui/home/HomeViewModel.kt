package com.example.vaivoltaapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.data.local.CategoryEntity
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.data.local.LoanCard
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.data.repository.LoanRepository
import com.example.vaivoltaapp.data.repository.UserRepository
import com.example.vaivoltaapp.domain.LoanStatus
import com.example.vaivoltaapp.ui.CurrentUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Algo que pede ação do usuário agora (pedido para responder, devolução atrasada, retirada). */
data class Attention(val loanId: String, val title: String, val detail: String, val urgent: Boolean)

data class HomeUiState(
    val loading: Boolean = true,
    val firstName: String = "",
    val categories: List<CategoryEntity> = emptyList(),
    val recent: List<ItemCard> = emptyList(),
    val attention: List<Attention> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val currentUser: CurrentUser,
    private val items: ItemRepository,
    users: UserRepository,
    loans: LoanRepository,
    clock: AppClock,
) : ViewModel() {

    val state: StateFlow<HomeUiState> = currentUser.id.flatMapLatest { uid ->
        combine(
            users.observe(uid), items.categories(), items.recent(uid), loans.lent(uid), loans.borrowed(uid),
        ) { user, cats, recent, lent, borrowed ->
            HomeUiState(
                loading = false,
                firstName = user?.name?.substringBefore(' ').orEmpty(),
                categories = cats,
                recent = recent,
                attention = attentionFor(lent, borrowed, clock.todayEpochDay()),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun toggleFavorite(itemId: String) = viewModelScope.launch { items.toggleFavorite(currentUser.get(), itemId) }

    companion object {
        fun attentionFor(lent: List<LoanCard>, borrowed: List<LoanCard>, today: Long): List<Attention> = buildList {
            borrowed.filter { it.loan.status == LoanStatus.ACTIVE && today > it.loan.endEpochDay }.forEach {
                val late = today - it.loan.endEpochDay
                add(Attention(it.loan.id, "Devolva ${it.itemTitle}", "Atrasado há $late ${if (late == 1L) "dia" else "dias"}. A multa já está correndo.", urgent = true))
            }
            lent.filter { it.loan.status == LoanStatus.REQUESTED }.forEach {
                add(Attention(it.loan.id, "${it.borrowerName.substringBefore(' ')} pediu ${it.itemTitle}", "Aprove ou recuse o pedido.", urgent = false))
            }
            borrowed.filter { it.loan.status == LoanStatus.ACTIVE && today == it.loan.endEpochDay }.forEach {
                add(Attention(it.loan.id, "Devolva ${it.itemTitle} hoje", "Hoje é o último dia combinado.", urgent = false))
            }
            borrowed.filter { it.loan.status == LoanStatus.APPROVED }.forEach {
                add(Attention(it.loan.id, "Retire ${it.itemTitle}", "${it.ownerName.substringBefore(' ')} aprovou. Combine a retirada pelo chat.", urgent = false))
            }
        }
    }
}
