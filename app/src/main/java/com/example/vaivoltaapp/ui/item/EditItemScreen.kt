package com.example.vaivoltaapp.ui.item

import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.BackButton
import com.example.vaivoltaapp.designsystem.component.ItemThumbnail
import com.example.vaivoltaapp.designsystem.component.LoadingState
import com.example.vaivoltaapp.ui.common.categoryIcon

@Composable
fun EditItemRoute(itemId: String?, onBack: () -> Unit, onSaved: (String) -> Unit) {
    val viewModel = hiltViewModel<EditItemViewModel, EditItemViewModel.Factory>(creationCallback = { it.create(itemId) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.saved.collect(onSaved) }

    val gallery = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(EditItemUiState.MAX_PHOTOS),
    ) { viewModel.addPhotos(it) }
    var cameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = cameraUri
        if (ok && uri != null) viewModel.addPhotos(listOf(uri.toUri()))
    }

    EditItemScreen(
        state = state,
        onBack = onBack,
        onChange = viewModel::update,
        onPickGallery = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onTakePhoto = {
            val uri = viewModel.newCameraUri()
            cameraUri = uri.toString()
            runCatching { camera.launch(uri) }.onFailure { viewModel.update { copy(message = "Nenhum app de câmera encontrado. Escolha da galeria.") } }
        },
        onRemovePhoto = viewModel::removePhoto,
        onMakeCover = viewModel::movePhotoFirst,
        onSave = viewModel::save,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditItemScreen(
    state: EditItemUiState,
    onBack: () -> Unit,
    onChange: (EditItemUiState.() -> EditItemUiState) -> Unit,
    onPickGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onMakeCover: (String) -> Unit,
    onSave: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it) } }
    Scaffold(
        topBar = { TopAppBar(title = { Text(if (state.isNew) "Anunciar objeto" else "Editar anúncio") }, navigationIcon = { BackButton(onBack) }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.loading) { LoadingState(Modifier.padding(padding)); return@Scaffold }
        val e = state.showErrors
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                "Fotos (${state.photos.size} de ${EditItemUiState.MAX_PHOTOS})", style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.xs),
            )
            PhotoRow(state, onPickGallery, onTakePhoto, onRemovePhoto, onMakeCover)
            Text(
                "A primeira foto é a capa. Toque na estrela para escolher outra.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.screen),
            )
            Column(Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                OutlinedTextField(
                    state.title, { v -> onChange { copy(title = v.take(60)) } }, label = { Text("Nome do objeto") }, singleLine = true,
                    isError = e && state.titleError != null, supportingText = { Text(if (e) state.titleError ?: "${state.title.length}/60" else "${state.title.length}/60") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                CategoryField(state, onChange)
                OutlinedTextField(
                    state.description, { v -> onChange { copy(description = v.take(500)) } }, label = { Text("Descrição") },
                    minLines = 3, isError = e && state.descriptionError != null,
                    supportingText = { Text(if (e) state.descriptionError ?: "Estado, o que acompanha, cuidados." else "Estado, o que acompanha, cuidados.") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    MoneyField("Diária", state.dailyPrice, { v -> onChange { copy(dailyPrice = v) } }, if (e) state.dailyPriceError else null, Modifier.weight(1f))
                    MoneyField("Multa por dia de atraso", state.lateFee, { v -> onChange { copy(lateFee = v) } }, if (e) state.lateFeeError else null, Modifier.weight(1f))
                }
                OutlinedTextField(
                    state.city, { v -> onChange { copy(city = v) } }, label = { Text("Cidade") }, singleLine = true,
                    isError = e && state.cityError != null, supportingText = (if (e) state.cityError else null)?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = onSave, enabled = !state.saving && !state.importingPhoto,
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.md).height(Spacing.touchTarget + 8.dp),
                ) {
                    if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text(if (state.isNew) "Publicar Anúncio" else "Salvar Alterações")
                }
            }
        }
    }
}

@Composable
private fun PhotoRow(
    state: EditItemUiState,
    onPickGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemove: (String) -> Unit,
    onMakeCover: (String) -> Unit,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = Spacing.screen), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        items(state.photos, key = { it }) { uri ->
            val index = state.photos.indexOf(uri)
            Box(Modifier.size(112.dp)) {
                ItemThumbnail(uri, "", Modifier.fillMaxSize())
                FilledTonalIconButton(onClick = { onRemove(uri) }, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Outlined.Close, "Remover foto ${index + 1}")
                }
                if (index > 0) {
                    FilledTonalIconButton(onClick = { onMakeCover(uri) }, modifier = Modifier.align(Alignment.BottomEnd)) {
                        Icon(Icons.Outlined.Star, "Usar foto ${index + 1} como capa")
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.inverseSurface, shape = RoundedCornerShape(Radius.chip),
                        modifier = Modifier.align(Alignment.BottomStart).padding(Spacing.xs),
                    ) { Text("Capa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs)) }
                }
            }
        }
        if (state.importingPhoto) {
            item(key = "loading") {
                Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.semantics { contentDescription = "Preparando foto" })
                }
            }
        }
        if (state.canAddPhoto) {
            item(key = "add") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    AddPhotoButton(Icons.Outlined.AddPhotoAlternate, "Galeria", onPickGallery)
                    AddPhotoButton(Icons.Outlined.PhotoCamera, "Câmera", onTakePhoto)
                }
            }
        }
    }
}

@Composable
private fun AddPhotoButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, shape = RoundedCornerShape(Radius.thumb), modifier = Modifier.size(width = 112.dp, height = 52.dp), contentPadding = PaddingValues(Spacing.xs)) {
        Icon(icon, null, Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = Spacing.xs))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryField(state: EditItemUiState, onChange: (EditItemUiState.() -> EditItemUiState) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = state.categories.firstOrNull { it.id == state.categoryId }
    val error = if (state.showErrors) state.categoryError else null
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.name.orEmpty(), onValueChange = {}, readOnly = true, label = { Text("Categoria") },
            leadingIcon = selected?.let { { Icon(categoryIcon(it.iconKey), null) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            isError = error != null, supportingText = error?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.categories.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.name) }, leadingIcon = { Icon(categoryIcon(cat.iconKey), null) },
                    onClick = { onChange { copy(categoryId = cat.id) }; expanded = false },
                )
            }
        }
    }
}

@Composable
private fun MoneyField(label: String, value: String, onValueChange: (String) -> Unit, error: String?, modifier: Modifier) {
    OutlinedTextField(
        value = value, onValueChange = { v -> onValueChange(v.filter { it.isDigit() || it == ',' || it == '.' }.take(9)) },
        label = { Text(label) }, prefix = { Text("R$ ") }, singleLine = true,
        isError = error != null, supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        modifier = modifier,
    )
}
