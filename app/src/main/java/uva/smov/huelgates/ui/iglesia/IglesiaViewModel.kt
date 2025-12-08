package uva.smov.huelgates.ui.iglesia

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

sealed class IglesiaNavigationEvent {
    object ToSepulcro : IglesiaNavigationEvent()
}

class IglesiaViewModel(
    application: Application,
    private val gameViewModel: GameViewModel
) : AndroidViewModel(application) {

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // Navegación (Nuevo)
    private val _navigationEvent = MutableLiveData<IglesiaNavigationEvent?>()
    val navigationEvent: LiveData<IglesiaNavigationEvent?> = _navigationEvent

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    // Anti-spam
    private var lastMessageTime: Long = 0
    private val MESSAGE_COOLDOWN = 2000L

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_LLAVE = "LLAVE"
    private val ID_GEMA_NARANJA = "GEMA_NARANJA"

    fun checkInitialState() {
        // Lógica de Pistas - Usamos ID FIJO
        if (gameViewModel.hasItem(ID_GEMA_NARANJA)) {
            _hintText.value = getApplication<Application>().getString(R.string.hint_iglesia_side)
        } else {
            _hintText.value = getApplication<Application>().getString(R.string.hint_iglesia_altar)
        }
    }

    // --- ACCIÓN PUERTA LATERAL (SEPULCRO) ---
    fun onPuertaSepulcroClicked() {
        // Verificar si la puerta está desbloqueada
        val isUnlocked = gameViewModel.isChurchDoorUnlocked.value == true

        if (isUnlocked) {
            // Si está desbloqueada, entramos
            _soundEvent.value = R.raw.abrir_puerta
            _navigationEvent.value = IglesiaNavigationEvent.ToSepulcro
        } else {
            // Si está bloqueada, intentamos usar la llave
            // Usamos ID FIJO
            val isEquipped = gameViewModel.isItemEquipped(ID_LLAVE)
            val hasItem = gameViewModel.hasItem(ID_LLAVE)

            if (isEquipped) {
                // Tengo la llave EQUIPADA -> Abrir
                openChurchDoor(ID_LLAVE)
            } else if (hasItem) {
                // Tengo la llave PERO NO EQUIPADA -> Aviso
                showMessageWithDelay("Tienes la llave. ¡Equípala para usarla!")
            } else {
                // No tengo la llave -> Bloqueada
                _soundEvent.value = R.raw.puerta_cerrada
                showMessageWithDelay(getApplication<Application>().getString(R.string.msg_door_locked))
            }
        }
    }

    private fun openChurchDoor(llaveId: String) {
        _soundEvent.value = R.raw.abrir_puerta

        // Marcamos la puerta como abierta globalmente
        gameViewModel.setChurchDoorUnlocked(true)

        // Consumimos la llave
        gameViewModel.removeItem(llaveId)

        // Navegamos
        _navigationEvent.value = IglesiaNavigationEvent.ToSepulcro
    }

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    private fun showMessageWithDelay(msg: String) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {
            _messageEvent.value = msg
            lastMessageTime = currentTime
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigationEvent.value = null }
}

class IglesiaViewModelFactory(private val application: Application, private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(IglesiaViewModel::class.java)) {
            return IglesiaViewModel(application, gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
