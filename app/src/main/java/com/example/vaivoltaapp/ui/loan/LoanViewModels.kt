package com.example.vaivoltaapp.ui.loan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.AppClock
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.data.local.LoanCard
import com.example.vaivoltaapp.data.local.LoanEntity
import com.example.vaivoltaapp.data.local.ReviewEntity
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.data.repository.LoanException
import com.example.vaivoltaapp.data.repository.LoanRepository
import com.example.vaivoltaapp.domain.LoanAction
import com.example.vaivoltaapp.domain.LoanPricing
import com.example.vaivoltaapp.domain.LoanQuote
import com.example.vaivoltaapp.domain.LoanRules
import com.example.vaivoltaapp.domain.LoanStatus
import com.example.vaivoltaapp.domain.Role
import com.example.vaivoltaapp.ui.CurrentUser
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ---------------- Lista ----------------

enum class LoansTab(val label: String) { BORROWED("Peguei"), LENT("Emprestei") }

data class LoansUiState(
    val loading: Boolean = true,
    val tab: LoansTab = LoansTab.BORROWED,
    val borrowed: List<LoanCard> = emptyList(),
    val lent: List<LoanCard> = emptyList(),
    val today: Long = 0,
) {
    val pendingLent: Int get() = lent.count { it.loan.status == LoanStatus.REQUESTED }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LoansViewModel @Inject constructor(currentUser: CurrentUser, loans: LoanRepository, clock: AppClock) : ViewModel() {
    private val tab = MutableStateFlow<LoansTab?>(null)

    val state: StateFlow<LoansUiState> = currentUser.id.flatMapLatest { uid ->
        combine(loans.borrowed(uid), loans.lent(uid), tab) { b, l, t ->
            // Abre em "Emprestei" quando há pedido esperando resposta.
            // Decide uma vez só: depois a aba não pula sozinha quando a lista muda.
            val initial = if (l.any { it.loan.status == LoanStatus.REQUESTED }) LoansTab.LENT else LoansTab.BORROWED
            if (t == null) tab.compareAndSet(null, initial)
            LoansUiState(false, t ?: initial, b.sortedForList(), l.sortedForList(), clock.todayEpochDay())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoansUiState())

    fun select(t: LoansTab) { tab.value = t }

    private fun List<LoanCard>.sortedForList() = sortedWith(compareBy<LoanCard> { !it.loan.status.isOpen }.thenByDescending { it.loan.requestedAt })
}

// ---------------- Pedido ----------------

data class RequestLoanUiState(
    val loading: Boolean = true,
    val item: ItemCard? = null,
    val booked: List<LoanEntity> = emptyList(),
    val today: Long = 0,
    val start: Long? = null,
    val end: Long? = null,
    val message: String = "",
    val sending: Boolean = false,
    val error: String? = null,
) {
    val quote: LoanQuote? get() {
        val i = item ?: return null
        val s = start ?: return null
        val e = end ?: s
        return LoanPricing.quote(s, e, i.item.dailyPriceCents, i.item.lateFeeCents)
    }
    val clash: LoanEntity? get() {
        val s = start ?: return null
        val e = end ?: s
        return booked.firstOrNull { LoanRules.overlaps(s, e, it.startEpochDay, it.endEpochDay) }
    }
    fun isSelectable(epochDay: Long) = epochDay >= today && booked.none { epochDay in it.startEpochDay..it.endEpochDay }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = RequestLoanViewModel.Factory::class)
class RequestLoanViewModel @AssistedInject constructor(
    @Assisted private val itemId: String,
    private val currentUser: CurrentUser,
    private val loans: LoanRepository,
    items: ItemRepository,
    private val clock: AppClock,
) : ViewModel() {
    @AssistedFactory interface Factory { fun create(itemId: String): RequestLoanViewModel }

    private val form = MutableStateFlow(RequestLoanUiState())
    private val _requested = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val requested: SharedFlow<String> = _requested

    val state: StateFlow<RequestLoanUiState> = currentUser.id.flatMapLatest { uid ->
        combine(items.item(uid, itemId), loans.holdingLoans(itemId), form) { item, booked, f ->
            f.copy(loading = false, item = item, booked = booked, today = clock.todayEpochDay())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RequestLoanUiState())

    fun onDates(start: Long?, end: Long?) = form.update { it.copy(start = start, end = end, error = null) }
    fun onMessage(v: String) = form.update { it.copy(message = v.take(500)) }

    fun send() {
        val s = state.value
        val start = s.start
        if (start == null) { form.update { it.copy(error = "Escolha o dia da retirada e o da devolução no calendário.") }; return }
        if (s.sending) return
        form.update { it.copy(sending = true, error = null) }
        viewModelScope.launch {
            try {
                val id = loans.request(itemId, currentUser.get(), start, s.end ?: start, s.message)
                _requested.emit(id)
            } catch (e: LoanException) {
                form.update { it.copy(error = e.message) }
            } finally {
                form.update { it.copy(sending = false) }
            }
        }
    }
}

// ---------------- Detalhe ----------------

data class LoanDetailUiState(
    val loading: Boolean = true,
    val card: LoanCard? = null,
    val role: Role = Role.BORROWER,
    val today: Long = 0,
    val myReview: ReviewEntity? = null,
    val working: LoanAction? = null,
    val error: String? = null,
) {
    val actions: List<LoanAction> get() = card?.let { LoanRules.allowedActions(it.loan.status, role) }.orEmpty()

    /** Valor ao vivo: enquanto o objeto está com a pessoa, a multa conta até hoje. */
    val quote: LoanQuote? get() = card?.loan?.let { l ->
        val until = when (l.status) {
            LoanStatus.ACTIVE -> today
            LoanStatus.RETURNED -> l.returnedEpochDay
            else -> null
        }
        LoanPricing.quote(l.startEpochDay, l.endEpochDay, l.dailyPriceCents, l.lateFeeCents, until)
    }
    val canReview: Boolean get() = role == Role.BORROWER && card?.loan?.status == LoanStatus.RETURNED && myReview == null
    val otherName: String get() = card?.let { if (role == Role.OWNER) it.borrowerName else it.ownerName }.orEmpty()
    val otherPhone: String get() = card?.let { if (role == Role.OWNER) it.borrowerPhone else it.ownerPhone }.orEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = LoanDetailViewModel.Factory::class)
class LoanDetailViewModel @AssistedInject constructor(
    @Assisted private val loanId: String,
    private val currentUser: CurrentUser,
    private val loans: LoanRepository,
    private val clock: AppClock,
) : ViewModel() {
    @AssistedFactory interface Factory { fun create(loanId: String): LoanDetailViewModel }

    private val ui = MutableStateFlow(Pair<LoanAction?, String?>(null, null))

    val state: StateFlow<LoanDetailUiState> = currentUser.id.flatMapLatest { uid ->
        combine(loans.loan(loanId), loans.myReview(loanId, uid), ui) { card, review, (working, error) ->
            LoanDetailUiState(
                loading = false, card = card,
                role = if (card?.loan?.ownerId == uid) Role.OWNER else Role.BORROWER,
                today = clock.todayEpochDay(), myReview = review, working = working, error = error,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LoanDetailUiState())

    fun perform(action: LoanAction) {
        if (ui.value.first != null) return
        ui.value = action to null
        viewModelScope.launch {
            val error = try { loans.perform(loanId, currentUser.get(), action); null } catch (e: LoanException) { e.message }
            ui.value = null to error
        }
    }

    fun review(rating: Int, comment: String) = viewModelScope.launch {
        val error = try { loans.review(loanId, currentUser.get(), rating, comment); null } catch (e: LoanException) { e.message }
        ui.update { it.first to error }
    }

    fun dismissError() = ui.update { it.first to null }
}
