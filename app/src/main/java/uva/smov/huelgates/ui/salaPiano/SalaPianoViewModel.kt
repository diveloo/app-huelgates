package uva.smov.huelgates.ui.salaPiano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SalaPianoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // Imagen de fondo
    private val _salaImage = MutableLiveData<Int>()
    val salaImage: LiveData<Int> = _salaImage

    // Visibilidad de la Gema Morada
    private val _isGemaMoradaVisible = MutableLiveData<Boolean>(false)
    val isGemaMoradaVisible: LiveData<Boolean> = _isGemaMoradaVisible

    // Mensajes y Sonidos
    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent


    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // 1. Fondo (Partitura o no)
        val isPartituraPlaced = gameViewModel.isPartituraPlaced.value == true
        if (isPartituraPlaced) {
            _salaImage.value = R.drawable.salapiano_con
        } else {
            _salaImage.value = R.drawable.salapiano_sin // sala_piano normal
        }

        // 2. Gema Morada (Debajo del taburete)
        // Aparece SI: El piano está resuelto Y NO tenemos la gema aún
        val isPianoPuzzleSolved = gameViewModel.isPianoPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem("GEMA_MORADA")

        if (isPianoPuzzleSolved && !hasGema) {
            _isGemaMoradaVisible.value = true
        } else {
            _isGemaMoradaVisible.value = false
        }
    }

    // --- ACCIONES ---
    fun onGemaMoradaClicked() {
        // Recoger gema
        gameViewModel.addItem("GEMA_MORADA")

        // Actualizar UI
        _isGemaMoradaVisible.value = false
        _soundEvent.value = R.raw.item_pickup // Asegúrate de tener este sonido o usa null
        _messageEvent.value = "Has conseguido la Gema Morada"
    }

    // Limpieza
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

// Factory (Igual que tenías)
class SalaPianoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return SalaPianoViewModel(gameViewModel) as T
    }
}
