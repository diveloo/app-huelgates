package uva.smov.huelgates.ui.pasillo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

// Eventos de navegación específicos del Pasillo
sealed class PasilloNavigationEvent {
    object ToCamino : PasilloNavigationEvent()
    object ToPiano : PasilloNavigationEvent()
    object ToCapitular : PasilloNavigationEvent()
    object ToIglesia : PasilloNavigationEvent() // ✅ Objetivo protegido
    object ToSotano : PasilloNavigationEvent()
    object ToClaustro : PasilloNavigationEvent()
    object ToCajonIzquierdo : PasilloNavigationEvent()
    object ToCajonDerecho : PasilloNavigationEvent()
}

class PasilloViewModel(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModel() {

    // Navegación
    private val _navigationEvent = MutableLiveData<PasilloNavigationEvent?>()
    val navigationEvent: LiveData<PasilloNavigationEvent?> = _navigationEvent

    // Sonidos
    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // Mensajes (Toast)
    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    // --- VARIABLES PARA CONTROL DE COOLDOWN (Anti-Spam) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_COOLDOWN = 2000L // 2 segundos de espera

    // --- ACCIONES DE LAS PUERTAS ---

    fun onPuertaIglesiaClicked() {
        // ✅ LÓGICA DE LA LLAVE
        if (gameViewModel.hasItem("LLAVE")) {
            // CASO A: TIENE LLAVE
            // Sonido de abrir y navegar inmediatamente
            _soundEvent.value = R.raw.abrir_puerta
            locationViewModel.updateLocation("IGLESIA")
            _navigationEvent.value = PasilloNavigationEvent.ToIglesia
        } else {
            // CASO B: NO TIENE LLAVE
            // Comprobamos si ha pasado suficiente tiempo desde el último mensaje
            val currentTime = System.currentTimeMillis()

            if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {
                // Si han pasado más de 2 segundos, mostramos el mensaje y reproducimos sonido
                _soundEvent.value = R.raw.puerta_cerrada
                _messageEvent.value = "La puerta está cerrada con llave."

                // Actualizamos la marca de tiempo
                lastMessageTime = currentTime
            }
            // Si NO ha pasado el tiempo, no hacemos nada (ignoramos el click)
        }
    }

    // --- RESTO DE ACCIONES (Navegación simple) ---

    fun onPuertaPianoClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation("PIANO")
        _navigationEvent.value = PasilloNavigationEvent.ToPiano
    }

    fun onPuertaCapitularClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation("CAPITULAR")
        _navigationEvent.value = PasilloNavigationEvent.ToCapitular
    }

    fun onPuertaSotanoClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation("SOTANO")
        _navigationEvent.value = PasilloNavigationEvent.ToSotano
    }

    fun onPuertaClaustroClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation("CLAUSTRO")
        _navigationEvent.value = PasilloNavigationEvent.ToClaustro
    }

    fun onBackClicked() {
        locationViewModel.updateLocation("CAMINO")
        _navigationEvent.value = PasilloNavigationEvent.ToCamino
    }

    fun onCajonIzquierdoClicked() {
        _navigationEvent.value = PasilloNavigationEvent.ToCajonIzquierdo
    }

    fun onCajonDerechoClicked() {
        _navigationEvent.value = PasilloNavigationEvent.ToCajonDerecho
    }

    // --- LIMPIEZA ---
    fun onNavigationHandled() { _navigationEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
}

// Factory
class PasilloViewModelFactory(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(PasilloViewModel::class.java)) {
            return PasilloViewModel(gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
