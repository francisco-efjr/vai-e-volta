package com.example.vaivoltaapp.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.BuildConfig
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.Avatar
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.EmptyState
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.ui.auth.PasswordField
import com.example.vaivoltaapp.ui.common.ItemGridCard

@Composable
fun ProfileRoute(
    onMyItems: () -> Unit,
    onFavorites: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileScreen(state, onMyItems, onFavorites, onEditProfile, onChangePassword, viewModel::setSync, viewModel::signOut)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onMyItems: () -> Unit,
    onFavorites: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onSync: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text("Perfil") }) }) { padding ->
        val user = state.user ?: run { LoadingState(Modifier.padding(padding)); return@Scaffold }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Row(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                Avatar(user.name, user.avatarUri, size = 72.dp)
                Column(Modifier.padding(start = Spacing.lg).weight(1f)) {
                    Text(user.name, style = MaterialTheme.typography.titleLarge)
                    Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(user.city, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (user.bio.isNotBlank()) {
                Text(user.bio, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xs))
            }
            Spacer()
            Entry(Icons.Outlined.Inventory2, "Meus anúncios", "${state.itemCount}", onMyItems)
            Entry(Icons.Outlined.FavoriteBorder, "Favoritos", "${state.favoriteCount}", onFavorites)
            HorizontalDivider(Modifier.padding(vertical = Spacing.sm))
            Entry(Icons.Outlined.Edit, "Editar perfil", null, onEditProfile)
            Entry(Icons.Outlined.Lock, "Alterar senha", null, onChangePassword)
            if (state.syncAvailable) {
                ListItem(
                    headlineContent = { Text("Sincronizar com a nuvem") },
                    supportingContent = { Text("Copia anúncios e empréstimos para o Firebase configurado. Nome, telefone e fotos ficam só no aparelho.") },
                    leadingContent = { Icon(Icons.Outlined.CloudSync, null) },
                    trailingContent = { Switch(checked = state.syncEnabled, onCheckedChange = null) },
                    modifier = Modifier.toggleable(value = state.syncEnabled, role = Role.Switch, onValueChange = onSync),
                )
            }
            HorizontalDivider(Modifier.padding(vertical = Spacing.sm))
            ListItem(
                headlineContent = { Text("Sobre o Vai&Volta") },
                supportingContent = { Text("Versão ${BuildConfig.VERSION_NAME}. Seus dados ficam guardados neste aparelho.") },
                leadingContent = { Icon(Icons.Outlined.Info, null) },
            )
            ListItem(
                headlineContent = { Text("Sair") },
                leadingContent = { Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = MaterialTheme.colorScheme.error) },
                colors = ListItemDefaults.colors(headlineColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.toggleable(value = false, role = Role.Button, onValueChange = { confirmSignOut = true }),
            )
            Spacer()
        }
    }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Sair da conta?") },
            text = { Text("Seus anúncios e conversas continuam salvos neste aparelho. Para voltar, entre com seu e-mail e senha.") },
            confirmButton = { TextButton(onClick = { confirmSignOut = false; onSignOut() }) { Text("Sair") } },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text("Voltar") } },
        )
    }
}

@Composable private fun Spacer() = androidx.compose.foundation.layout.Spacer(Modifier.height(Spacing.md))

@Composable
private fun Entry(icon: ImageVector, title: String, trailing: String?, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        leadingContent = { Icon(icon, null) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                trailing?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.toggleable(value = false, role = Role.Button, onValueChange = { onClick() }),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyItemsRoute(onBack: () -> Unit, onOpenItem: (String) -> Unit, onPublish: () -> Unit, viewModel: MyItemsViewModel = hiltViewModel()) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Meus anúncios") }, navigationIcon = { BackButton(onBack) }) },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = onPublish, icon = { Icon(Icons.Outlined.Add, null) }, text = { Text("Anunciar Objeto") }) },
    ) { padding ->
        val list = items ?: run { LoadingState(Modifier.padding(padding)); return@Scaffold }
        if (list.isEmpty()) {
            EmptyState(Icons.Outlined.Inventory2, "Você ainda não anunciou nada", "Tem algo parado em casa? Anuncie e ganhe com as diárias.", Modifier.padding(padding))
            return@Scaffold
        }
        LazyVerticalGrid(
            GridCells.Adaptive(164.dp), contentPadding = PaddingValues(Spacing.sm, padding.calculateTopPadding(), Spacing.sm, 96.dp),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(list, key = { it.item.id }) { card ->
                Column {
                    ItemGridCard(card, onClick = { onOpenItem(card.item.id) }, onToggleFavorite = null)
                    if (!card.item.active) {
                        Text("Pausado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = Spacing.xs))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesRoute(onBack: () -> Unit, onOpenItem: (String) -> Unit, viewModel: FavoritesViewModel = hiltViewModel()) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Favoritos") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        val list = items ?: run { LoadingState(Modifier.padding(padding)); return@Scaffold }
        if (list.isEmpty()) {
            EmptyState(Icons.Outlined.FavoriteBorder, "Nenhum favorito ainda", "Toque no coração de um anúncio para guardar aqui.", Modifier.padding(padding))
            return@Scaffold
        }
        LazyVerticalGrid(
            GridCells.Adaptive(164.dp), contentPadding = PaddingValues(Spacing.sm, padding.calculateTopPadding(), Spacing.sm, Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(list, key = { it.item.id }) { card ->
                ItemGridCard(card, onClick = { onOpenItem(card.item.id) }, onToggleFavorite = { viewModel.toggle(card.item.id) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileRoute(onBack: () -> Unit, viewModel: EditProfileViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.done.collect { onBack() } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { viewModel.pickAvatar(it) }
    Scaffold(topBar = { TopAppBar(title = { Text("Editar perfil") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        if (state.loading) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        val e = state.showErrors
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = Spacing.md)) {
                Avatar(state.name.ifBlank { "?" }, state.avatar, size = 72.dp)
                TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.padding(start = Spacing.md)) {
                    Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(18.dp))
                    Text("Trocar Foto", modifier = Modifier.padding(start = Spacing.sm))
                }
            }
            OutlinedTextField(state.email, {}, label = { Text("E-mail") }, enabled = false, supportingText = { Text("O e-mail é o seu login e não muda.") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.name, { v -> viewModel.update { copy(name = v) } }, label = { Text("Nome") }, singleLine = true,
                isError = e && state.nameError != null, supportingText = (if (e) state.nameError else null)?.let { { Text(it) } }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.phone, { v -> viewModel.update { copy(phone = v) } }, label = { Text("Telefone com DDD") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                isError = e && state.phoneError != null, supportingText = (if (e) state.phoneError else null)?.let { { Text(it) } }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.city, { v -> viewModel.update { copy(city = v) } }, label = { Text("Cidade") }, singleLine = true,
                isError = e && state.cityError != null, supportingText = (if (e) state.cityError else null)?.let { { Text(it) } }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(state.bio, { v -> viewModel.update { copy(bio = v.take(160)) } }, label = { Text("Sobre você (opcional)") }, minLines = 2,
                supportingText = { Text("${state.bio.length}/160") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = viewModel::save, enabled = !state.saving, modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg).height(Spacing.touchTarget + 8.dp)) {
                if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Salvar Alterações")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordRoute(onBack: () -> Unit, viewModel: ChangePasswordViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.done.collect { onBack() } }
    Scaffold(topBar = { TopAppBar(title = { Text("Alterar senha") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        val e = state.showErrors
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            PasswordField(state.current, { v -> viewModel.update { copy(current = v) } }, "Senha atual", error = if (e && state.current.isEmpty()) "Digite a senha atual." else null)
            PasswordField(state.new, { v -> viewModel.update { copy(new = v) } }, "Nova senha", error = if (e) state.newError else null, contentType = androidx.compose.ui.autofill.ContentType.NewPassword)
            PasswordField(state.confirm, { v -> viewModel.update { copy(confirm = v) } }, "Repita a nova senha", imeAction = ImeAction.Done, onDone = viewModel::save, error = if (e) state.confirmError else null, contentType = androidx.compose.ui.autofill.ContentType.NewPassword)
            if (state.error != null) Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Button(onClick = viewModel::save, enabled = !state.saving, modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg).height(Spacing.touchTarget + 8.dp)) {
                if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Alterar Senha")
            }
        }
    }
}
