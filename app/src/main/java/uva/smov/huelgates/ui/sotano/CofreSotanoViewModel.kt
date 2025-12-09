package uva.smov.huelgates.ui.sotano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class CofreSotanoViewModel(private val gameViewModel: GameViewModel) : ViewModel() {

    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isGemVisible = MutableLiveData<Boolean>()
    val isGemVisible: LiveData<Boolean> = _isGemVisible

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    fun checkPuzzleState() {
        val isSolved = gameViewModel.isSotanoPuzzleSolved.value == true
        val hasGem = gameViewModel.hasItem("GEMA_VERDE")

        if (isSolved) {
            _backgroundImage.value = R.drawable.cofre_sotano_abierto
            if (!hasGem) {
                _isGemVisible.value = true
            } else {
                _isGemVisible.value = false
            }
        } else {
            _backgroundImage.value = R.drawable.cofre
            _isGemVisible.value = false
        }
    }

    fun onGemClicked() {
        gameViewModel.addItem("GEMA_VERDE")
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = "Has conseguido la Gema Verde"
        checkPuzzleState() // Re-evaluar el estado para ocultar la gema
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

class CofreSotanoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CofreSotanoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CofreSotanoViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}