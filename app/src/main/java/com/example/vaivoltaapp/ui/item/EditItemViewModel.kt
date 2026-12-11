package com.example.vaivoltaapp.ui.item

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vaivoltaapp.data.local.CategoryEntity
import com.example.vaivoltaapp.data.media.PhotoStorage
import com.example.vaivoltaapp.data.repository.ItemDraft
import com.example.vaivoltaapp.data.repository.ItemRepository
import com.example.vaivoltaapp.data.repository.UserRepository
import com.example.vaivoltaapp.domain.formatBrl
import com.example.vaivoltaapp.domain.parseBrlToCents
import com.example.vaivoltaapp.ui.CurrentUser
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditItemUiState(
    val isNew: Boolean = true,
    val loading: Boolean = true,
    val categories: List<CategoryEntity> = emptyList(),
    val photos: List<String> = emptyList(),
    val importingPhoto: Boolean = false,
    val title: String = "",
    val description: String = "",
    val categoryId: String? = null,
    val dailyPrice: String = "",
    val lateFee: String = "",
    val city: String = "",
    val showErrors: Boolean = false,
    val saving: Boolean = false,
    val message: String? = null,
) {
    val titleError get() = "Dê um nome ao objeto (3 letras ou mais).".takeIf { title.trim().length < 3 }
    val descriptionError get() = "Conte o estado e o que acompanha (10 letras ou mais).".takeIf { description.trim().length < 10 }
    val categoryError get() = "Escolha uma categoria.".takeIf { categoryId == null }
    val dailyPriceError get() = parseBrlToCents(dailyPrice).let { if (it == null || it <= 0) "Digite o valor da diária, como 15,00." else null }
    val lateFeeError get() = if (parseBrlToCents(lateFee) == null) "Digite a multa por dia de atraso (pode ser 0)." else null
    val cityError get() = "Digite a cidade onde o objeto fica.".takeIf { city.isBlank() }
    val isValid get() = listOf(titleError, descriptionError, categoryError, dailyPriceError, lateFeeError, cityError).all { it == null }
    val canAddPhoto get() = photos.size < MAX_PHOTOS

    companion object { const val MAX_PHOTOS = 5 }
}

@HiltViewModel(assistedFactory = EditItemViewModel.Factory::class)
class EditItemViewModel @AssistedInject constructor(
    @Assisted private val itemId: String?,
    private val currentUser: CurrentUser,
    private val items: ItemRepository,
    private val users: UserRepository,
    private val photos: PhotoStorage,
) : ViewModel() {

    @AssistedFactory interface Factory { fun create(itemId: String?): EditItemViewModel }

    private val _state = MutableStateFlow(EditItemUiState(isNew = itemId == null))
    val state: StateFlow<EditItemUiState> = _state.asStateFlow()

    private val _saved = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val saved: SharedFlow<String> = _saved

    /** Fotos importadas nesta edição e ainda não salvas: apagadas se a pessoa desistir. */
    private val pendingPhotos = mutableSetOf<String>()
    /** Fotos já salvas no anúncio que o dono tirou: só são apagadas do disco depois de salvar. */
    private val removedSaved = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            val cats = items.categories().first()
            val existing = itemId?.let { items.get(it) }
            val city = existing?.city ?: users.observe(currentUser.get()).firstOrNull()?.city.orEmpty()
            _state.update {
                it.copy(
                    loading = false, categories = cats,
                    photos = existing?.photos.orEmpty(), title = existing?.title.orEmpty(),
                    description = existing?.description.orEmpty(), categoryId = existing?.categoryId,
                    dailyPrice = existing?.dailyPriceCents?.toInput().orEmpty(),
                    lateFee = existing?.lateFeeCents?.toInput().orEmpty(), city = city,
                )
            }
        }
    }

    fun update(transform: EditItemUiState.() -> EditItemUiState) = _state.update { it.transform().copy(message = null) }

    fun newCameraUri(): Uri = photos.newCameraUri()

    fun addPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(importingPhoto = true) }
            var failed = 0
            for (uri in uris.take(EditItemUiState.MAX_PHOTOS - _state.value.photos.size)) {
                val saved = photos.import(uri)
                if (saved == null) failed++ else {
                    pendingPhotos += saved
                    _state.update { it.copy(photos = it.photos + saved) }
                }
            }
            _state.update {
                it.copy(importingPhoto = false, message = if (failed > 0) "Não deu para abrir $failed foto(s). Tente outra imagem." else null)
            }
        }
    }

    fun removePhoto(uri: String) {
        _state.update { it.copy(photos = it.photos - uri) }
        if (pendingPhotos.remove(uri)) photos.delete(uri) else removedSaved += uri
    }

    fun movePhotoFirst(uri: String) = _state.update { it.copy(photos = listOf(uri) + (it.photos - uri)) }

    fun save() {
        val s = _state.value
        if (!s.isValid) { _state.update { it.copy(showErrors = true, message = "Confira os campos marcados.") }; return }
        if (s.saving) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val id = try { items.save(
                currentUser.get(),
                ItemDraft(
                    id = itemId, title = s.title, description = s.description, categoryId = s.categoryId!!,
                    dailyPriceCents = parseBrlToCents(s.dailyPrice)!!, lateFeeCents = parseBrlToCents(s.lateFee)!!,
                    photos = s.photos, city = s.city,
                ),
            ) } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.update { it.copy(saving = false, message = "Não deu para salvar o anúncio. Tente de novo.") }
                return@launch
            }
            removedSaved.forEach { photos.delete(it) }
            removedSaved.clear()
            pendingPhotos.clear()
            _state.update { it.copy(saving = false) }
            _saved.emit(id)
        }
    }

    override fun onCleared() {
        pendingPhotos.forEach { photos.delete(it) }
    }

    private fun Long.toInput() = formatBrl().replace("R$", "").replace(" ", "").trim()
}
