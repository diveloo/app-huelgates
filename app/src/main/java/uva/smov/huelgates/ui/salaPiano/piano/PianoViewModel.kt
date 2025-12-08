package uva.smov.huelgates.ui.salaPiano.piano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

class PianoViewModel(
    private val gameViewModel: GameViewModel,
    private val repository: FirestoreRepository
) : ViewModel() {

    // --- LiveData Visuales ---
    private val _pianoImage = MutableLiveData<Int>()
    val pianoImage: LiveData<Int> = _pianoImage

    private val _isPuzzleVisible = MutableLiveData<Boolean>(false)
    val isPuzzleVisible: LiveData<Boolean> = _isPuzzleVisible

    private val _problemEnunciado = MutableLiveData<String>()
    val problemEnunciado: LiveData<String> = _problemEnunciado

    private val _problemImageUrl = MutableLiveData<String?>()
    val problemImageUrl: LiveData<String?> = _problemImageUrl

    // Nuevo: visibilidad de la imagen superpuesta
    private val _isImageVisible = MutableLiveData<Boolean>(false)
    val isImageVisible: LiveData<Boolean> = _isImageVisible

    private val _puzzleDisplayText = MutableLiveData<String>("")
    val puzzleDisplayText: LiveData<String> = _puzzleDisplayText

    // CAMBIO: Any? para permitir String (mensajes dinámicos) o Int (Resource IDs)
    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _playNoteEvent = MutableLiveData<Int?>()
    val playNoteEvent: LiveData<Int?> = _playNoteEvent

    private val _puzzleSolvedEvent = MutableLiveData<Boolean>()
    val puzzleSolvedEvent: LiveData<Boolean> = _puzzleSolvedEvent

    // LiveData para la visibilidad del botón de pista
    private val _isHintAvailable = MutableLiveData<Boolean>(false)
    val isHintAvailable: LiveData<Boolean> = _isHintAvailable

    // --- Variables Internas ---
    private var inputActual = ""
    private var respuestaCorrecta = "1500" // Valor por defecto
    private var pistaProblema: String? = null

    // Control de spam de mensajes
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 2000L

    // --- Inicialización ---
    fun checkInitialState() {
        val isPlaced = gameViewModel.isPartituraPlaced.value == true
        _pianoImage.value = if (isPlaced) R.drawable.piano_partitura else R.drawable.piano_vacio
        _isPuzzleVisible.value = false
    }

    // --- Acción Principal ---
    fun onPartituraAreaClicked() {
        val isPlaced = gameViewModel.isPartituraPlaced.value == true
        val isSolved = gameViewModel.isPianoPuzzleSolved.value == true

        if (isSolved) {
            showMessageWithDelay(R.string.msg_melody_played)
            return
        }

        if (isPlaced) {
            gameViewModel.setToolsVisible(false)
            loadFirebaseProblem()
        } else {
            if (gameViewModel.isItemEquipped("PARTITURA")) {
                gameViewModel.setPartituraPlaced(true)
                _pianoImage.value = R.drawable.piano_partitura
                showMessageWithDelay(R.string.msg_sheet_placed)
                
                // Consumimos la partitura al colocarla
                gameViewModel.removeItem("PARTITURA") 
            } else {
                showMessageWithDelay(R.string.msg_need_sheet)
            }
        }
    }

    // --- CARGA DESDE FIREBASE (MODIFICADO) ---
    private fun loadFirebaseProblem() {
        _isLoading.value = true
        val gameId = gameViewModel.currentGameId.value
        if (gameId == null) {
            _isLoading.value = false
            showMessageWithDelay("Error: No se ha iniciado una partida.")
            return
        }

        repository.getGameById(gameId,
            onSuccess = { game ->
                _isLoading.value = false
                if (game == null) {
                    showMessageWithDelay("Error al cargar la partida.")
                    return@getGameById
                }

                // Busca el problema del piano DENTRO de la lista de la partida
                val pianoProblem = game.problems.find { it.ordenInt == ProblemOrder.PIANO.id }

                if (pianoProblem != null) {
                    respuestaCorrecta = pianoProblem.solucion.toString().trim()
                    _problemEnunciado.value = pianoProblem.enunciado
                    _problemImageUrl.value = pianoProblem.urlImagenAdjunta
                    pistaProblema = pianoProblem.pista

                    _isHintAvailable.value = !pistaProblema.isNullOrEmpty()

                    _isPuzzleVisible.value = true
                    _isImageVisible.value = false // Asegurar que empieza oculta
                    inputActual = ""
                    _puzzleDisplayText.value = ""

                    _pianoImage.value = R.drawable.piano_partitura
                } else {
                    _isHintAvailable.value = false
                    _problemImageUrl.value = null
                    showMessageWithDelay("No se encontró el problema del piano en esta partida.")
                }
            },
            onFailure = { exception ->
                _isLoading.value = false
                _isHintAvailable.value = false
                showMessageWithDelay("Error de conexión: ${exception.message}")
            }
        )
    }

    fun onHintClicked() {
        if (!pistaProblema.isNullOrEmpty()) {
            showMessageWithDelay("Pista: $pistaProblema")
            gameViewModel.applyPenaltyFormulaHint()
        } else {
            showMessageWithDelay("No hay pistas disponibles para este problema.")
        }
    }

    fun onToggleImageClicked() {
        if (_problemImageUrl.value != null) {
            _isImageVisible.value = !(_isImageVisible.value ?: false)
        }
    }

    // --- Lógica del Puzzle ---
    fun onVerifyClicked() {
        if (inputActual == respuestaCorrecta) {
            gameViewModel.setPianoPuzzleSolved(true)
            _puzzleSolvedEvent.value = true
            _isPuzzleVisible.value = false
            _isHintAvailable.value = false
            _messageEvent.value = R.string.msg_melody_correct
            _pianoImage.value = R.drawable.piano_partitura
            gameViewModel.setToolsVisible(true)
        } else {
            showMessageWithDelay(R.string.msg_melody_incorrect)
            gameViewModel.applyPenaltyWrongAnswer()
            inputActual = ""
            _puzzleDisplayText.value = ""
        }
    }

    fun onClosePuzzleClicked() {
        _isPuzzleVisible.value = false
        _isHintAvailable.value = false
        _pianoImage.value = R.drawable.piano_partitura
        gameViewModel.setToolsVisible(true)
    }

    fun onNoteClicked(nota: Int) {
        _playNoteEvent.value = nota
        if (inputActual.length < 6) {
            inputActual += nota.toString()
            _puzzleDisplayText.value = inputActual
        }
    }

    fun onClearClicked() {
        inputActual = ""
        _puzzleDisplayText.value = ""
    }

    // CAMBIO: Acepta Any para recibir String o Int
    private fun showMessageWithDelay(message: Any) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    fun onNoteHandled() { _playNoteEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSolvedHandled() { _puzzleSolvedEvent.value = false }
}

class PianoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val repository = FirestoreRepository()
        return PianoViewModel(gameViewModel, repository) as T
    }
}
