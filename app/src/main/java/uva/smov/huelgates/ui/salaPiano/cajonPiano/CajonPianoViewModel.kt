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

    // ... (Tus variables existentes) ...
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isPuertaButtonVisible = MutableLiveData<Boolean>()
    val isPuertaButtonVisible: LiveData<Boolean> = _isPuertaButtonVisible

    private val _isLinternaButtonVisible = MutableLiveData<Boolean>()
    val isLinternaButtonVisible: LiveData<Boolean> = _isLinternaButtonVisible

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- NUEVO: Variables para el control de tiempo ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 2000L // 2 segundos de espera entre mensajes

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        _backgroundImage.value = R.drawable.cajon_piano_cerrado
        _isPuertaButtonVisible.value = true
        _isLinternaButtonVisible.value = false
    }

    // --- ACCIONES ---

    fun onAbrirPuertaClicked() {
        _isPuertaButtonVisible.value = false
        // _soundEvent.value = R.raw.sonido_puerta

        if (gameViewModel.hasItem("LINTERNA")) {
            _backgroundImage.value = R.drawable.cajon_piano_vacio
            _isLinternaButtonVisible.value = false
            // Mensaje opcional si está vacío
            showMessageWithDelay("El cajón está vacío.")
        } else {
            _backgroundImage.value = R.drawable.cajon_piano_linterna
            _isLinternaButtonVisible.value = true
        }
    }

    fun onCogerLinternaClicked() {
        gameViewModel.addItem("LINTERNA")

        _soundEvent.value = R.raw.item_pickup

        // Usamos la nueva función con delay
        showMessageWithDelay("Has recogido una Linterna")

        _backgroundImage.value = R.drawable.cajon_piano_vacio
        _isLinternaButtonVisible.value = false
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // --- NUEVO: Función auxiliar para controlar el spam de mensajes ---
    private fun showMessageWithDelay(message: String) {
        val currentTime = System.currentTimeMillis()
        // Si ha pasado más tiempo que el delay definido, mostramos el mensaje
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    // --- LIMPIEZA ---
    fun onSoundHandled() { _soundEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

// Factory (se mantiene igual)
class CajonPianoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CajonPianoViewModel(gameViewModel) as T
    }
}
