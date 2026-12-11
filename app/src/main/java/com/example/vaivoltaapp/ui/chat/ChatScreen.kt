package com.example.vaivoltaapp.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.local.LoanCard
import com.example.vaivoltaapp.data.local.MessageEntity
import com.example.vaivoltaapp.data.repository.LoanException
import com.example.vaivoltaapp.data.repository.LoanRepository
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.ui.CurrentUser
import com.example.vaivoltaapp.ui.common.millisDateTime
import com.example.vaivoltaapp.ui.common.millisTime
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatUiState(
    val loading: Boolean = true,
    val me: String = "",
    val loan: LoanCard? = null,
    val messages: List<MessageEntity> = emptyList(),
    val error: String? = null,
) {
    val otherName: String get() = loan?.let { if (it.loan.ownerId == me) it.borrowerName else it.ownerName }.orEmpty()
}

/** Conversa local por empréstimo. As mensagens ficam no Room; não há envio pela rede. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = ChatViewModel.Factory::class)
class ChatViewModel @AssistedInject constructor(
    @Assisted private val loanId: String,
    private val currentUser: CurrentUser,
    private val loans: LoanRepository,
) : ViewModel() {
    @AssistedFactory interface Factory { fun create(loanId: String): ChatViewModel }

    private val error = MutableStateFlow<String?>(null)

    val state: StateFlow<ChatUiState> = currentUser.id.flatMapLatest { uid ->
        combine(loans.loan(loanId), loans.messages(loanId), error) { loan, msgs, err -> ChatUiState(false, uid, loan, msgs, err) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChatUiState())

    fun send(text: String) = viewModelScope.launch {
        error.value = try { loans.sendMessage(loanId, currentUser.get(), text); null } catch (e: LoanException) { e.message }
    }
}

@Composable
fun ChatRoute(loanId: String, onBack: () -> Unit) {
    val viewModel = hiltViewModel<ChatViewModel, ChatViewModel.Factory>(creationCallback = { it.create(loanId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChatScreen(state, onBack, viewModel::send)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(state: ChatUiState, onBack: () -> Unit, onSend: (String) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    LaunchedEffect(state.messages.size) { if (state.messages.isNotEmpty()) list.animateScrollToItem(0) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.otherName, style = MaterialTheme.typography.titleMedium)
                        state.loan?.let { Text(it.itemTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                },
                navigationIcon = { BackButton(onBack) },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 2.dp) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        draft, { draft = it.take(1000) }, placeholder = { Text("Escreva uma mensagem") },
                        maxLines = 4, shape = RoundedCornerShape(24.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.weight(1f),
                    )
                    FilledIconButton(
                        onClick = { onSend(draft); draft = "" }, enabled = draft.isNotBlank(),
                        modifier = Modifier.padding(start = Spacing.sm),
                    ) { Icon(Icons.AutoMirrored.Rounded.Send, "Enviar mensagem") }
                }
            }
        },
    ) { padding ->
        if (!state.loading && state.messages.none { !it.system }) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.AutoMirrored.Outlined.Chat, "Nenhuma mensagem ainda", "Combine horário e local de retirada e devolução por aqui.")
            }
            return@Scaffold
        }
        LazyColumn(
            state = list, reverseLayout = true, modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            items(state.messages.asReversed(), key = { it.id }) { m ->
                when {
                    m.system -> SystemLine(m)
                    else -> Bubble(m, mine = m.senderId == state.me, otherName = state.otherName)
                }
            }
        }
    }
}

@Composable
private fun SystemLine(m: MessageEntity) {
    Text(
        "${m.text} · ${m.sentAt.millisDateTime()}", style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.sm),
    )
}

@Composable
private fun Bubble(m: MessageEntity, mine: Boolean, otherName: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Surface(
            color = if (mine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (mine) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(
                topStart = Radius.card, topEnd = Radius.card,
                bottomStart = if (mine) Radius.card else Spacing.xs, bottomEnd = if (mine) Spacing.xs else Radius.card,
            ),
            modifier = Modifier.widthIn(max = 300.dp).semantics(mergeDescendants = true) {
                contentDescription = "${if (mine) "Você" else otherName}, ${m.sentAt.millisTime()}: ${m.text}"
            },
        ) {
            Column(Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)) {
                Text(m.text, style = MaterialTheme.typography.bodyLarge)
                Text(
                    m.sentAt.millisTime(), style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}
