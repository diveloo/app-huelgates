package uva.smov.huelgates.ui.pasillo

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
    application: Application,
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : AndroidViewModel(application) {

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

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_PARTITURA = "PARTITURA"
    private val ID_LLAVE = "LLAVE"

    // ★ NUEVO: Lógica de Pistas Dinámica
    fun checkHintState(inventory: Set<String>) {
        // Usamos ID FIJO
        val hasPartitura = inventory.contains(ID_PARTITURA)
        updateHintText(hasPartitura)
    }

    // ★ Función auxiliar para decidir el texto
    private fun updateHintText(hasPartitura: Boolean) {
        if (hasPartitura) {
            _hintText.value = getApplication<Application>().getString(R.string.hint_pasillo_explore)
        } else {
            _hintText.value = getApplication<Application>().getString(R.string.hint_pasillo_furniture)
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
            locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_iglesia))
            _navigationEvent.value = PasilloNavigationEvent.ToIglesia
        } else {
            // MODIFICACIÓN: Chequeo más robusto de la llave
            // Usamos ID FIJO
            val llaveId = ID_LLAVE
            
            // Verificar si la tiene EQUIPADA (prioridad) o si simplemente la tiene en el inventario
            val isEquipped = gameViewModel.isItemEquipped(llaveId)
            val hasItem = gameViewModel.hasItem(llaveId)

            if (isEquipped) {
                // CASO 2: Tiene la llave EQUIPADA -> Abrir
                openChurchDoor(llaveId)
            } else if (hasItem) {
                // CASO 3: Tiene la llave PERO NO EQUIPADA -> Avisar al usuario
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {
                    _soundEvent.value = R.raw.puerta_cerrada
                    _messageEvent.value = getApplication<Application>().getString(R.string.msg_door_locked)
                    lastMessageTime = currentTime
                }
            } else {
                // CASO 4: No tiene la llave
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {
                    _soundEvent.value = R.raw.puerta_cerrada
                    _messageEvent.value = getApplication<Application>().getString(R.string.msg_door_locked)
                    lastMessageTime = currentTime
                }
            }
        }
    }

    private fun openChurchDoor(llaveId: String) {
        _soundEvent.value = R.raw.abrir_puerta

        // Marcamos la puerta como abierta para siempre
        gameViewModel.setChurchDoorUnlocked(true)

        // Gastamos la llave (Item de un solo uso)
        gameViewModel.removeItem(llaveId)

        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_iglesia))
        _navigationEvent.value = PasilloNavigationEvent.ToIglesia
    }

    // --- RESTO DE ACCIONES (Navegación simple) ---

    fun onPuertaPianoClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_piano))
        _navigationEvent.value = PasilloNavigationEvent.ToPiano
    }

    fun onPuertaCapitularClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_capitular))
        _navigationEvent.value = PasilloNavigationEvent.ToCapitular
    }

    fun onPuertaSotanoClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_sotano))
        _navigationEvent.value = PasilloNavigationEvent.ToSotano
    }

    fun onPuertaClaustroClicked() {
        _soundEvent.value = R.raw.abrir_puerta
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_claustro))
        _navigationEvent.value = PasilloNavigationEvent.ToClaustro
    }

    fun onBackClicked() {
        locationViewModel.updateLocation(getApplication<Application>().getString(R.string.location_camino))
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
    private val application: Application,
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(PasilloViewModel::class.java)) {
            return PasilloViewModel(application, gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException(application.getString(R.string.unknown_viewmodel_class))
    }
}
