package com.example.vaivoltaapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.data.local.CategoryEntity
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.VaiEVoltaTheme
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.ui.common.ItemGridCard
import com.example.vaivoltaapp.ui.common.categoryIcon

@Composable
fun HomeRoute(
    onOpenItem: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onSearch: () -> Unit,
    onPublish: () -> Unit,
    onOpenLoans: () -> Unit,
    onOpenLoan: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state, onOpenItem, onOpenCategory, onSearch, onPublish, onOpenLoan, viewModel::toggleFavorite)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenItem: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onSearch: () -> Unit,
    onPublish: () -> Unit,
    onOpenLoan: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    val scroll = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(if (state.firstName.isBlank()) "Vai&Volta" else "Olá, ${state.firstName}") },
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onPublish, icon = { Icon(Icons.Outlined.Add, null) }, text = { Text("Anunciar Objeto") },
                expanded = !scroll.state.collapsedFraction.let { it > 0.5f },
            )
        },
    ) { padding ->
        if (state.loading) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 164.dp),
            contentPadding = PaddingValues(start = Spacing.sm, end = Spacing.sm, top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 88.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "search", contentType = "search") {
                SearchEntry(onSearch, Modifier.padding(horizontal = Spacing.sm))
            }
            if (state.attention.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "attention-title", contentType = "title") { Title("Para resolver agora") }
                items(state.attention, key = { "att-" + it.loanId }, span = { GridItemSpan(maxLineSpan) }, contentType = { "attention" }) {
                    AttentionRow(it, onClick = { onOpenLoan(it.loanId) }, modifier = Modifier.padding(horizontal = Spacing.sm))
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }, key = "cat-title", contentType = "title") { Title("Categorias") }
            item(span = { GridItemSpan(maxLineSpan) }, key = "categories", contentType = "categories") {
                CategoryRow(state.categories, onOpenCategory)
            }
            item(span = { GridItemSpan(maxLineSpan) }, key = "recent-title", contentType = "title") { Title("Novidades perto de você") }
            if (state.recent.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                    EmptyState(Icons.Outlined.Inventory2, "Nenhum objeto anunciado ainda", "Seja a primeira pessoa a anunciar algo na sua região.", actionLabel = "Anunciar Objeto", onAction = onPublish)
                }
            }
            items(state.recent, key = { it.item.id }, contentType = { "item" }) { card ->
                ItemGridCard(card, onClick = { onOpenItem(card.item.id) }, onToggleFavorite = { onToggleFavorite(card.item.id) })
            }
        }
    }
}

@Composable
private fun Title(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = Spacing.sm, top = Spacing.lg, bottom = Spacing.xs).semantics { heading() },
    )
}

@Composable
private fun SearchEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth().height(56.dp),
    ) {
        Row(Modifier.padding(horizontal = Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Buscar furadeira, barraca, projetor…", style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = Spacing.md),
            )
        }
    }
}

@Composable
private fun AttentionRow(a: Attention, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick, shape = RoundedCornerShape(Radius.card),
        color = if (a.urgent) c.errorContainer else c.tertiaryContainer,
        contentColor = if (a.urgent) c.onErrorContainer else c.onTertiaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (a.urgent) Icons.Outlined.WarningAmber else Icons.Outlined.NotificationsActive, null)
            Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                Text(a.title, style = MaterialTheme.typography.titleSmall)
                Text(a.detail, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
        }
    }
}

@Composable
private fun CategoryRow(categories: List<CategoryEntity>, onOpen: (String) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        items(categories, key = { it.id }) { cat ->
            AssistChip(
                onClick = { onOpen(cat.id) },
                label = { Text(cat.name) },
                leadingIcon = { Icon(categoryIcon(cat.iconKey), null, Modifier.size(AssistChipDefaults.IconSize)) },
                modifier = Modifier.height(Spacing.touchTarget),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() = VaiEVoltaTheme {
    HomeScreen(
        HomeUiState(
            loading = false, firstName = "Conta",
            categories = listOf(CategoryEntity("1", "Ferramentas", "tools", 0), CategoryEntity("2", "Eletrônicos", "electronics", 1)),
            attention = listOf(Attention("l", "Devolva Serra tico-tico", "Atrasado há 2 dias. A multa já está correndo.", true)),
        ),
        {}, {}, {}, {}, {}, {},
    )
}
