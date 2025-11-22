package uva.smov.huelgates.ui.salaPiano.piano
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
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

    private val _puzzleDisplayText = MutableLiveData<String>("")
    val puzzleDisplayText: LiveData<String> = _puzzleDisplayText

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _playNoteEvent = MutableLiveData<Int?>()
    val playNoteEvent: LiveData<Int?> = _playNoteEvent

    private val _puzzleSolvedEvent = MutableLiveData<Boolean>()
    val puzzleSolvedEvent: LiveData<Boolean> = _puzzleSolvedEvent

    // --- Variables Internas ---
    private var inputActual = ""
    private var respuestaCorrecta = "1500" // Valor por defecto

    // Control de spam de mensajes
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 2000L

    // --- Inicialización ---
    fun checkInitialState() {
        val isPlaced = gameViewModel.isPartituraPlaced.value == true
        _pianoImage.value = if (isPlaced) R.drawable.piano_partitura else R.drawable.piano_vacio
    }

    // --- Acción Principal ---
    fun onPartituraAreaClicked() {
        val isPlaced = gameViewModel.isPartituraPlaced.value == true
        val isSolved = gameViewModel.isPianoPuzzleSolved.value == true

        if (isSolved) {
            showMessageWithDelay("Ya he tocado esta melodía.")
            return
        }

        if (isPlaced) {
            // Si la partitura está puesta, cargamos el problema
            loadFirebaseProblem()
        } else {
            if (gameViewModel.hasItem("PARTITURA")) {
                gameViewModel.setPartituraPlaced(true)
                _pianoImage.value = R.drawable.piano_partitura
                showMessageWithDelay("Has colocado la partitura.")
            } else {
                showMessageWithDelay("Necesitas una partitura.")
            }
        }
    }

    // --- CARGA DESDE FIREBASE (Reutilizando tu función) ---
    private fun loadFirebaseProblem() {
        _isLoading.value = true
        val templateId = gameViewModel.currentTemplateId.value ?: "sBmVIRrlyWfR0gONDafn"

        // Usamos tu función existente getProblemsForTemplate
        repository.getProblemsForTemplate(
            templateId = templateId,
            onUpdate = { problemsList ->
                _isLoading.value = false

                // Filtramos la lista localmente para encontrar el piano
                val pianoProblem = problemsList
                    .filter { it.ordenInt == ProblemOrder.PIANO.id } // 1. Cogemos todos los del claustro
                    .randomOrNull() // 2. Elegimos uno aleatorio

                if (pianoProblem != null) {
                    // Éxito: Actualizamos datos
                    respuestaCorrecta = pianoProblem.solucion.toString()
                    _problemEnunciado.value = pianoProblem.enunciado

                    // Mostramos UI
                    _isPuzzleVisible.value = true
                    inputActual = ""
                    _puzzleDisplayText.value = ""
                } else {
                    showMessageWithDelay("No se encontró el problema del piano en este nivel.")
                }
            },
            onError = { exception ->
                _isLoading.value = false
                showMessageWithDelay("Error de conexión: ${exception.message}")
            }
        )
    }

    // --- Lógica del Puzzle (Igual que antes) ---
    fun onVerifyClicked() {
        if (inputActual == respuestaCorrecta) {
            gameViewModel.setPianoPuzzleSolved(true)
            _puzzleSolvedEvent.value = true
            _isPuzzleVisible.value = false
            _messageEvent.value = "¡Melodía Correcta!" // Mensaje directo
        } else {
            showMessageWithDelay("Melodía incorrecta")
            inputActual = ""
            _puzzleDisplayText.value = ""
        }
    }

    // --- Funciones auxiliares ---
    fun onClosePuzzleClicked() { _isPuzzleVisible.value = false }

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

    private fun showMessageWithDelay(message: String) {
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
        // 1. Creamos la instancia del repositorio aquí
        val repository = FirestoreRepository()

        // 2. Se la pasamos al ViewModel junto con el gameViewModel
        return PianoViewModel(gameViewModel, repository) as T
    }
}

