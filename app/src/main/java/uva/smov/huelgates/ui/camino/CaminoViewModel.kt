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

    // Evento para mensajes (Toast)
    private val _messageEvent = MutableLiveData<Int?>()
    val messageEvent: LiveData<Int?> = _messageEvent

    // Estado visual: ¿Debe mostrarse la pala en la escena?
    private val _showShovelInScene = MutableLiveData<Boolean>()
    val showShovelInScene: LiveData<Boolean> = _showShovelInScene

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_PALA = "PALA"

    // --- Lógica de Inicialización ---
    fun checkInitialState() {
        // CAMBIO: Consultamos si la tiene O si ya la ha usado (consumido)
        // Usamos ID FIJO
        val hasShovel = gameViewModel.hasItem(ID_PALA)
        val consumedShovel = gameViewModel.hasConsumedItem(ID_PALA)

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
        // Usamos ID FIJO
        val shovelId = ID_PALA
        
        // CAMBIO: Comprobamos también si está consumida para evitar bugs
        val hasShovel = gameViewModel.hasItem(shovelId)
        val consumedShovel = gameViewModel.hasConsumedItem(shovelId)

        if (!hasShovel && !consumedShovel) {
            // 1. Añadir al inventario global
            gameViewModel.addItem(shovelId)

            // 2. Feedback visual y sonoro
            _soundEvent.value = R.raw.item_pickup
            _showShovelInScene.value = false // Ocultar pala de la escena
            
            // 3. Mensaje Toast
            _messageEvent.value = R.string.msg_got_shovel

            // 4. ★ Al coger la pala, actualizamos la pista inmediatamente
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
    fun onMessageHandled() { _messageEvent.value = null }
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