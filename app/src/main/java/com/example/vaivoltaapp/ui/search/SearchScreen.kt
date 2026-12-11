package com.example.vaivoltaapp.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.ui.common.ItemGridCard
import com.example.vaivoltaapp.ui.common.categoryIcon
import com.example.vaivoltaapp.ui.common.plural

@Composable
fun SearchRoute(categoryId: String?, onOpenItem: (String) -> Unit, onBack: (() -> Unit)?) {
    val viewModel = hiltViewModel<SearchViewModel, SearchViewModel.Factory>(creationCallback = { it.create(categoryId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(
        state, onBack, onOpenItem, viewModel::onQuery, viewModel::onCategory, viewModel::onSort,
        viewModel::clear, viewModel::toggleFavorite,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    state: SearchUiState,
    onBack: (() -> Unit)?,
    onOpenItem: (String) -> Unit,
    onQuery: (String) -> Unit,
    onCategory: (String?) -> Unit,
    onSort: (SortOrder) -> Unit,
    onClear: () -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    val focus = LocalFocusManager.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (onBack != null) state.categoryName ?: "Categoria" else "Buscar") },
                navigationIcon = { if (onBack != null) BackButton(onBack) },
                actions = { SortMenu(state.sort, onSort) },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            TextField(
                value = state.query, onValueChange = onQuery,
                placeholder = { Text("O que você precisa?") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Outlined.Close, "Limpar busca") }
                },
                singleLine = true, shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.screen),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                items(state.categories, key = { it.id }) { cat ->
                    val selected = state.categoryId == cat.id
                    FilterChip(
                        selected = selected, onClick = { onCategory(cat.id) }, label = { Text(cat.name) },
                        leadingIcon = {
                            Icon(if (selected) Icons.Outlined.Check else categoryIcon(cat.iconKey), null, Modifier.size(FilterChipDefaults.IconSize))
                        },
                        modifier = Modifier.height(Spacing.touchTarget - 8.dp),
                    )
                }
            }
            Text(
                if (state.loading) "" else plural(state.results.size, "objeto encontrado", "objetos encontrados"),
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.screen).semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (!state.loading && state.results.isEmpty()) {
                EmptyState(
                    Icons.Outlined.SearchOff,
                    if (state.query.isBlank()) "Nada nessa categoria ainda" else "Nada encontrado para “${state.query.trim()}”",
                    "Tente outra palavra ou tire os filtros.",
                    actionLabel = if (state.hasFilters && onBack == null) "Limpar Filtros" else null,
                    onAction = onClear,
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 164.dp),
                    contentPadding = PaddingValues(start = Spacing.sm, end = Spacing.sm, top = Spacing.sm, bottom = padding.calculateBottomPadding() + Spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.results, key = { it.item.id }) { card ->
                        ItemGridCard(card, onClick = { onOpenItem(card.item.id) }, onToggleFavorite = { onToggleFavorite(card.item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SortMenu(current: SortOrder, onSort: (SortOrder) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.AutoMirrored.Outlined.Sort, "Ordenar: ${current.label}") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(order.label) },
                    leadingIcon = { if (order == current) Icon(Icons.Outlined.Check, null) else Box(Modifier.size(24.dp)) },
                    onClick = { onSort(order); open = false },
                )
            }
        }
    }
}
