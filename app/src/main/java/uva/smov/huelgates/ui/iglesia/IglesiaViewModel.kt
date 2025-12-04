package uva.smov.huelgates.ui.iglesia

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class IglesiaViewModel(
    application: Application,
    private val gameViewModel: GameViewModel
) : AndroidViewModel(application) {

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    fun checkInitialState() {
        // Lógica de Pistas
        if (gameViewModel.hasItem(getApplication<Application>().getString(R.string.item_gema_naranja))) {
            _hintText.value = getApplication<Application>().getString(R.string.hint_iglesia_side)
        } else {
            _hintText.value = getApplication<Application>().getString(R.string.hint_iglesia_altar)
        }
    }

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

class IglesiaViewModelFactory(private val application: Application, private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(IglesiaViewModel::class.java)) {
            return IglesiaViewModel(application, gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
