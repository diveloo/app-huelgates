package uva.smov.huelgates.ui.salaPiano.cajonPiano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class CajonPianoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isPuertaButtonVisible = MutableLiveData<Boolean>()
    val isPuertaButtonVisible: LiveData<Boolean> = _isPuertaButtonVisible

    private val _isLinternaButtonVisible = MutableLiveData<Boolean>()
    val isLinternaButtonVisible: LiveData<Boolean> = _isLinternaButtonVisible

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // Changed to Int? to handle resource IDs correctly
    private val _messageEvent = MutableLiveData<Int?>()
    val messageEvent: LiveData<Int?> = _messageEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // Control de spam de mensajes
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 2000L

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // Comprobamos si ya tenemos la linterna o si ya la gastamos
        val hasLinterna = gameViewModel.hasItem("LINTERNA")
        val consumedLinterna = gameViewModel.hasConsumedItem("LINTERNA")
        val yaRecogida = hasLinterna || consumedLinterna

        // El cajón empieza cerrado visualmente
        _backgroundImage.value = R.drawable.cajon_piano_cerrado

        // El botón de la puerta siempre visible al principio para poder abrirlo
        _isPuertaButtonVisible.value = true

        // El botón de coger linterna empieza oculto (hasta que abras)
        _isLinternaButtonVisible.value = false
    }

    // --- ACCIONES ---

    fun onAbrirPuertaClicked() {
        _isPuertaButtonVisible.value = false
        // _soundEvent.value = R.raw.sonido_puerta // Opcional

        // CAMBIO: Verificamos si la tiene O si ya la gastó
        val hasLinterna = gameViewModel.hasItem("LINTERNA")
        val consumedLinterna = gameViewModel.hasConsumedItem("LINTERNA")
        val yaRecogida = hasLinterna || consumedLinterna

        if (yaRecogida) {
            // Si ya la recogimos (o usamos), el cajón se abre pero está VACÍO
            _backgroundImage.value = R.drawable.cajon_piano_vacio
            _isLinternaButtonVisible.value = false
            showMessageWithDelay(R.string.msg_drawer_empty)
        } else {
            // Si no la hemos tocado nunca, aparece la linterna dentro
            _backgroundImage.value = R.drawable.cajon_piano_linterna
            _isLinternaButtonVisible.value = true
        }
    }

    fun onCogerLinternaClicked() {
        // Doble chequeo de seguridad
        val hasLinterna = gameViewModel.hasItem("LINTERNA")
        val consumedLinterna = gameViewModel.hasConsumedItem("LINTERNA")

        if (!hasLinterna && !consumedLinterna) {
            gameViewModel.addItem("LINTERNA")

            _soundEvent.value = R.raw.item_pickup
            showMessageWithDelay(R.string.msg_got_flashlight)

            // Actualizamos la vista al estado vacío
            _backgroundImage.value = R.drawable.cajon_piano_vacio
            _isLinternaButtonVisible.value = false
        }
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    private fun showMessageWithDelay(messageResId: Int) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = messageResId
            lastMessageTime = currentTime
        }
    }

    // --- LIMPIEZA ---
    fun onSoundHandled() { _soundEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

class CajonPianoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CajonPianoViewModel(gameViewModel) as T
    }
}
