package uva.smov.huelgates.ui.sotano.cofrePuzzle

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

class CofrePuzzleViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val repository = FirestoreRepository()

    // --- LIVEDATA ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isPuzzleVisible = MutableLiveData<Boolean>(true)
    val isPuzzleVisible: LiveData<Boolean> = _isPuzzleVisible

    private val _isGemVisible = MutableLiveData<Boolean>(false)
    val isGemVisible: LiveData<Boolean> = _isGemVisible

    // Changed to Any? so it can hold String or Int (Resource ID)
    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- LIVEDATA DE FIREBASE ---
    private val _problemEnunciado = MutableLiveData<String>()
    val problemEnunciado: LiveData<String> = _problemEnunciado

    private val _problemImageUrl = MutableLiveData<String?>()
    val problemImageUrl: LiveData<String?> = _problemImageUrl

    private val _isHintAvailable = MutableLiveData<Boolean>(false)
    val isHintAvailable: LiveData<Boolean> = _isHintAvailable

    // ★ NUEVO: Visibilidad de la imagen superpuesta
    private val _isImageVisible = MutableLiveData<Boolean>(false)
    val isImageVisible: LiveData<Boolean> = _isImageVisible

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private var correctCode = "70000"
    private var pistaProblema: String? = null

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isSolved = gameViewModel.isSotanoPuzzleSolved.value == true
        val hasGem = gameViewModel.hasItem("GEMA_VERDE")

        if (isSolved) {
            _backgroundImage.value = R.drawable.cofre_sotano_abierto
            _isPuzzleVisible.value = false
            _isHintAvailable.value = false

            if (!hasGem) {
                _isGemVisible.value = true
            } else {
                _isGemVisible.value = false
            }
        } else {
            _backgroundImage.value = R.drawable.cerradura_cofre
            _isPuzzleVisible.value = true
            _isGemVisible.value = false
            loadFirebaseProblem()
        }
    }

    private fun loadFirebaseProblem() {
        _isLoading.value = true
        val gameId = gameViewModel.currentGameId.value
        if (gameId == null) {
            _isLoading.value = false
            _problemEnunciado.value = "Error: No se ha iniciado una partida."
            return
        }

        repository.getGameById(gameId,
            onSuccess = { game ->
                _isLoading.value = false
                if (game == null) {
                    _problemEnunciado.value = "Error al cargar la partida."
                    return@getGameById
                }

                val sotanoProblem = game.problems.find { it.ordenInt == ProblemOrder.SOTANO.id }

                if (sotanoProblem != null) {
                    correctCode = sotanoProblem.solucion.toString().trim()
                    _problemEnunciado.value = sotanoProblem.enunciado
                    pistaProblema = sotanoProblem.pista
                    _problemImageUrl.value = sotanoProblem.urlImagenAdjunta
                    _isHintAvailable.value = !pistaProblema.isNullOrEmpty()
                    
                    // Asegurar que la imagen empieza oculta
                    _isImageVisible.value = false
                } else {
                    _problemEnunciado.value = "Error: No se encontraron datos del problema."
                    correctCode = "70000"
                    _problemImageUrl.value = null
                    _isHintAvailable.value = false
                }
            },
            onFailure = {
                _isLoading.value = false
                _problemEnunciado.value = "Error de conexión. Código manual requerido."
                correctCode = "70000"
                _problemImageUrl.value = null
                _isHintAvailable.value = false
            }
        )
    }

    fun onVerifyCode(input: String) {
        if (input.trim() == correctCode) {
            gameViewModel.setSotanoPuzzleSolved(true)
            _soundEvent.value = R.raw.abrir_monasterio
            _messageEvent.value = R.string.msg_code_correct_chest
            checkInitialState()
        } else {
            gameViewModel.applyPenaltyWrongAnswer()
            _soundEvent.value = R.raw.puerta_cerrada
            _messageEvent.value = R.string.msg_code_incorrect
        }
    }

    fun onHintClicked() {
        if (!pistaProblema.isNullOrEmpty()) {
            gameViewModel.applyPenaltyFormulaHint()
            _messageEvent.value = "Pista: $pistaProblema"
        } else {
            _messageEvent.value = "No hay pistas disponibles."
        }
    }

    // ★ NUEVO: Toggle imagen
    fun onToggleImageClicked() {
        if (_problemImageUrl.value != null) {
            _isImageVisible.value = !(_isImageVisible.value ?: false)
        }
    }

    fun onGemClicked() {
        gameViewModel.addItem("GEMA_VERDE")
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = R.string.msg_got_green_gem // Use Resource ID
        checkInitialState()
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

class CofrePuzzleViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CofrePuzzleViewModel(gameViewModel) as T
    }
}
