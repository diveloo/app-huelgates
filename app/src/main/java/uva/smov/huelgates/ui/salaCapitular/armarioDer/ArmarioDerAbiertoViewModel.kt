package uva.smov.huelgates.ui.salaCapitular.armarioDer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class ArmarioDerAbiertoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // --- LIVEDATA ---
    // Imagen de fondo (Con gema o Sin gema)
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    // Visibilidad de la gema (Clickable)
    private val _isGemVisible = MutableLiveData<Boolean>()
    val isGemVisible: LiveData<Boolean> = _isGemVisible

    // Eventos
    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // Comprobamos si ya tenemos la gema
        val hasGema = gameViewModel.hasItem("GEMA_ROJA")

        if (hasGema) {
            // ESTADO 2: Ya recogida -> Armario vacío
            _backgroundImage.value = R.drawable.sala_capitular_armario_sin_gema
            _isGemVisible.value = false
        } else {
            // ESTADO 1: No recogida -> Armario con gema
            // Asumo que 'sala_capitular_armario_abierto' es la imagen con la gema.
            // Si tu XML ya tiene esa imagen por defecto, esto asegura que se mantenga.
            _backgroundImage.value = R.drawable.sala_capitular_armario_abierto
            _isGemVisible.value = true
        }
    }

    // --- ACCIONES ---

    fun onGemaClicked() {
        // 1. Añadir al inventario global
        gameViewModel.addItem("GEMA_ROJA")

        // 2. Actualizar interfaz (Quitar gema)
        _backgroundImage.value = R.drawable.sala_capitular_armario_sin_gema
        _isGemVisible.value = false

        // 3. Feedback
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = "¡Has conseguido la GEMA ROJA de la corona!"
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
class ArmarioDerAbiertoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return ArmarioDerAbiertoViewModel(gameViewModel) as T
    }
}
