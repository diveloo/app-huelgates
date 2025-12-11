package uva.smov.huelgates.ui.sotano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SotanoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isInterruptorEnabled = MutableLiveData<Boolean>()
    val isInterruptorEnabled: LiveData<Boolean> = _isInterruptorEnabled

    private val _isCofreEnabled = MutableLiveData<Boolean>()
    val isCofreEnabled: LiveData<Boolean> = _isCofreEnabled

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateToCofre = MutableLiveData<Boolean>()
    val navigateToCofre: LiveData<Boolean> = _navigateToCofre

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    // LiveData para la visibilidad del botón de pista
    private val _isHintVisible = MutableLiveData<Boolean>()
    val isHintVisible: LiveData<Boolean> = _isHintVisible

    // --- VARIABLES PARA CONTROL DE COOLDOWN (Anti-Spam) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_COOLDOWN = 2000L // 2 segundos de espera

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isLightOn = gameViewModel.isSotanoLightOn.value == true
        val isPuzzleSolved = gameViewModel.isSotanoPuzzleSolved.value == true

        // CORRECCIÓN: Comprobamos si la tiene o si ya la ha usado
        val hasLinternaInventory = gameViewModel.hasItem("LINTERNA")
        val hasLinternaConsumed = gameViewModel.hasConsumedItem("LINTERNA")
        val isLinternaFound = hasLinternaInventory || hasLinternaConsumed

        // Actualizamos la pista y su visibilidad
        updateHint(isLinternaFound, isLightOn)

        // Mostramos el botón de pista si hay luz O si hemos encontrado la linterna, Y el puzle NO está resuelto
        _isHintVisible.value = (isLinternaFound || isLightOn) && !isPuzzleSolved

        if (isLightOn) {
            _backgroundImage.value = R.drawable.sotano
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = true
        }
        else if (gameViewModel.isItemEquipped("LINTERNA")) {
            _backgroundImage.value = R.drawable.sotano_interruptor
            _isInterruptorEnabled.value = true
            _isCofreEnabled.value = false
        }
        else {
            _backgroundImage.value = R.drawable.sotano_oscuro
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = false
        }
    }

    fun refreshState() {
        val isLightOn = gameViewModel.isSotanoLightOn.value == true
        val isLanternEquipped = gameViewModel.isItemEquipped("LINTERNA")
        val isPuzzleSolved = gameViewModel.isSotanoPuzzleSolved.value == true

        // CORRECCIÓN: Comprobamos inventario y consumidos
        val hasLinternaInventory = gameViewModel.hasItem("LINTERNA")
        val hasLinternaConsumed = gameViewModel.hasConsumedItem("LINTERNA")
        val isLinternaFound = hasLinternaInventory || hasLinternaConsumed

        // Actualizamos la pista
        updateHint(isLinternaFound, isLightOn)

        // Lógica de visibilidad de la pista: Ocultar si ya se resolvió el puzle
        _isHintVisible.value = (isLinternaFound || isLightOn) && !isPuzzleSolved

        if (isLightOn) {
            // CASO 1: Luz encendida -> Vemos
            _backgroundImage.value = R.drawable.sotano
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = true
        }
        else if (isLanternEquipped) {
            // CASO 2: Luz apagada PERO Linterna en la mano -> Vemos el interruptor
            _backgroundImage.value = R.drawable.sotano_interruptor
            _isInterruptorEnabled.value = true
            _isCofreEnabled.value = false
        }
        else {
            // CASO 3: Luz apagada y sin linterna en la mano -> Oscuridad total
            _backgroundImage.value = R.drawable.sotano_oscuro
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = false
        }
    }

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    private fun updateHint(hasLinternaFound: Boolean, isLightOn: Boolean) {
        _hintText.value = when {
            isLightOn -> "¿Habrá algo en los cofres?" // Luz encendida: objetivo cofres
            hasLinternaFound -> "Debería buscar un interruptor..." // Luz apagada pero tengo (o tuve) linterna
            else -> "Está muy oscuro. Necesito una fuente de luz." // Luz apagada y sin linterna
        }
    }

    // --- ACCIONES ---

    fun onInterruptorClicked() {
        gameViewModel.setSotanoLightOn(true)
        gameViewModel.removeItem("LINTERNA")
        _soundEvent.value = R.raw.interruptor

        _backgroundImage.value = R.drawable.sotano
        _isInterruptorEnabled.value = false
        _isCofreEnabled.value = true

        // Al encender la luz, aseguramos que la pista es visible (si no está resuelto el puzle)
        val isPuzzleSolved = gameViewModel.isSotanoPuzzleSolved.value == true
        _isHintVisible.value = !isPuzzleSolved
        if (!isPuzzleSolved) {
            _hintText.value = "¿Habrá algo en los cofres?"
        }
    }

    fun onCofreClicked() {
        _navigateToCofre.value = true
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    fun onScreenClickedEnOscuridad() {
        // 1. Obtenemos estado
        val isLightOn = gameViewModel.isSotanoLightOn.value == true

        // CORRECCIÓN: Usamos la lógica compuesta
        val hasLinternaInventory = gameViewModel.hasItem("LINTERNA")
        val hasLinternaConsumed = gameViewModel.hasConsumedItem("LINTERNA")
        val isLinternaFound = hasLinternaInventory || hasLinternaConsumed

        // 2. Solo si está oscuro y NO hemos encontrado la linterna nunca
        // (Si ya la tenemos pero no está equipada, no mostramos mensaje de "necesito luz",
        //  el usuario ya sabe que la tiene que equipar o buscar interruptor por la pista).
        if (!isLightOn && !isLinternaFound) {

            // 3. Comprobamos COOLDOWN
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {

                _messageEvent.value = "Está demasiado oscuro. Necesito una fuente de luz."

                // Actualizamos el tiempo
                lastMessageTime = currentTime
            }
        }
    }

    // --- LIMPIEZA ---
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateToCofre.value = false; _navigateBack.value = false }
}

class SotanoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return SotanoViewModel(gameViewModel) as T
    }
}
