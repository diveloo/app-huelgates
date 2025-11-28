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

    // Visibilidad Gema Naranja
    private val _isGemaNaranjaVisible = MutableLiveData<Boolean>(false)
    val isGemaNaranjaVisible: LiveData<Boolean> = _isGemaNaranjaVisible

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // ★ NUEVO: LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    fun checkInitialState() {
        // Aparece si: Puzzle Candelabros resuelto Y NO tenemos la gema
        val isSolved = gameViewModel.isCandelabrosPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem("GEMA_NARANJA")

        if (isSolved && !hasGema) {
            _isGemaNaranjaVisible.value = true
        } else {
            _isGemaNaranjaVisible.value = false
        }

        // Lógica de Pistas
        if (hasGema) {
            _hintText.value = "Parece que hay una puerta lateral..."
        } else {
            _hintText.value = "¿Qué habrá en el altar?"
        }
    }

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }
    fun onGemaClicked() {
        gameViewModel.addItem("GEMA_NARANJA")
        _isGemaNaranjaVisible.value = false
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = "¡Has conseguido la GEMA NARANJA de la corona!"

        // Actualizar pista al coger la gema
        _hintText.value = "Parece que hay una puerta lateral..."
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
