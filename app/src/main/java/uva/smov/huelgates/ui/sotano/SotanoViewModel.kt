package uva.smov.huelgates.ui.sotano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SotanoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // ... (Tus LiveData existentes: _backgroundImage, _isInterruptorEnabled, etc.) ...

    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isInterruptorEnabled = MutableLiveData<Boolean>()
    val isInterruptorEnabled: LiveData<Boolean> = _isInterruptorEnabled

    private val _isCofreEnabled = MutableLiveData<Boolean>()
    val isCofreEnabled: LiveData<Boolean> = _isCofreEnabled

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateToCofre = MutableLiveData<Boolean>()
    val navigateToCofre: LiveData<Boolean> = _navigateToCofre

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- VARIABLES PARA CONTROL DE COOLDOWN (Anti-Spam) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_COOLDOWN = 2000L // 2 segundos de espera

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isLightOn = gameViewModel.isSotanoLightOn.value == true
        val hasLinterna = gameViewModel.hasItem("LINTERNA")

        if (isLightOn) {
            _backgroundImage.value = R.drawable.sotano
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = true
        }
        else if (hasLinterna) {
            _backgroundImage.value = R.drawable.sotano_interruptor
            _isInterruptorEnabled.value = true
            _isCofreEnabled.value = false
        }
        else {
            _backgroundImage.value = R.drawable.sotano_oscuro
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = false
        }
    }

    // --- ACCIONES ---

    fun onInterruptorClicked() {
        gameViewModel.setSotanoLightOn(true)
        _soundEvent.value = R.raw.interruptor

        _backgroundImage.value = R.drawable.sotano
        _isInterruptorEnabled.value = false
        _isCofreEnabled.value = true
    }

    fun onCofreClicked() {
        _navigateToCofre.value = true
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    fun onScreenClickedEnOscuridad() {
        // 1. Obtenemos estado
        val isLightOn = gameViewModel.isSotanoLightOn.value == true
        val hasLinterna = gameViewModel.hasItem("LINTERNA")

        // 2. Solo si está oscuro y no tenemos luz
        if (!isLightOn && !hasLinterna) {

            // 3. Comprobamos COOLDOWN
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {

                _messageEvent.value = "Está demasiado oscuro. Necesito una fuente de luz."

                // Actualizamos el tiempo
                lastMessageTime = currentTime
            }
        }
    }

    // --- LIMPIEZA ---
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateToCofre.value = false; _navigateBack.value = false }
}

// ... (Factory igual que antes) ...
class SotanoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return SotanoViewModel(gameViewModel) as T
    }
}
