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

    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateToCofre = MutableLiveData<Boolean>()
    val navigateToCofre: LiveData<Boolean> = _navigateToCofre

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // LiveData para el texto de la pista (Resource ID)
    private val _hintText = MutableLiveData<Int>()
    val hintText: LiveData<Int> = _hintText

    // ★ NUEVO: LiveData para la visibilidad del botón de pista
    private val _isHintVisible = MutableLiveData<Boolean>()
    val isHintVisible: LiveData<Boolean> = _isHintVisible

    // --- VARIABLES PARA CONTROL DE COOLDOWN (Anti-Spam) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_COOLDOWN = 2000L // 2 segundos de espera

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_LINTERNA = "LINTERNA"

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isLightOn = gameViewModel.isSotanoLightOn.value == true
        val hasLinterna = gameViewModel.hasItem(ID_LINTERNA)

        // Actualizamos la pista y su visibilidad
        updateHint(hasLinterna, isLightOn)
        _isHintVisible.value = (hasLinterna || isLightOn)

        if (isLightOn) {
            _backgroundImage.value = R.drawable.sotano
            _isInterruptorEnabled.value = false
            _isCofreEnabled.value = true
        }
        else if (gameViewModel.isItemEquipped(ID_LINTERNA)) {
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
        val isLanternEquipped = gameViewModel.isItemEquipped(ID_LINTERNA)
        val hasLinternaInInventory = gameViewModel.hasItem(ID_LINTERNA)

        // Actualizamos la pista
        updateHint(hasLinternaInInventory, isLightOn)

        // Lógica de visibilidad de la pista (si hay luz o tenemos linterna aunque no esté equipada)
        _isHintVisible.value = (hasLinternaInInventory || isLightOn)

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
    private fun updateHint(hasLinterna: Boolean, isLightOn: Boolean) {
        _hintText.value = when {
            isLightOn -> R.string.hint_sotano_light_on // Luz encendida: objetivo cofres
            hasLinterna -> R.string.hint_sotano_flashlight // Luz apagada pero tengo linterna
            else -> R.string.hint_sotano_dark // Luz apagada y sin linterna
        }
    }

    // --- ACCIONES ---

    fun onInterruptorClicked() {
        gameViewModel.setSotanoLightOn(true)
        // No consumimos la linterna (herramienta)
        _soundEvent.value = R.raw.interruptor

        _backgroundImage.value = R.drawable.sotano
        _isInterruptorEnabled.value = false
        _isCofreEnabled.value = true
        
        // Al encender la luz, aseguramos que la pista es visible y correcta
        _isHintVisible.value = true
        _hintText.value = R.string.hint_sotano_light_on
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
        val hasLinterna = gameViewModel.hasItem(ID_LINTERNA)

        // 2. Solo si está oscuro y no tenemos luz
        if (!isLightOn && !hasLinterna) {

            // 3. Comprobamos COOLDOWN
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastMessageTime > MESSAGE_COOLDOWN) {

                _messageEvent.value = R.string.hint_sotano_dark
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
