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

    // --- LIVEDATA ---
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

    // --- LOGICA ---
    private var inputActual = ""
    private val RESPUESTA_CORRECTA = "1500"

    fun checkInitialState() {
        // Usamos == true para evitar nulos
        val isPlaced = gameViewModel.isPartituraPlaced.value == true

        if (isPlaced) {
            _pianoImage.value = R.drawable.piano_partitura
        } else {
            _pianoImage.value = R.drawable.piano_vacio
        }
    }

    fun onPartituraAreaClicked() {
        // Usamos == true para evitar nulos
        val isPlaced = gameViewModel.isPartituraPlaced.value == true

        if (isPlaced) {
            // ESTADO 3: PUZLE
            _isPuzzleVisible.value = true
            inputActual = ""
            _puzzleDisplayText.value = ""
        } else {
            // ESTADO 1 o 2
            if (gameViewModel.hasItem("PARTITURA")) {
                // TIENE PARTITURA
                gameViewModel.setPartituraPlaced(true)
                _pianoImage.value = R.drawable.piano_partitura
                _messageEvent.value = "Has colocado la partitura en el atril."
            } else {
                // NO TIENE PARTITURA (Aquí es donde se te cerraba)
                _messageEvent.value = "No puedes tocar sin saber qué tocar. Necesitas una partitura."
            }
        }
    }

    // ... Resto de métodos (onClosePuzzleClicked, onNoteClicked...) siguen igual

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
            _puzzleSolvedEvent.value = true
            _isPuzzleVisible.value = false
            _messageEvent.value = "¡Melodía Correcta!"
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

// Factory
class PianoViewModelFactory(private val gameViewModel: GameViewModel) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return PianoViewModel(gameViewModel) as T
    }
}
