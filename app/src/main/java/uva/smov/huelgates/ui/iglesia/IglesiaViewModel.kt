package uva.smov.huelgates.ui.iglesia

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class IglesiaViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    fun checkInitialState() {
        // Lógica de Pistas
        if (gameViewModel.hasItem("GEMA_NARANJA")) {
            _hintText.value = R.string.hint_iglesia_side.toString()
        } else {
            _hintText.value = R.string.hint_iglesia_altar.toString()
        }
    }

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

class IglesiaViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return IglesiaViewModel(gameViewModel) as T
    }
}
