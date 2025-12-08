package uva.smov.huelgates.ui.claustro.claustroCaja

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

class ClaustroCajaViewModel(
    application: Application,
    private val gameViewModel: GameViewModel,
    private val repository: FirestoreRepository
) : AndroidViewModel(application) {

    // --- LiveData Visuales existentes ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _showPuzzle = MutableLiveData<Boolean>(false)
    val showPuzzle: LiveData<Boolean> = _showPuzzle

    private val _hideInteractButton = MutableLiveData<Boolean>(false)
    val hideInteractButton: LiveData<Boolean> = _hideInteractButton

    private val _isGemaVisible = MutableLiveData<Boolean>(false)
    val isGemaVisible: LiveData<Boolean> = _isGemaVisible

    // Changed to Any? to support both Int (R.string.id) and String
    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _problemEnunciado = MutableLiveData<String>()
    val problemEnunciado: LiveData<String> = _problemEnunciado

    private val _problemImageUrl = MutableLiveData<String?>()
    val problemImageUrl: LiveData<String?> = _problemImageUrl

    private val _isHintAvailable = MutableLiveData<Boolean>(false)
    val isHintAvailable: LiveData<Boolean> = _isHintAvailable

    // ★ NUEVO: Visibilidad de la imagen superpuesta
    private val _isImageVisible = MutableLiveData<Boolean>(false)
    val isImageVisible: LiveData<Boolean> = _isImageVisible

    // --- Variables internas ---
    private var correctCode = "735" // Valor por defecto por seguridad
    private var pistaProblema: String? = null

    // Control de spam de mensajes
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_PALA = "PALA"
    private val ID_GEMA_AZUL = "GEMA_AZUL"

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true
        val isPuzzleSolved = gameViewModel.isClaustroPuzzleSolved.value == true
        // Usamos ID FIJO
        val hasGema = gameViewModel.hasItem(ID_GEMA_AZUL)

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
        // Usamos ID FIJO
        if (gameViewModel.isItemEquipped(ID_PALA)) {
            gameViewModel.setClaustroChestDugUp(true)
            checkInitialState()
            _soundEvent.value = R.raw.excavar
            showMessageWithDelay(R.string.msg_chest_dug_up)

            // No consumimos la pala (herramienta reutilizable)
        } else {
            showMessageWithDelay(R.string.msg_earth_too_hard)
        }
    }

    fun onCofreCerradoClicked() {
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true
        val isSolved = gameViewModel.isClaustroPuzzleSolved.value == true

        if (isDugUp && !isSolved) {
            gameViewModel.setToolsVisible(false)
            loadFirebaseProblem()
        }
    }

    private fun loadFirebaseProblem() {
        _isLoading.value = true
        val gameId = gameViewModel.currentGameId.value
        if (gameId == null) {
            _isLoading.value = false
            showMessageWithDelay(R.string.error_loading_problems)
            return
        }

        repository.getGameById(gameId,
            onSuccess = { game ->
                _isLoading.value = false
                if (game == null) {
                    showMessageWithDelay(R.string.error_loading_game)
                    return@getGameById
                }

                val claustroProblem = game.problems.find { it.ordenInt == ProblemOrder.CLAUSTRO.id }

                if (claustroProblem != null) {
                    correctCode = claustroProblem.solucion.toString().trim()
                    _problemEnunciado.value = claustroProblem.enunciado
                    pistaProblema = claustroProblem.pista
                    _problemImageUrl.value = claustroProblem.urlImagenAdjunta
                    _isHintAvailable.value = !pistaProblema.isNullOrEmpty()

                    _isImageVisible.value = false
                } else {
                    _isHintAvailable.value = false
                    _problemImageUrl.value = null
                    showMessageWithDelay(R.string.error_loading_claustro_problem)
                }

                _showPuzzle.value = true
            },
            onFailure = {
                _isLoading.value = false
                _isHintAvailable.value = false
                _showPuzzle.value = true
                showMessageWithDelay(R.string.error_conexion)
            }
        )
    }

    // ★ NUEVO: Toggle imagen
    fun onToggleImageClicked() {
        if (_problemImageUrl.value != null) {
            _isImageVisible.value = !(_isImageVisible.value ?: false)
        }
    }

    // --- ACCIÓN MODIFICADA ---
    fun onGemaClicked() {
        // Usamos ID FIJO
        gameViewModel.addItem(ID_GEMA_AZUL)
        _soundEvent.value = R.raw.item_pickup
        showMessageWithDelay(R.string.msg_got_blue_gem)
        checkInitialState()
    }

    // --- ACCIÓN MODIFICADA ---
    fun onHintClicked() {
        if (!pistaProblema.isNullOrEmpty()) {
            gameViewModel.applyPenaltyFormulaHint()
            showMessageWithDelay(getApplication<Application>().getString(R.string.texto_pista_prefijo, pistaProblema))
        } else {
            showMessageWithDelay(R.string.no_pista_disponible)
        }
    }

    // --- LÓGICA DEL PUZZLE MODIFICADA ---
    fun onPuzzleSubmitClicked(code: String) {
        if (code == correctCode) {
            gameViewModel.setClaustroPuzzleSolved(true)
            _showPuzzle.value = false
            _isHintAvailable.value = false
            _soundEvent.value = R.raw.abrir_monasterio
            _messageEvent.value = R.string.msg_chest_opened
            gameViewModel.setToolsVisible(true)
            checkInitialState()
        } else {
            showMessageWithDelay(R.string.msg_wrong_code_penalty)
            gameViewModel.applyPenaltyWrongAnswer()
        }
    }

    fun onClosePuzzleClicked() {
        _showPuzzle.value = false
        _isHintAvailable.value = false
    }

    private fun showMessageWithDelay(message: Any) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

class ClaustroCajaViewModelFactory(private val application: Application, private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val repository = FirestoreRepository()
        return ClaustroCajaViewModel(application, gameViewModel, repository) as T
    }
}