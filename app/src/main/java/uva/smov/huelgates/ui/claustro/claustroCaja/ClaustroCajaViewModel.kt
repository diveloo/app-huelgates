package uva.smov.huelgates.ui.claustro.claustroCaja

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class ClaustroCajaViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // Estados visuales
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _showPuzzle = MutableLiveData<Boolean>(false)
    val showPuzzle: LiveData<Boolean> = _showPuzzle

    private val _hideInteractButton = MutableLiveData<Boolean>(false)
    val hideInteractButton: LiveData<Boolean> = _hideInteractButton

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    // Estado interno local:
    // 0: Tierra (Solo si no se ha desenterrado antes globalmente)
    // 1: Cofre desenterrado
    // 2: Zoom cerradura
    private var estadoLocal = 0

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // Consultamos a la memoria global si ya lo desenterramos antes
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true

        if (isDugUp) {
            // Si ya estaba desenterrado, empezamos directamente en estado 1
            estadoLocal = 1
            _backgroundImage.value = R.drawable.claustro_caja
        } else {
            // Si no, empezamos en estado 0 (Tierra)
            estadoLocal = 0
            // Asumiendo que tienes una imagen base definida en el XML o puedes ponerla aquí
            // _backgroundImage.value = R.drawable.tierra_claustro_normal
        }
    }

    // --- ACCIÓN PRINCIPAL ---
    fun onInteractClicked() {
        when (estadoLocal) {
            0 -> {
                // ESTADO 0: INTENTAR DESENTERRAR
                if (gameViewModel.hasItem("PALA")) {
                    // ✅ TIENE PALA: Desenterramos
                    estadoLocal = 1

                    // Actualizamos memoria global para el futuro
                    gameViewModel.setClaustroChestDugUp(true)

                    // Actualizamos vista
                    _backgroundImage.value = R.drawable.claustro_caja
                    // Aquí podrías lanzar un evento de sonido si quieres
                }
            }
            1 -> {
                // ESTADO 1: HACER ZOOM AL COFRE
                estadoLocal = 2

                _backgroundImage.value = R.drawable.cerradura_claustro
                _showPuzzle.value = true
                _hideInteractButton.value = true // Ocultamos el botón para que ya no se pulse más
            }
            else -> {
                // Ya en el puzzle, no hacemos nada con este botón
            }
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
}

// Factory
class ClaustroCajaViewModelFactory(
    private val gameViewModel: GameViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(ClaustroCajaViewModel::class.java)) {
            return ClaustroCajaViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
