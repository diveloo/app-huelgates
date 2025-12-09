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
    object ToIglesia : PasilloNavigationEvent()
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

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    // --- VARIABLES PARA CONTROL DE COOLDOWN (Anti-Spam) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_COOLDOWN = 2000L // 2 segundos de espera

    // ★ NUEVO: Lógica de Inicialización
    fun checkInitialState() {
        // CORRECCIÓN: Comprobamos si la tiene actualmente O si ya la gastó
        val hasPartitura = gameViewModel.hasItem("PARTITURA")
        val consumedPartitura = gameViewModel.hasConsumedItem("PARTITURA")

        // Consideramos que "ya la encontró" en cualquiera de los dos casos
        val isPartituraFound = hasPartitura || consumedPartitura

        updateHintText(isPartituraFound)
    }

    // ★ Función auxiliar para decidir el texto
    private fun updateHintText(hasPartitura: Boolean) {
        if (hasPartitura) {
            _hintText.value = "Explora las distintas puertas del monasterio"
        } else {
            _hintText.value = "Revisa en los muebles"
        }
    }

    fun onHintRequested() {
        // <<-- CAMBIO PRINCIPAL: APLICA LA PENALIZACIÓN -->>
        // Llama al GameViewModel para que reste los puntos y actualice Firestore.
        gameViewModel.applyPenaltyLocationHint()
    }

    // --- ACCIONES DE LAS PUERTAS ---

    fun onPuertaIglesiaClicked() {
        val isUnlocked = gameViewModel.isChurchDoorUnlocked.value == true

        if (isUnlocked) {
            // CASO 1: La puerta YA estaba abierta de antes -> Entrar directo
            _soundEvent.value = R.raw.abrir_puerta
            locationViewModel.updateLocation("IGLESIA")
            _navigationEvent.value = PasilloNavigationEvent.ToIglesia
        }
        else if (gameViewModel.isItemEquipped("LLAVE")) {
            // CASO 2: La puerta estaba cerrada, pero tengo la llave EQUIPADA -> Abrir y guardar estado
            _soundEvent.value = R.raw.abrir_puerta

            // Marcamos la puerta como abierta para siempre
            gameViewModel.setChurchDoorUnlocked(true)

            // Gastamos la llave
            gameViewModel.removeItem("LLAVE")

            locationViewModel.updateLocation("IGLESIA")
            _navigationEvent.value = PasilloNavigationEvent.ToIglesia
        } else {
            // CASO 4: No tengo la llave y está cerrada
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {
                _soundEvent.value = R.raw.puerta_cerrada
                _messageEvent.value = "La puerta está cerrada con llave."
                lastMessageTime = currentTime
            }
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

// Factory (Sin cambios, solo se incluye para completitud)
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
