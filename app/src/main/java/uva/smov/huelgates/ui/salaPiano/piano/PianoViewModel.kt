package uva.smov.huelgates.ui.salaPiano.piano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class PianoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val _pianoImage = MutableLiveData<Int>()
    val pianoImage: LiveData<Int> = _pianoImage

    private val _isPuzzleVisible = MutableLiveData<Boolean>(false)
    val isPuzzleVisible: LiveData<Boolean> = _isPuzzleVisible

    private val _puzzleDisplayText = MutableLiveData<String>("")
    val puzzleDisplayText: LiveData<String> = _puzzleDisplayText

    private val _playNoteEvent = MutableLiveData<Int?>()
    val playNoteEvent: LiveData<Int?> = _playNoteEvent

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _puzzleSolvedEvent = MutableLiveData<Boolean>()
    val puzzleSolvedEvent: LiveData<Boolean> = _puzzleSolvedEvent

    // Lógica interna
    private var inputActual = ""
    private val RESPUESTA_CORRECTA = "1500"

    fun checkInitialState() {
        val isPlaced = gameViewModel.isPartituraPlaced.value == true
        if (isPlaced) {
            // CORRECCIÓN: Asegúrate que el nombre del drawable es el correcto en tu proyecto
            // En pasos anteriores usamos "piano_con_partitura" o "piano_partitura"
            // Usa el que tengas en tu carpeta res/drawable
            _pianoImage.value = R.drawable.piano_partitura
        } else {
            _pianoImage.value = R.drawable.piano_vacio
        }
    }

    fun onPartituraAreaClicked() {
        val isPlaced = gameViewModel.isPartituraPlaced.value == true

        // CORRECCIÓN: Usamos 'isPianoSolved' (sin Puzzle)
        val isSolved = gameViewModel.isPianoPuzzleSolved.value == true

        if (isSolved) {
            _messageEvent.value = "Ya he tocado esta melodía. Suena algo en la habitación..."
            return
        }

        if (isPlaced) {
            _isPuzzleVisible.value = true
            inputActual = ""
            _puzzleDisplayText.value = ""
        } else {
            if (gameViewModel.hasItem("PARTITURA")) {
                gameViewModel.setPartituraPlaced(true)
                _pianoImage.value = R.drawable.piano_partitura
                _messageEvent.value = "Has colocado la partitura."
            } else {
                _messageEvent.value = "Necesitas una partitura."
            }
        }
    }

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

    fun onVerifyClicked() {
        if (inputActual == RESPUESTA_CORRECTA) {
            // CORRECCIÓN CLAVE: Actualizamos la variable correcta
            gameViewModel.setPianoPuzzleSolved(true)

            _puzzleSolvedEvent.value = true
            _isPuzzleVisible.value = false
            _messageEvent.value = "¡Melodía Correcta! Ha aparecido algo debajo del taburete..."
        } else {
            _messageEvent.value = "Melodía incorrecta"
            inputActual = ""
            _puzzleDisplayText.value = ""
        }
    }

    fun onNoteHandled() { _playNoteEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSolvedHandled() { _puzzleSolvedEvent.value = false }
}

class PianoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return PianoViewModel(gameViewModel) as T
    }
}
