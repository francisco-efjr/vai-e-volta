package com.example.vaivoltaapp.ui.loan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.data.local.LoanCard
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.designsystem.component.ItemThumbnail
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.designsystem.component.LoanStatusBadge
import com.example.vaivoltaapp.designsystem.component.badgeFor
import com.example.vaivoltaapp.designsystem.tabular
import com.example.vaivoltaapp.ui.common.dateRange

@Composable
fun LoansRoute(onOpenLoan: (String) -> Unit, onExplore: () -> Unit, viewModel: LoansViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoansScreen(state, viewModel::select, onOpenLoan, onExplore)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoansScreen(state: LoansUiState, onTab: (LoansTab) -> Unit, onOpenLoan: (String) -> Unit, onExplore: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Empréstimos") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Spacing.screen)) {
                LoansTab.entries.forEachIndexed { i, tab ->
                    SegmentedButton(
                        selected = state.tab == tab, onClick = { onTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(i, LoansTab.entries.size),
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tab.label)
                                if (tab == LoansTab.LENT && state.pendingLent > 0) {
                                    Badge(Modifier.padding(start = Spacing.xs)) { Text("${state.pendingLent}") }
                                }
                            }
                        },
                    )
                }
            }
            if (state.loading) { LoadingState(); return@Column }
            val list = if (state.tab == LoansTab.BORROWED) state.borrowed else state.lent
            if (list.isEmpty()) {
                if (state.tab == LoansTab.BORROWED) {
                    EmptyState(Icons.Outlined.TravelExplore, "Você ainda não pegou nada emprestado", "Encontre o que precisa e peça por alguns dias.", actionLabel = "Explorar Objetos", onAction = onExplore)
                } else {
                    EmptyState(Icons.Outlined.Inventory2, "Nenhum pedido ainda", "Quando alguém pedir um objeto seu, o pedido aparece aqui.")
                }
                return@Column
            }
            LazyColumn(contentPadding = PaddingValues(top = Spacing.sm, bottom = padding.calculateBottomPadding() + Spacing.lg)) {
                items(list, key = { it.loan.id }) { card ->
                    LoanRow(card, otherName = if (state.tab == LoansTab.BORROWED) card.ownerName else card.borrowerName, today = state.today) { onOpenLoan(card.loan.id) }
                    HorizontalDivider(Modifier.padding(start = Spacing.screen + 64.dp + Spacing.md))
                }
            }
        }
    }
}

@Composable
private fun LoanRow(card: LoanCard, otherName: String, today: Long, onClick: () -> Unit) {
    val l = card.loan
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "Abrir empréstimo", onClick = onClick)
            .padding(horizontal = Spacing.screen, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemThumbnail(card.itemPhotos.firstOrNull(), card.categoryIconKey, Modifier.size(64.dp), iconSize = 28.dp)
        Column(Modifier.weight(1f).padding(start = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
            Text(card.itemTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "$otherName · ${dateRange(l.startEpochDay, l.endEpochDay)}",
                style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                LoanStatusBadge(badgeFor(l.status, l.endEpochDay, today))
                if (card.messageCount > 0) {
                    Icon(Icons.AutoMirrored.Outlined.Chat, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${card.messageCount}", style = MaterialTheme.typography.labelMedium.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
