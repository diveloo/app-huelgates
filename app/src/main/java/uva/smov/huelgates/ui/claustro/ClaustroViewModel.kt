package uva.smov.huelgates.ui.claustro

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.ui.GameViewModel

// Eventos de navegación del Claustro
sealed class ClaustroNavigationEvent {
    object ToCentroClaustro : ClaustroNavigationEvent()
    object ToClaustroCaja : ClaustroNavigationEvent()   // Donde se excava (Tierra 1)
    object ToClaustroSinCaja : ClaustroNavigationEvent() // Tierra derecha
    object BackToPasillo : ClaustroNavigationEvent()
}

class ClaustroViewModel(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModel() {

    // Navegación
    private val _navigationEvent = MutableLiveData<ClaustroNavigationEvent?>()
    val navigationEvent: LiveData<ClaustroNavigationEvent?> = _navigationEvent

    // Mensajes de error
    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    // --- Acciones de Usuario ---

    fun onBackClicked() {
        locationViewModel.updateLocation("PASILLO")
        _navigationEvent.value = ClaustroNavigationEvent.BackToPasillo
    }

    fun onAreaCentroClicked() {
        // El centro es accesible libremente (o según tu lógica original)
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

// Factory (Igual que antes)
class ClaustroViewModelFactory(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(ClaustroViewModel::class.java)) {
            return ClaustroViewModel(gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
