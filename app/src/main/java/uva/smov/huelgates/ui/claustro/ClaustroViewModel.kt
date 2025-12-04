package uva.smov.huelgates.ui.claustro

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

// Eventos de navegación del Claustro
sealed class ClaustroNavigationEvent {
    object ToCentroClaustro : ClaustroNavigationEvent()
    object ToClaustroCaja : ClaustroNavigationEvent()   // Donde se excava (Tierra 1)
    object ToClaustroSinCaja : ClaustroNavigationEvent() // Tierra derecha
    object BackToPasillo : ClaustroNavigationEvent()
}

class ClaustroViewModel(
    application: Application,
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : AndroidViewModel(application) {

    // Navegación
    private val _navigationEvent = MutableLiveData<ClaustroNavigationEvent?>()
    val navigationEvent: LiveData<ClaustroNavigationEvent?> = _navigationEvent

    // Mensajes de error
    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    // LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    private val _claustroImage = MutableLiveData<Int>()
    val claustroImage: LiveData<Int> = _claustroImage

    // ★ NUEVO: LiveData para la visibilidad del botón de pista
    private val _isHintVisible = MutableLiveData<Boolean>(true)
    val isHintVisible: LiveData<Boolean> = _isHintVisible

    // --- Inicialización de Estado ---

    fun checkVisualState(){
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true

        if (isDugUp) {
            // Si ya se desenterró, mostramos la imagen con el agujero/cofre
            _claustroImage.value = R.drawable.claustro_desenterrado
        } else {
            // Si no, mostramos la imagen normal del claustro
            // CAMBIA 'claustro_normal' POR EL NOMBRE REAL DE TU IMAGEN ORIGINAL
            _claustroImage.value = R.drawable.claustro
        }
    }
    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }
    fun checkHintState() {
        val hasBlueGem = gameViewModel.hasItem(getApplication<Application>().getString(R.string.item_gema_azul))
        
        if (hasBlueGem) {
            // Si ya tenemos la gema azul, ocultamos la pista
            _isHintVisible.value = false
        } else {
            // Si no, mostramos la pista por defecto
            _isHintVisible.value = true
            _hintText.value = getApplication<Application>().getString(R.string.hint_claustro_paper)
        }
    }

    // --- Acciones de Usuario ---

    fun onBackClicked() {
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_pasillo))
        _navigationEvent.value = ClaustroNavigationEvent.BackToPasillo
    }

    fun onAreaCentroClicked() {
        // El centro es accesible libremente
        _navigationEvent.value = ClaustroNavigationEvent.ToCentroClaustro
    }

    fun onTierraIzquierdaClicked() {
        // ✅ AQUI ES DONDE SE EXCAVA (Tierra 1)
        _navigationEvent.value = ClaustroNavigationEvent.ToClaustroCaja
    }

    fun onTierraDerechaClicked() {
        _navigationEvent.value = ClaustroNavigationEvent.ToClaustroSinCaja
    }

    // --- Limpieza de eventos ---
    fun onNavigationHandled() { _navigationEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
}

// Factory
class ClaustroViewModelFactory(
    private val application: Application,
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(ClaustroViewModel::class.java)) {
            return ClaustroViewModel(application, gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException(application.getString(R.string.unknown_viewmodel_class))
    }
}