package com.example.vaivoltaapp.ui.loan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.designsystem.component.ItemThumbnail
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.designsystem.tabular
import com.example.vaivoltaapp.domain.LoanQuote
import com.example.vaivoltaapp.domain.formatBrl
import com.example.vaivoltaapp.ui.common.dateRange
import com.example.vaivoltaapp.ui.common.plural
import java.time.LocalDate

private const val DAY_MS = 86_400_000L

@Composable
fun RequestLoanRoute(itemId: String, onBack: () -> Unit, onRequested: (String) -> Unit) {
    val viewModel = hiltViewModel<RequestLoanViewModel, RequestLoanViewModel.Factory>(creationCallback = { it.create(itemId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.requested.collect(onRequested) }
    RequestLoanScreen(state, onBack, viewModel::onDates, viewModel::onMessage, viewModel::send)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestLoanScreen(
    state: RequestLoanUiState,
    onBack: () -> Unit,
    onDates: (Long?, Long?) -> Unit,
    onMessage: (String) -> Unit,
    onSend: () -> Unit,
) {
    var step by rememberSaveable { mutableStateOf(0) }
    // Voltar do sistema no passo 2 volta ao calendário, igual à seta da barra.
    BackHandler(enabled = step == 1) { step = 0 }
    val current by rememberUpdatedState(state)
    val selectable = remember {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = current.isSelectable(utcTimeMillis / DAY_MS)
            override fun isSelectableYear(year: Int) = year >= LocalDate.now().year
        }
    }
    val picker = rememberDateRangePickerState(selectableDates = selectable)
    LaunchedEffect(picker.selectedStartDateMillis, picker.selectedEndDateMillis) {
        onDates(picker.selectedStartDateMillis?.div(DAY_MS), picker.selectedEndDateMillis?.div(DAY_MS))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (step == 0) "Quando você precisa?" else "Revisar pedido") },
                navigationIcon = { BackButton { if (step == 1) step = 0 else onBack() } },
            )
        },
        bottomBar = {
            val quote = state.quote
            if (state.item != null) {
                Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = Spacing.screen, vertical = Spacing.md)) {
                        if (state.error != null) {
                            Text(
                                state.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = Spacing.sm).semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                                if (quote == null) {
                                    Text("Escolha as datas", style = MaterialTheme.typography.titleMedium)
                                    Text("Toque no dia da retirada e depois no da devolução.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    Text(quote.totalCents.formatBrl(), style = MaterialTheme.typography.titleLarge.tabular.copy(fontWeight = FontWeight.Bold))
                                    Text(plural(quote.days, "diária", "diárias") + " · " + dateRange(state.start!!, state.end ?: state.start), style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (step == 0) {
                                Button(onClick = { step = 1 }, enabled = quote != null && state.clash == null, modifier = Modifier.height(Spacing.touchTarget)) { Text("Continuar") }
                            } else {
                                Button(onClick = onSend, enabled = !state.sending, modifier = Modifier.height(Spacing.touchTarget)) {
                                    if (state.sending) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Enviar Pedido")
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.item == null -> EmptyState(Icons.Outlined.SearchOff, "Anúncio não encontrado", "Ele pode ter sido removido.", Modifier.padding(padding))
            step == 0 -> Column(Modifier.fillMaxSize().padding(padding)) {
                if (state.clash != null) {
                    Text(
                        "Essas datas cruzam com uma reserva de ${dateRange(state.clash!!.startEpochDay, state.clash!!.endEpochDay)}. Escolha outro período.",
                        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                DateRangePicker(state = picker, title = null, showModeToggle = true, modifier = Modifier.weight(1f))
            }
            else -> ReviewStep(state, state.quote!!, onMessage, onChangeDates = { step = 0 }, Modifier.padding(padding))
        }
    }
}

@Composable
private fun ReviewStep(state: RequestLoanUiState, quote: LoanQuote, onMessage: (String) -> Unit, onChangeDates: () -> Unit, modifier: Modifier) {
    val item = state.item!!
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.screen),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ItemThumbnail(item.item.photos.firstOrNull(), item.categoryIconKey, Modifier.size(64.dp), iconSize = 28.dp)
            Column(Modifier.padding(start = Spacing.md).weight(1f)) {
                Text(item.item.title, style = MaterialTheme.typography.titleMedium)
                Text("de ${item.ownerName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(Radius.card)) {
            Column(Modifier.fillMaxWidth().padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Período", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(dateRange(state.start!!, state.end ?: state.start), style = MaterialTheme.typography.titleSmall.tabular)
                    }
                    TextButton(onClick = onChangeDates) { Text("Alterar Datas") }
                }
                HorizontalDivider()
                PriceLine("${plural(quote.days, "diária", "diárias")} × ${quote.dailyPriceCents.formatBrl()}", quote.rentalCents.formatBrl())
                PriceLine("Total", quote.totalCents.formatBrl(), bold = true)
                Text(
                    "Se a devolução atrasar, a multa é ${item.item.lateFeeCents.formatBrl()} por dia. O pagamento é combinado direto com ${item.ownerName.substringBefore(' ')}.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        OutlinedTextField(
            value = state.message, onValueChange = onMessage, minLines = 3,
            label = { Text("Mensagem para ${item.ownerName.substringBefore(' ')} (opcional)") },
            placeholder = { Text("Ex.: preciso para uma reforma no fim de semana.") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun PriceLine(label: String, value: String, bold: Boolean = false, color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified) {
    val style = if (bold) MaterialTheme.typography.titleMedium.tabular else MaterialTheme.typography.bodyMedium.tabular
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Text(label, style = style, color = color, modifier = Modifier.weight(1f))
        Text(value, style = style, color = color)
    }
}
