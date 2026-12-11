package com.example.vaivoltaapp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.local.CategoryEntity
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.ui.CurrentUser
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOrder(val label: String) { RECENT("Mais recentes"), PRICE("Menor preço"), RATING("Mais bem avaliados") }

data class SearchUiState(
    val query: String = "",
    val categoryId: String? = null,
    val sort: SortOrder = SortOrder.RECENT,
    val categories: List<CategoryEntity> = emptyList(),
    val results: List<ItemCard> = emptyList(),
    val loading: Boolean = true,
) {
    val categoryName: String? get() = categories.firstOrNull { it.id == categoryId }?.name
    val hasFilters: Boolean get() = query.isNotBlank() || categoryId != null
}

private data class Filters(val query: String, val categoryId: String?, val sort: SortOrder)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel(assistedFactory = SearchViewModel.Factory::class)
class SearchViewModel @AssistedInject constructor(
    @Assisted initialCategoryId: String?,
    private val currentUser: CurrentUser,
    private val items: ItemRepository,
) : ViewModel() {

    @AssistedFactory interface Factory { fun create(categoryId: String?): SearchViewModel }

    private val filters = MutableStateFlow(Filters("", initialCategoryId, SortOrder.RECENT))

    private val results = combine(currentUser.id, filters.debounce(150)) { uid, f -> uid to f }
        .flatMapLatest { (uid, f) -> items.search(uid, f.query, f.categoryId).map { sort(it, f.sort) } }

    val state: StateFlow<SearchUiState> = combine(filters, items.categories(), results) { f, cats, res ->
        SearchUiState(f.query, f.categoryId, f.sort, cats, res, loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState(categoryId = initialCategoryId))

    fun onQuery(q: String) = filters.update { it.copy(query = q) }
    fun onCategory(id: String?) = filters.update { it.copy(categoryId = if (it.categoryId == id) null else id) }
    fun onSort(s: SortOrder) = filters.update { it.copy(sort = s) }
    fun clear() = filters.update { Filters("", null, it.sort) }
    fun toggleFavorite(itemId: String) = viewModelScope.launch { items.toggleFavorite(currentUser.get(), itemId) }

    companion object {
        fun sort(list: List<ItemCard>, order: SortOrder): List<ItemCard> = when (order) {
            SortOrder.RECENT -> list
            SortOrder.PRICE -> list.sortedBy { it.item.dailyPriceCents }
            SortOrder.RATING -> list.sortedWith(compareByDescending<ItemCard> { it.rating ?: 0.0 }.thenByDescending { it.reviewCount })
        }
    }
}
