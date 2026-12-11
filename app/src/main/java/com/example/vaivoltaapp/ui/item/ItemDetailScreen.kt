package com.example.vaivoltaapp.ui.item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.Avatar
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.designsystem.component.ItemThumbnail
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.designsystem.component.RatingLabel
import com.example.vaivoltaapp.designsystem.component.SectionTitle
import com.example.vaivoltaapp.designsystem.tabular
import com.example.vaivoltaapp.domain.formatBrl
import com.example.vaivoltaapp.ui.common.dateRange
import com.example.vaivoltaapp.ui.common.millisDateTime

@Composable
fun ItemDetailRoute(
    itemId: String,
    onBack: () -> Unit,
    onRequest: () -> Unit,
    onOpenLoan: (String) -> Unit,
    onEdit: () -> Unit,
) {
    val viewModel = hiltViewModel<ItemDetailViewModel, ItemDetailViewModel.Factory>(creationCallback = { it.create(itemId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    ItemDetailScreen(state, onBack, onRequest, onOpenLoan, onEdit, viewModel::toggleFavorite, viewModel::setActive)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    state: ItemDetailUiState,
    onBack: () -> Unit,
    onRequest: () -> Unit,
    onOpenLoan: (String) -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSetActive: (Boolean) -> Unit,
) {
    val card = state.card
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { OnPhoto { BackButton(onBack) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    if (card != null && !state.isOwner) {
                        OnPhoto { IconToggleButton(
                            checked = card.isFavorite, onCheckedChange = { onToggleFavorite() },
                            modifier = Modifier.semantics {
                                contentDescription = "Favoritar"
                                stateDescription = if (card.isFavorite) "Nos favoritos" else "Fora dos favoritos"
                            },
                        ) {
                            Icon(
                                if (card.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null,
                                tint = if (card.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        } }
                    }
                    if (state.isOwner) {
                        OnPhoto { androidx.compose.material3.IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, "Editar anúncio") } }
                    }
                },
            )
        },
        bottomBar = {
            if (card != null) {
                Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                    Row(
                        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.screen, vertical = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(card.item.dailyPriceCents.formatBrl(), style = MaterialTheme.typography.titleLarge.tabular.copy(fontWeight = FontWeight.Bold))
                                Text(" /dia", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "Multa de ${card.item.lateFeeCents.formatBrl()} por dia de atraso",
                                style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        when {
                            state.isOwner -> Unit
                            state.myOpenLoan != null -> OutlinedButton(onClick = { onOpenLoan(state.myOpenLoan.id) }, modifier = Modifier.height(Spacing.touchTarget)) { Text("Ver Meu Pedido") }
                            !card.item.active -> Text("Anúncio pausado", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            else -> Button(onClick = onRequest, modifier = Modifier.height(Spacing.touchTarget)) { Text("Pedir Emprestado") }
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.loading -> LoadingState()
            card == null -> EmptyState(Icons.Outlined.SearchOff, "Anúncio não encontrado", "Ele pode ter sido removido pelo dono.", actionLabel = "Voltar", onAction = onBack)
            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = padding.calculateBottomPadding())) {
                Gallery(card.item.photos, card.categoryIconKey)
                Column(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(card.categoryName.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(card.item.title, style = MaterialTheme.typography.headlineMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                        RatingLabel(card.rating, card.reviewCount)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(card.item.city, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (state.isOwner) OwnerControls(card.item.active, card.item.viewCount, onSetActive)
                    Text(card.item.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = Spacing.md))
                }
                if (state.booked.isNotEmpty()) {
                    SectionTitle("Datas já reservadas")
                    Column(Modifier.padding(horizontal = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        state.booked.forEach {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(dateRange(it.startEpochDay, it.endEpochDay), style = MaterialTheme.typography.bodyMedium.tabular, modifier = Modifier.padding(start = Spacing.sm))
                            }
                        }
                    }
                }
                if (!state.isOwner) {
                    SectionTitle("Quem empresta")
                    Row(Modifier.padding(horizontal = Spacing.screen), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(card.ownerName, null, size = 48.dp)
                        Column(Modifier.padding(start = Spacing.md)) {
                            Text(card.ownerName, style = MaterialTheme.typography.titleSmall)
                            Text(card.item.city, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                SectionTitle("Avaliações")
                if (state.reviews.isEmpty()) {
                    Text(
                        "Ninguém avaliou ainda. A avaliação aparece depois da primeira devolução.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Spacing.screen),
                    )
                }
                state.reviews.forEachIndexed { i, r ->
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm))
                    Column(Modifier.padding(horizontal = Spacing.screen).semantics(mergeDescendants = true) {}) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.authorName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Stars(r.review.rating)
                        }
                        if (r.review.comment.isNotBlank()) Text(r.review.comment, style = MaterialTheme.typography.bodyMedium)
                        Text(r.review.createdAt.millisDateTime(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.height(Spacing.xl))
            }
        }
    }
}

@Composable
private fun Gallery(photos: List<String>, iconKey: String) {
    if (photos.size <= 1) {
        ItemThumbnail(photos.firstOrNull(), iconKey, Modifier.fillMaxWidth().aspectRatio(4f / 3f), RoundedCornerShape(0.dp), iconSize = 72.dp)
        return
    }
    val pager = rememberPagerState { photos.size }
    Box {
        HorizontalPager(pager, Modifier.fillMaxWidth().aspectRatio(4f / 3f)) { page ->
            ItemThumbnail(photos[page], iconKey, Modifier.fillMaxSize(), RoundedCornerShape(0.dp))
        }
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.85f), shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomEnd).padding(Spacing.md),
        ) {
            Text(
                "${pager.currentPage + 1} de ${photos.size}", style = MaterialTheme.typography.labelMedium.tabular,
                color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
            )
        }
    }
}

@Composable
private fun OwnerControls(active: Boolean, views: Int, onSetActive: (Boolean) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(top = Spacing.md)) {
        Row(
            Modifier.fillMaxWidth()
                .toggleable(value = active, role = Role.Switch, onValueChange = onSetActive)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(if (active) "Anúncio ativo" else "Anúncio pausado", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (active) "Aparece na busca. ${com.example.vaivoltaapp.ui.common.plural(views, "visualização", "visualizações")}." else "Ninguém consegue pedir enquanto estiver pausado.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = active, onCheckedChange = null)
        }
    }
}

@Composable
internal fun Stars(rating: Int) {
    Row(Modifier.semantics(mergeDescendants = true) { contentDescription = "Nota $rating de 5" }) {
        repeat(5) { i ->
            Icon(
                Icons.Rounded.Star, null, Modifier.size(16.dp),
                tint = if (i < rating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

/** Fundo de superfície atrás dos botões que ficam sobre a foto: garante contraste com qualquer imagem. */
@Composable
private fun OnPhoto(content: @Composable () -> Unit) {
    Surface(
        shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = Modifier.padding(horizontal = Spacing.xs),
    ) { content() }
}
