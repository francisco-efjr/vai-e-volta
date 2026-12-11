package com.example.vaivoltaapp.ui.loan

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.VvTheme
import com.example.vaivoltaapp.designsystem.component.Avatar
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.designsystem.component.ItemThumbnail
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.designsystem.component.LoanBadge
import com.example.vaivoltaapp.designsystem.component.LoanStatusBadge
import com.example.vaivoltaapp.designsystem.component.SectionTitle
import com.example.vaivoltaapp.designsystem.component.badgeFor
import com.example.vaivoltaapp.designsystem.tabular
import com.example.vaivoltaapp.domain.LoanAction
import com.example.vaivoltaapp.domain.LoanStatus
import com.example.vaivoltaapp.domain.Role as LoanRole
import com.example.vaivoltaapp.domain.formatBrl
import com.example.vaivoltaapp.ui.common.epochDayLong
import com.example.vaivoltaapp.ui.common.millisDateTime
import com.example.vaivoltaapp.ui.common.plural

@Composable
fun LoanDetailRoute(loanId: String, onBack: () -> Unit, onOpenItem: (String) -> Unit, onChat: () -> Unit) {
    val viewModel = hiltViewModel<LoanDetailViewModel, LoanDetailViewModel.Factory>(creationCallback = { it.create(loanId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoanDetailScreen(state, onBack, onOpenItem, onChat, viewModel::perform, viewModel::review)
}

private fun LoanAction.label(status: LoanStatus? = null) = when (this) {
    LoanAction.APPROVE -> "Aprovar Pedido"
    LoanAction.DECLINE -> "Recusar Pedido"
    LoanAction.CANCEL -> if (status == LoanStatus.REQUESTED) "Cancelar Pedido" else "Cancelar Empréstimo"
    LoanAction.HAND_OVER -> "Confirmar Entrega"
    LoanAction.RETURN -> "Confirmar Devolução"
}

private val LoanAction.destructive get() = this == LoanAction.DECLINE || this == LoanAction.CANCEL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanDetailScreen(
    state: LoanDetailUiState,
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
    onChat: () -> Unit,
    onAction: (LoanAction) -> Unit,
    onReview: (Int, String) -> Unit,
) {
    var confirm by rememberSaveable { mutableStateOf<LoanAction?>(null) }
    Scaffold(topBar = { TopAppBar(title = { Text("Empréstimo") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        val card = state.card
        if (state.loading) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        if (card == null) { EmptyState(Icons.Outlined.SearchOff, "Empréstimo não encontrado", "Ele pode ter sido removido.", Modifier.padding(padding)); return@Scaffold }
        val loan = card.loan
        val badge = badgeFor(loan.status, loan.endEpochDay, state.today)
        val quote = state.quote!!
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())) {
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "Abrir anúncio") { onOpenItem(loan.itemId) }
                    .padding(horizontal = Spacing.screen, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ItemThumbnail(card.itemPhotos.firstOrNull(), card.categoryIconKey, Modifier.size(72.dp))
                Column(Modifier.padding(start = Spacing.md).weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(card.itemTitle, style = MaterialTheme.typography.titleLarge)
                    LoanStatusBadge(badge)
                }
            }
            Text(
                hint(state, badge), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm),
            )
            if (state.error != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(Radius.field),
                    modifier = Modifier.padding(horizontal = Spacing.screen).fillMaxWidth().semantics { liveRegion = LiveRegionMode.Assertive },
                ) { Text(state.error, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(Spacing.md)) }
            }

            if (state.actions.isNotEmpty()) {
                Column(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    state.actions.forEach { action ->
                        val busy = state.working == action
                        val content: @Composable () -> Unit = {
                            if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(action.label(loan.status))
                        }
                        val mod = Modifier.fillMaxWidth().height(Spacing.touchTarget + 4.dp)
                        when {
                            action.destructive -> OutlinedButton(
                                onClick = { confirm = action }, enabled = state.working == null, modifier = mod,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            ) { content() }
                            action == LoanAction.APPROVE || action == LoanAction.HAND_OVER ->
                                Button(onClick = { onAction(action) }, enabled = state.working == null, modifier = mod) { content() }
                            else -> Button(onClick = { confirm = action }, enabled = state.working == null, modifier = mod) { content() }
                        }
                    }
                }
            }

            SectionTitle("Andamento")
            Timeline(state)

            SectionTitle("Valores")
            Column(Modifier.padding(horizontal = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                PriceLine("${plural(quote.days, "diária", "diárias")} × ${quote.dailyPriceCents.formatBrl()}", quote.rentalCents.formatBrl())
                if (quote.lateDays > 0) {
                    PriceLine(
                        "${plural(quote.lateDays, "dia", "dias")} de atraso × ${quote.lateFeeCents.formatBrl()}",
                        quote.fineCents.formatBrl(), color = MaterialTheme.colorScheme.error,
                    )
                }
                HorizontalDivider()
                PriceLine(if (loan.status == LoanStatus.ACTIVE) "Total até hoje" else "Total", quote.totalCents.formatBrl(), bold = true)
                if (quote.lateDays == 0 && loan.status.isOpen) {
                    Text(
                        "Se atrasar, a multa é ${quote.lateFeeCents.formatBrl()} por dia.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SectionTitle(if (state.role == LoanRole.OWNER) "Quem pegou" else "Quem emprestou")
            Contact(state.otherName, state.otherPhone, card.messageCount, onChat)

            if (state.canReview) ReviewForm(card.itemTitle, onReview)
            state.myReview?.let { r ->
                SectionTitle("Sua avaliação")
                Column(Modifier.padding(horizontal = Spacing.screen)) {
                    Row(Modifier.semantics(mergeDescendants = true) { contentDescription = "Nota ${r.rating} de 5" }) {
                        repeat(5) { i -> Icon(Icons.Rounded.Star, null, Modifier.size(20.dp), tint = if (i < r.rating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant) }
                    }
                    if (r.comment.isNotBlank()) Text(r.comment, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(Spacing.xxl))
        }
        confirm?.let { action ->
            ConfirmDialog(action, state, onDismiss = { confirm = null }, onConfirm = { confirm = null; onAction(action) })
        }
    }
}

private fun hint(s: LoanDetailUiState, badge: LoanBadge): String {
    val other = s.otherName.substringBefore(' ')
    val owner = s.role == LoanRole.OWNER
    val l = s.card!!.loan
    return when (badge) {
        LoanBadge.REQUESTED -> if (owner) "$other quer pegar emprestado. Aprove se o objeto estiver livre nessas datas." else "Pedido enviado. Agora é com $other: você vê a resposta aqui."
        LoanBadge.APPROVED -> if (owner) "Combine a entrega pelo chat e confirme quando entregar." else "$other aprovou. Combine a retirada pelo chat."
        LoanBadge.ACTIVE -> if (owner) "O objeto está com $other até ${l.endEpochDay.epochDayLong()}. Confirme quando receber de volta." else "Devolva até ${l.endEpochDay.epochDayLong()}. $other confirma quando receber."
        LoanBadge.OVERDUE -> if (owner) "$other passou da data combinada. A multa está correndo." else "A devolução era em ${l.endEpochDay.epochDayLong()}. Devolva o quanto antes: a multa conta por dia."
        LoanBadge.RETURNED -> if (owner) "Objeto devolvido. Empréstimo encerrado." else "Objeto devolvido. Conte como foi para ajudar outras pessoas."
        LoanBadge.DECLINED -> if (owner) "Você recusou este pedido." else "$other não pôde emprestar nessas datas. Tente outras datas ou outro objeto."
        LoanBadge.CANCELLED -> "Este empréstimo foi cancelado."
    }
}

@Composable
private fun Timeline(state: LoanDetailUiState) {
    val l = state.card!!.loan
    data class Step(val label: String, val detail: String?, val done: Boolean)
    val steps = buildList {
        add(Step("Pedido feito", l.requestedAt.millisDateTime(), true))
        when (l.status) {
            LoanStatus.DECLINED -> add(Step("Pedido recusado", l.closedAt?.millisDateTime(), true))
            LoanStatus.CANCELLED -> add(Step("Cancelado", l.closedAt?.millisDateTime(), true))
            else -> {
                add(Step("Aprovado", l.approvedAt?.millisDateTime(), l.approvedAt != null))
                add(Step("Retirada", l.handedOverAt?.millisDateTime() ?: "Previsto para ${l.startEpochDay.epochDayLong()}", l.handedOverAt != null))
                add(Step("Devolução", l.returnedAt?.millisDateTime() ?: "Combinado para ${l.endEpochDay.epochDayLong()}", l.returnedAt != null))
            }
        }
    }
    Column(Modifier.padding(horizontal = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        steps.forEach { step ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "${step.label}, ${if (step.done) "concluído" else "pendente"}${step.detail?.let { ", $it" } ?: ""}"
                },
            ) {
                Icon(
                    if (step.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked, null,
                    tint = if (step.done) VvTheme.status.success else MaterialTheme.colorScheme.outline,
                )
                Column(Modifier.padding(start = Spacing.md)) {
                    Text(step.label, style = MaterialTheme.typography.titleSmall, color = if (step.done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                    step.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
private fun Contact(name: String, phone: String, messages: Int, onChat: () -> Unit) {
    val context = LocalContext.current
    // Nome e telefone numa linha, ações embaixo: aguenta fonte grande sem quebrar o número.
    Column(Modifier.padding(horizontal = Spacing.screen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name, null, size = 48.dp)
            Column(Modifier.weight(1f).padding(start = Spacing.md)) {
                Text(name, style = MaterialTheme.typography.titleSmall)
                Text(phone, style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = false)
            }
        }
        Row(Modifier.padding(top = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FilledTonalButton(onClick = onChat, modifier = Modifier.weight(1f).heightIn(min = Spacing.touchTarget)) {
                Icon(Icons.AutoMirrored.Outlined.Chat, null, Modifier.size(18.dp))
                Text(if (messages > 0) "Conversa ($messages)" else "Conversar", modifier = Modifier.padding(start = Spacing.sm))
            }
            OutlinedButton(onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, ("tel:" + phone.filter { it.isDigit() }).toUri())) }
            }, modifier = Modifier.weight(1f).heightIn(min = Spacing.touchTarget)) {
                Icon(Icons.Outlined.Call, null, Modifier.size(18.dp))
                Text("Ligar", modifier = Modifier.padding(start = Spacing.sm))
            }
        }
    }
}

@Composable
private fun ReviewForm(itemTitle: String, onReview: (Int, String) -> Unit) {
    var rating by rememberSaveable { mutableIntStateOf(0) }
    var comment by rememberSaveable { mutableStateOf("") }
    SectionTitle("Avalie o $itemTitle")
    Column(Modifier.padding(horizontal = Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.selectableGroup()) {
            (1..5).forEach { n ->
                IconButton(
                    onClick = { rating = n },
                    modifier = Modifier.selectable(selected = rating == n, role = Role.RadioButton, onClick = { rating = n })
                        .semantics { contentDescription = "$n de 5" },
                ) {
                    Icon(if (n <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(32.dp))
                }
            }
        }
        OutlinedTextField(
            comment, { comment = it.take(300) }, label = { Text("Comentário (opcional)") }, minLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { onReview(rating, comment) }, enabled = rating > 0, modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget)) {
            Text(if (rating == 0) "Escolha uma Nota" else "Enviar Avaliação")
        }
    }
}

@Composable
private fun ConfirmDialog(action: LoanAction, state: LoanDetailUiState, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val other = state.otherName.substringBefore(' ')
    val total = state.quote?.totalCents?.formatBrl().orEmpty()
    val (title, text, confirmLabel) = when (action) {
        LoanAction.DECLINE -> Triple("Recusar o pedido de $other?", "$other recebe o aviso e pode pedir outras datas.", "Recusar")
        LoanAction.CANCEL -> Triple("${action.label(state.card?.loan?.status)}?", "As datas voltam a ficar livres. Isso não pode ser desfeito.", action.label(state.card?.loan?.status))
        LoanAction.RETURN -> Triple("Confirmar a devolução?", "Confira se o objeto voltou em bom estado. O total fica em $total e o empréstimo é encerrado.", "Confirmar")
        else -> Triple(action.label(), "", "Confirmar")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = if (action.destructive) ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error) else ButtonDefaults.textButtonColors(),
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Voltar") } },
    )
}
