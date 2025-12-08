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
    private val _hintText = MutableLiveData<Int>()
    val hintText: LiveData<Int> = _hintText

    // LiveData para la visibilidad del botón de pista
    private val _isHintVisible = MutableLiveData<Boolean>(true)
    val isHintVisible: LiveData<Boolean> = _isHintVisible

    // LiveData para el estado de la gema
    private val _isGemaVisible = MutableLiveData<Boolean>(false)
    val isGemaVisible: LiveData<Boolean> = _isGemaVisible

    // LiveData para la imagen de fondo (Sala Piano)
    private val _backgroundRes = MutableLiveData<Int>()
    val backgroundRes: LiveData<Int> = _backgroundRes

    // CAMBIO: Any? para permitir String o Int
    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_PARTITURA = "PARTITURA"
    private val ID_LINTERNA = "LINTERNA"
    private val ID_GEMA_MORADA = "GEMA_MORADA"

    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }

    // --- Lógica de Inicialización ---
    fun checkHintState() {
        // Usamos ID FIJO
        val hasPartitura = gameViewModel.hasItem(ID_PARTITURA)
        val hasLinterna = gameViewModel.hasItem(ID_LINTERNA)
        val isPartituraPlaced = gameViewModel.isPartituraPlaced.value == true
        
        // Comprobar si el puzzle del piano ya fue resuelto
        val isPuzzleSolved = gameViewModel.isPianoPuzzleSolved.value == true
        // Usamos ID FIJO
        val hasGema = gameViewModel.hasItem(ID_GEMA_MORADA)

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
        if (hasGema && hasLinterna) {
            // Si ya tiene la gema y la linterna, ocultamos el botón de pista
            _isHintVisible.value = false
        } else {
            _isHintVisible.value = true
            
            if (isPuzzleSolved && !hasGema) {
                 // Si resolvió el puzzle pero no cogió la gema
                 _hintText.value = R.string.hint_piano_solved
            } else if (isPartituraPlaced && !isPuzzleSolved) {
                 // Si la partitura está colocada pero el puzzle no está resuelto
                 _hintText.value = R.string.hint_piano_sheet_placed
            } else if (hasPartitura && !isPartituraPlaced) {
                 // Tiene partitura pero NO la ha colocado
                 _hintText.value = R.string.hint_piano_missing_sheet
            } else {
                 // No tiene partitura
                 if (!hasLinterna) {
                     // Si NO tiene la linterna, pista sobre cajones
                     _hintText.value = R.string.hint_piano_drawers
                 } else {
                     // Si ya tiene la linterna (y no tiene partitura)
                     // Evitar pista de cajones. Mostrar pista sobre el piano.
                     _hintText.value = R.string.hint_piano_missing_sheet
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
        // Recoger la gema - Usamos ID FIJO
        gameViewModel.addItem(ID_GEMA_MORADA)
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = R.string.msg_got_purple_gem
        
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