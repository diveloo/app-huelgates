package uva.smov.huelgates.ui.camino

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

// Eventos de navegación simples (solo dicen "a dónde", sin lógica extra)
sealed class CaminoNavigationEvent {
    object ToPasillo : CaminoNavigationEvent()
    object BackToArco : CaminoNavigationEvent()
}

// 1. Ahora el ViewModel recibe los otros ViewModels en el constructor
class CaminoViewModel(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModel() {

    private val _navigationEvent = MutableLiveData<CaminoNavigationEvent?>()
    val navigationEvent: LiveData<CaminoNavigationEvent?> = _navigationEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // Estado visual: ¿Debe mostrarse la pala en la escena?
    private val _showShovelInScene = MutableLiveData<Boolean>()
    val showShovelInScene: LiveData<Boolean> = _showShovelInScene

    // --- Lógica de Inicialización ---
    fun checkInitialState() {
        // El ViewModel consulta directamente si tenemos la pala
        val hasShovel = gameViewModel.hasItem("PALA")
        // Si YA la tenemos, NO mostramos la pala en la escena (false)
        _showShovelInScene.value = !hasShovel
    }

    // --- Acciones de Usuario ---

    fun onBackClicked() {
        locationViewModel.updateLocation("ARCO") // Lógica movida aquí
        _navigationEvent.value = CaminoNavigationEvent.BackToArco
    }

    fun onCarretillaClicked() {
        // Comprobamos internamente
        if (!gameViewModel.hasItem("PALA")) {
            // 1. Añadir al inventario global
            gameViewModel.addItem("PALA")

            // 2. Feedback visual y sonoro
            _soundEvent.value = R.raw.item_pickup // Asegúrate de tener este sonido o cambiarlo
            _showShovelInScene.value = false // Ocultar pala de la escena
        }
    }

    fun onPuertaMonasterioClicked() {
        _soundEvent.value = R.raw.abrir_monasterio // Asegúrate de tener este sonido
        locationViewModel.updateLocation("PASILLO") // Lógica movida aquí
        _navigationEvent.value = CaminoNavigationEvent.ToPasillo
    }

    // Limpieza de eventos
    fun onNavigationHandled() { _navigationEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

// 2. FACTORY: Necesario para poder pasar argumentos al ViewModel
class CaminoViewModelFactory(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(CaminoViewModel::class.java)) {
            return CaminoViewModel(gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
