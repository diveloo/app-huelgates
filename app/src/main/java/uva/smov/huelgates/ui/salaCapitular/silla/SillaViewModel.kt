package uva.smov.huelgates.ui.salaCapitular.silla

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SillaViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // Estados visuales
    private val _showKeyInScene = MutableLiveData<Boolean>()
    val showKeyInScene: LiveData<Boolean> = _showKeyInScene

    // Eventos de sonido
    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // Navegación (Solo volver atrás)
    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // Si NO tenemos la llave en el inventario, mostramos la llave en la escena (true)
        // Si YA la tenemos, la ocultamos (false)
        val hasKey = gameViewModel.hasItem("LLAVE")
        _showKeyInScene.value = !hasKey
    }

    // --- ACCIONES DE USUARIO ---

    fun onCogerLlaveClicked() {
        if (!gameViewModel.hasItem("LLAVE")) {
            // 1. Añadir al inventario global
            gameViewModel.addItem("LLAVE")

            // 2. Feedback sonoro y visual
            _soundEvent.value = R.raw.item_pickup
            _showKeyInScene.value = false // Ocultar llave de la escena
        }
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // --- LIMPIEZA ---
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

// Factory para inyectar GameViewModel
class SillaViewModelFactory(
    private val gameViewModel: GameViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(SillaViewModel::class.java)) {
            return SillaViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
