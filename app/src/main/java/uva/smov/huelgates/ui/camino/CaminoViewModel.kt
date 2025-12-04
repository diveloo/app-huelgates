package uva.smov.huelgates.ui.camino

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

// Eventos de navegación simples
sealed class CaminoNavigationEvent {
    object ToPasillo : CaminoNavigationEvent()
    object BackToArco : CaminoNavigationEvent()
}

class CaminoViewModel(
    application: Application,
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : AndroidViewModel(application) {

    private val _navigationEvent = MutableLiveData<CaminoNavigationEvent?>()
    val navigationEvent: LiveData<CaminoNavigationEvent?> = _navigationEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // Estado visual: ¿Debe mostrarse la pala en la escena?
    private val _showShovelInScene = MutableLiveData<Boolean>()
    val showShovelInScene: LiveData<Boolean> = _showShovelInScene

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    // --- Lógica de Inicialización ---
    fun checkInitialState() {
        // CAMBIO: Consultamos si la tiene O si ya la ha usado (consumido)
        val hasShovel = gameViewModel.hasItem(getApplication<Application>().getString(R.string.item_pala))
        val consumedShovel = gameViewModel.hasConsumedItem(getApplication<Application>().getString(R.string.item_pala))

        // Consideramos que "ya la encontró" si la tiene o la gastó
        val isShovelFound = hasShovel || consumedShovel

        // 1. Si YA la tenemos o la usamos, NO mostramos la pala en la escena
        _showShovelInScene.value = !isShovelFound

        // 2. ★ Actualizamos la pista inicial según si ya hemos lidiado con la pala
        updateHintText(isShovelFound)
    }

    // --- Acciones de Usuario ---

    fun onBackClicked() {
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_arco))
        _navigationEvent.value = CaminoNavigationEvent.BackToArco
    }

    fun onCarretillaClicked() {
        // CAMBIO: Comprobamos también si está consumida para evitar bugs
        val hasShovel = gameViewModel.hasItem(getApplication<Application>().getString(R.string.item_pala))
        val consumedShovel = gameViewModel.hasConsumedItem(getApplication<Application>().getString(R.string.item_pala))

        if (!hasShovel && !consumedShovel) {
            // 1. Añadir al inventario global
            gameViewModel.addItem(getApplication<Application>().getString(R.string.item_pala))

            // 2. Feedback visual y sonoro
            _soundEvent.value = R.raw.item_pickup
            _showShovelInScene.value = false // Ocultar pala de la escena

            // 3. ★ Al coger la pala, actualizamos la pista inmediatamente
            updateHintText(true)
        }
    }

    fun onPuertaMonasterioClicked() {
        _soundEvent.value = R.raw.abrir_monasterio
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_pasillo))
        _navigationEvent.value = CaminoNavigationEvent.ToPasillo
    }

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    // ★ Función auxiliar privada para decidir el texto de la pista
    private fun updateHintText(isShovelFound: Boolean) {
        if (isShovelFound) {
            _hintText.value = getApplication<Application>().getString(R.string.hint_camino_path)
        } else {
            _hintText.value = getApplication<Application>().getString(R.string.hint_camino_cart)
        }
    }

    // Limpieza de eventos
    fun onNavigationHandled() { _navigationEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

// FACTORY: Necesario para poder pasar argumentos al ViewModel
class CaminoViewModelFactory(
    private val application: Application,
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(CaminoViewModel::class.java)) {
            return CaminoViewModel(application, gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException(application.getString(R.string.unknown_viewmodel_class))
    }
}