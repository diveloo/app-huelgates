package uva.smov.huelgates.ui.salaCapitular.armarioDer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class ArmarioDerechoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // --- LIVEDATA ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    // Eventos
    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateToInside = MutableLiveData<Boolean>()
    val navigateToInside: LiveData<Boolean> = _navigateToInside

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val chainsBroken = gameViewModel.isArmarioDerChainsBroken.value == true

        if (chainsBroken) {
            // Si ya se rompieron, se ve el armario normal (sin cadenas)
            _backgroundImage.value = R.drawable.sala_capitular_armario
        } else {
            // Si no, se ve con cadenas
            _backgroundImage.value = R.drawable.sala_capitular_cadenas
        }
    }

    // --- ACCIONES ---

    fun onArmarioClicked() {
        val chainsBroken = gameViewModel.isArmarioDerChainsBroken.value == true

        if (chainsBroken) {
            // CASO 1: Cadenas ya rotas -> Entrar al armario
            _navigateToInside.value = true
        } else {
            // CASO 2: Cadenas puestas -> Intentar romperlas
            checkAlicatesAndBreak()
        }
    }

    private fun checkAlicatesAndBreak() {
        if (gameViewModel.isItemEquipped("ALICATES")) {
            // A) TENEMOS ALICATES -> Romper cadenas
            gameViewModel.setArmarioDerChainsBroken(true)

            // Actualizar visuales
            _backgroundImage.value = R.drawable.sala_capitular_armario

            // Feedback
            _soundEvent.value = R.raw.cadenas // Sonido de romper cadenas
            _messageEvent.value = R.string.msg_chains_broken
            
            // NO consumimos los alicates, es una herramienta
            // gameViewModel.removeItem("ALICATES") 

        } else {
            // B) NO TENEMOS ALICATES -> Error
            _soundEvent.value = R.raw.puerta_cerrada // O sonido metálico si tienes
            _messageEvent.value = R.string.msg_chains_locked
        }
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // --- LIMPIEZA ---
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateToInside.value = false; _navigateBack.value = false }
}

// Factory
class ArmarioDerechoViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return ArmarioDerechoViewModel(gameViewModel) as T
    }
}
