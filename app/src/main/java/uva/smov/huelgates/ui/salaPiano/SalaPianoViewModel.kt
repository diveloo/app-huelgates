package uva.smov.huelgates.ui.salaPiano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SalaPianoViewModel(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModel() {

    // --- LiveData existentes (Sonidos, Navegación, etc.) ---
    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigationEvent = MutableLiveData<String?>()
    val navigationEvent: LiveData<String?> = _navigationEvent

    // LiveData para el texto de la pista
    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    // LiveData para la visibilidad del botón de pista
    private val _isHintVisible = MutableLiveData<Boolean>(true)
    val isHintVisible: LiveData<Boolean> = _isHintVisible

    // LiveData para el estado de la gema
    private val _isGemaVisible = MutableLiveData<Boolean>(false)
    val isGemaVisible: LiveData<Boolean> = _isGemaVisible

    // LiveData para la imagen de fondo (Sala Piano)
    private val _backgroundRes = MutableLiveData<Int>()
    val backgroundRes: LiveData<Int> = _backgroundRes

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    // --- Lógica de Inicialización ---
    fun checkHintState() {
        // Estado de la Partitura
        val hasPartitura = gameViewModel.hasItem("PARTITURA")
        val isPartituraPlaced = gameViewModel.isPartituraPlaced.value == true

        // CORRECCIÓN: Comprobamos si la linterna se tiene O se ha consumido
        val hasLinternaInventory = gameViewModel.hasItem("LINTERNA")
        val hasLinternaConsumed = gameViewModel.hasConsumedItem("LINTERNA")
        val isLinternaFound = hasLinternaInventory || hasLinternaConsumed

        // Estado del Puzzle y Gema
        val isPuzzleSolved = gameViewModel.isPianoPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem("GEMA_MORADA")

        // 1. Lógica de la Imagen de Fondo
        if (isPartituraPlaced) {
            _backgroundRes.value = R.drawable.salapiano_con
        } else {
            _backgroundRes.value = R.drawable.salapiano_sin
        }

        // 2. Lógica de la Gema Morada
        if (isPuzzleSolved && !hasGema) {
            _isGemaVisible.value = true
        } else {
            _isGemaVisible.value = false
        }

        // 3. Lógica de Pistas y Visibilidad del Botón
        // Si ya tiene la gema (puzzle piano hecho) Y ya encontró la linterna (cajones hechos)
        // entonces ya ha completado esta sala.
        if (hasGema && isLinternaFound) {
            _isHintVisible.value = false
        } else {
            _isHintVisible.value = true

            if (isPuzzleSolved && !hasGema) {
                // Si resolvió el puzzle pero no cogió la gema
                _hintText.value = "¡Mira debajo del taburete!"
            } else if (isPartituraPlaced && !isPuzzleSolved) {
                // Si la partitura está colocada pero el puzzle no está resuelto
                _hintText.value = "Intenta tocar la melodía de la partitura."
            } else if (hasPartitura && !isPartituraPlaced) {
                // Tiene partitura en mano pero NO la ha colocado
                _hintText.value = "¿No falta algo en el piano...?"
            } else {
                // No tiene partitura colocada ni en mano
                if (!isLinternaFound) {
                    // Si NO ha encontrado la linterna, pista sobre cajones
                    _hintText.value = "¿Qué habrá en los cajones de las estanterias?"
                } else {
                    // Si ya encontró la linterna (y no tiene partitura)
                    // Evitar pista de cajones. Mostrar pista genérica sobre el piano.
                    _hintText.value = "¿No falta algo en el piano...?"
                }
            }
        }
    }

    // --- Resto de funciones (existentes) ---
    fun onBackClicked() {
        locationViewModel.updateLocation("PASILLO")
        _navigationEvent.value = "PASILLO"
    }

    fun onPartituraClicked() {
        _navigationEvent.value = "PIANO"
    }

    fun onCajonPianoClicked() {
        _navigationEvent.value = "CAJON_PIANO"
    }

    fun onGemaMoradaClicked() {
        // Recoger la gema
        gameViewModel.addItem("GEMA_MORADA")
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = "¡Has conseguido la GEMA MORADA!"
        
        // Actualizar estado visual llamando a checkHintState para evaluar todo
        checkHintState()
    }

    // Limpieza
    fun onNavigationHandled() { _navigationEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onMessageHandled() { _messageEvent.value = null }
}

// Factory necesaria para pasar los ViewModels compartidos
class SalaPianoViewModelFactory(
    private val gameViewModel: GameViewModel,
    private val locationViewModel: LocationViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(SalaPianoViewModel::class.java)) {
            return SalaPianoViewModel(gameViewModel, locationViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
