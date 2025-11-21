package uva.smov.huelgates.ui.claustro.claustroCaja

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class ClaustroCajaViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _showPuzzle = MutableLiveData<Boolean>(false)
    val showPuzzle: LiveData<Boolean> = _showPuzzle

    private val _hideInteractButton = MutableLiveData<Boolean>(false)
    val hideInteractButton: LiveData<Boolean> = _hideInteractButton

    private val _isGemaVisible = MutableLiveData<Boolean>(false)
    val isGemaVisible: LiveData<Boolean> = _isGemaVisible

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val CORRECT_CODE = "735"

    // --- NUEVO: Variables para el control de tiempo (Delay) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L // 1.5 segundos de espera

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true
        val isPuzzleSolved = gameViewModel.isClaustroPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem("GEMA_AZUL")

        _showPuzzle.value = false

        if (hasGema) {
            _backgroundImage.value = R.drawable.cofre_claustro_abierto
            _hideInteractButton.value = true
            _isGemaVisible.value = false
        } else if (isPuzzleSolved) {
            _backgroundImage.value = R.drawable.cofre_claustro_abierto
            _hideInteractButton.value = true
            _isGemaVisible.value = true
        } else if (isDugUp) {
            _backgroundImage.value = R.drawable.cerradura_claustro
            _hideInteractButton.value = true
            _isGemaVisible.value = false
        } else {
            _backgroundImage.value = R.drawable.claustro_sin_cofre_izq
            _hideInteractButton.value = false
            _isGemaVisible.value = false
        }
    }

    // --- ACCIONES ---
    fun onInteractClicked() {
        if (gameViewModel.hasItem("PALA")) {
            gameViewModel.setClaustroChestDugUp(true)
            checkInitialState()
            // Aquí usamos el delay por si pulsan muchas veces el botón de interactuar rápido
            showMessageWithDelay("Has desenterrado un cofre antiguo.")
        } else {
            showMessageWithDelay("La tierra está muy dura. Necesito una herramienta.")
        }
    }

    fun onCofreCerradoClicked() {
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true
        val isSolved = gameViewModel.isClaustroPuzzleSolved.value == true
        if (isDugUp && !isSolved) {
            _showPuzzle.value = true
        }
    }

    fun onGemaClicked() {
        gameViewModel.addItem("GEMA_AZUL")
        _soundEvent.value = R.raw.item_pickup

        // Usamos showMessageWithDelay aunque al recogerla desaparece el botón,
        // es buena práctica por si hubiera lag.
        showMessageWithDelay("Has conseguido la Gema Azul")

        checkInitialState()
    }

    // --- LÓGICA DEL PUZZLE ---
    fun onPuzzleSubmitClicked(code: String) {
        if (code == CORRECT_CODE) {
            gameViewModel.setClaustroPuzzleSolved(true)
            _showPuzzle.value = false
            _soundEvent.value = R.raw.abrir_monasterio

            // Mensaje directo (sin delay) porque es un evento importante y único
            _messageEvent.value = "¡El cofre se ha abierto!"

            checkInitialState()
        } else {
            // Aquí usamos el delay para evitar spam si le dan a "Enviar" muchas veces
            showMessageWithDelay("Código incorrecto")
        }
    }

    fun onPuzzleCancelClicked() {
        _showPuzzle.value = false
    }

    // --- NUEVO: Función auxiliar para controlar el spam de mensajes ---
    private fun showMessageWithDelay(message: String) {
        val currentTime = System.currentTimeMillis()
        // Si ha pasado más tiempo que el delay definido, mostramos el mensaje
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    // --- LIMPIEZA ---
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

class ClaustroCajaViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return ClaustroCajaViewModel(gameViewModel) as T
    }
}
