package uva.smov.huelgates.ui.pasillo.cajonIzquierdo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class CajonIzquierdoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // Estados visuales
    private val _cajonImage = MutableLiveData<Int>()
    val cajonImage: LiveData<Int> = _cajonImage

    private val _isButtonAbrirEnabled = MutableLiveData<Boolean>()
    val isButtonAbrirEnabled: LiveData<Boolean> = _isButtonAbrirEnabled

    private val _showPartituraButton = MutableLiveData<Boolean>()
    val showPartituraButton: LiveData<Boolean> = _showPartituraButton

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // Estado interno local
    // 0: Cerrado, 1: Abierto con partitura, 2: Vacío
    private var estadoLocal = 0

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_PARTITURA = "PARTITURA"

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // CAMBIO: Comprobamos si la tiene actualmente O si ya la gastó
        // Usamos ID FIJO
        val hasPartitura = gameViewModel.hasItem(ID_PARTITURA)
        val consumedPartitura = gameViewModel.hasConsumedItem(ID_PARTITURA)

        val yaRecogida = hasPartitura || consumedPartitura

        if (yaRecogida) {
            // Si ya la recogimos alguna vez, el cajón aparece abierto y vacío
            estadoLocal = 2
            _cajonImage.value = R.drawable.cajon_pasillo_vacio
            _isButtonAbrirEnabled.value = false
            _showPartituraButton.value = false
        } else {
            // Si no la hemos tocado nunca, el cajón empieza cerrado
            estadoLocal = 0
            _cajonImage.value = R.drawable.cajon_pasillo_izq
            _isButtonAbrirEnabled.value = true
            _showPartituraButton.value = false
        }
    }

    // --- ACCIONES ---

    fun onAbrirCajonClicked() {
        if (estadoLocal == 0) {
            // Abrir cajón
            estadoLocal = 1
            _cajonImage.value = R.drawable.cajon_pasillo_abierto_partitura
            // _soundEvent.value = R.raw.sonido_cajon // Opcional

            _isButtonAbrirEnabled.value = false // Desactivamos botón abrir
            _showPartituraButton.value = true   // Mostramos partitura para coger
        }
    }

    fun onCogerPartituraClicked() {
        // CAMBIO: Doble comprobación de seguridad
        // Usamos ID FIJO
        val hasPartitura = gameViewModel.hasItem(ID_PARTITURA)
        val consumedPartitura = gameViewModel.hasConsumedItem(ID_PARTITURA)

        if (estadoLocal == 1 && !hasPartitura && !consumedPartitura) {
            // Coger partitura
            estadoLocal = 2

            // 1. Añadir al inventario global
            gameViewModel.addItem(ID_PARTITURA)
            gameViewModel.setPartituraPicked(true)

            // 2. Actualizar vista
            _cajonImage.value = R.drawable.cajon_pasillo_vacio
            _showPartituraButton.value = false

            // 3. Sonido
            _soundEvent.value = R.raw.item_pickup
        }
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // --- LIMPIEZA ---
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

// Factory
class CajonIzquierdoViewModelFactory(
    private val gameViewModel: GameViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(CajonIzquierdoViewModel::class.java)) {
            return CajonIzquierdoViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
