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

    // ... (Tus otros LiveData: _backgroundImage, _hideInteractButton, etc. igual que antes) ...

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

    // --- INICIALIZACIÓN (Igual que antes) ---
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

    // --- ACCIONES (onInteractClicked, onCofreCerradoClicked, onGemaClicked IGUAL que antes) ---
    fun onInteractClicked() {
        if (gameViewModel.hasItem("PALA")) {
            gameViewModel.setClaustroChestDugUp(true)
            checkInitialState()
            _messageEvent.value = "Has desenterrado un cofre antiguo."
        } else {
            _messageEvent.value = "La tierra está muy dura. Necesito una herramienta."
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
        _messageEvent.value = "Has conseguido la Gema Azul"
        checkInitialState()
    }

    // --- NUEVA LÓGICA DEL PUZZLE ---
    // Ahora recibimos el string completo del EditText
    fun onPuzzleSubmitClicked(code: String) {
        if (code == CORRECT_CODE) {
            gameViewModel.setClaustroPuzzleSolved(true)
            _showPuzzle.value = false
            _soundEvent.value = R.raw.abrir_monasterio
            _messageEvent.value = "¡El cofre se ha abierto!"
            checkInitialState()
        } else {
            _messageEvent.value = "Código incorrecto"
            // No reseteamos nada visual, dejamos que el usuario borre o corrija
        }
    }

    fun onPuzzleCancelClicked() {
        _showPuzzle.value = false
    }

    // ... (Limpieza y Factory igual que antes) ...
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

class ClaustroCajaViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return ClaustroCajaViewModel(gameViewModel) as T
    }
}
