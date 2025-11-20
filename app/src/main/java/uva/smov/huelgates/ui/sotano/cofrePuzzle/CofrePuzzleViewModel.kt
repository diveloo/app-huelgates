package uva.smov.huelgates.ui.sotano.cofrePuzzle

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class CofrePuzzleViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // --- LIVEDATA ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isPuzzleVisible = MutableLiveData<Boolean>(true)
    val isPuzzleVisible: LiveData<Boolean> = _isPuzzleVisible

    private val _isGemVisible = MutableLiveData<Boolean>(false)
    val isGemVisible: LiveData<Boolean> = _isGemVisible

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // El código correcto según el problema económico
    private val CORRECT_CODE = "70000"

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isSolved = gameViewModel.isSotanoPuzzleSolved.value == true
        val hasGem = gameViewModel.hasItem("GEMA_VERDE")

        if (isSolved) {
            // Cofre abierto
            _backgroundImage.value = R.drawable.cofre_sotano_abierto
            _isPuzzleVisible.value = false // Ocultamos el teclado y enunciado

            if (!hasGem) {
                // Si está abierto y no tengo la gema -> Mostrar gema
                _isGemVisible.value = true
            } else {
                // Ya tengo la gema -> Cofre vacío
                _isGemVisible.value = false
            }
        } else {
            // Cofre cerrado (Puzzle activo)
            _backgroundImage.value = R.drawable.cerradura_cofre
            _isPuzzleVisible.value = true
            _isGemVisible.value = false
        }
    }

    // --- ACCIONES ---

    fun onVerifyCode(input: String) {
        if (input == CORRECT_CODE) {
            // 1. Guardar estado global
            gameViewModel.setSotanoPuzzleSolved(true)

            // 2. Feedback
            _soundEvent.value = R.raw.abrir_monasterio // O sonido de cofre
            _messageEvent.value = "¡Código correcto! El cofre se ha abierto."

            // 3. Actualizar UI
            checkInitialState()
        } else {
            _messageEvent.value = "Código incorrecto. Revisa tus cálculos."
        }
    }

    fun onGemClicked() {
        gameViewModel.addItem("GEMA_VERDE")
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = "Has conseguido la Gema Verde"

        // Actualizar UI para que desaparezca la gema
        checkInitialState()
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // Limpieza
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
