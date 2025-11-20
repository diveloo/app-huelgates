package uva.smov.huelgates.ui.salaPiano.cajonPiano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class CajonPianoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // --- ESTADOS VISUALES ---

    // Imagen de fondo
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    // Visibilidad Botón Abrir Puerta
    private val _isPuertaButtonVisible = MutableLiveData<Boolean>()
    val isPuertaButtonVisible: LiveData<Boolean> = _isPuertaButtonVisible

    // Visibilidad Botón Coger Linterna
    private val _isLinternaButtonVisible = MutableLiveData<Boolean>()
    val isLinternaButtonVisible: LiveData<Boolean> = _isLinternaButtonVisible

    // Eventos (Sonido, Mensaje, Navegación)
    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack


    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // Al entrar, el cajón siempre empieza cerrado (estética)
        _backgroundImage.value = R.drawable.cajon_piano_cerrado
        _isPuertaButtonVisible.value = true
        _isLinternaButtonVisible.value = false
    }

    // --- ACCIONES ---

    fun onAbrirPuertaClicked() {
        // 1. Ocultar botón de puerta (ya está abierta)
        _isPuertaButtonVisible.value = false

        // 2. Sonido puerta
        // _soundEvent.value = R.raw.sonido_puerta // Descomenta si tienes el audio

        // 3. Lógica: ¿Qué hay dentro?
        if (gameViewModel.hasItem("LINTERNA")) {
            // YA TIENE LA LINTERNA -> Mostrar cajón vacío
            _backgroundImage.value = R.drawable.cajon_piano_vacio
            _isLinternaButtonVisible.value = false
        } else {
            // NO TIENE LA LINTERNA -> Mostrar linterna para coger
            _backgroundImage.value = R.drawable.cajon_piano_linterna
            _isLinternaButtonVisible.value = true
        }
    }

    fun onCogerLinternaClicked() {
        // 1. Añadir al inventario global
        gameViewModel.addItem("LINTERNA")

        // 2. Feedback
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = "Has recogido una Linterna"

        // 3. Actualizar visuales (Quitar linterna del cajón)
        _backgroundImage.value = R.drawable.cajon_piano_vacio
        _isLinternaButtonVisible.value = false
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // --- LIMPIEZA ---
    fun onSoundHandled() { _soundEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

// Factory
class CajonPianoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CajonPianoViewModel(gameViewModel) as T
    }
}
