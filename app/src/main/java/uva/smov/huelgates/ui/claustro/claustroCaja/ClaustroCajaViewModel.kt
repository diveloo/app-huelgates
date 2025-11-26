package uva.smov.huelgates.ui.claustro.claustroCaja

import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ClaustroCajaViewModel(
    private val gameViewModel: GameViewModel,
    private val repository: FirestoreRepository // 1. Inyectamos el repositorio
) : ViewModel() {

    // --- LiveData Visuales existentes ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _showPuzzle = MutableLiveData<Boolean>(false)
    val showPuzzle: LiveData<Boolean> = _showPuzzle

    private val _hideInteractButton = MutableLiveData<Boolean>(false)
    val hideInteractButton: LiveData<Boolean> = _hideInteractButton

    private val _isGemaVisible = MutableLiveData<Boolean>(false)
    val isGemaVisible: LiveData<Boolean> = _isGemaVisible

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // --- NUEVO: LiveData para estado de carga y enunciado (Igual que en Piano) ---
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _problemEnunciado = MutableLiveData<String>()
    val problemEnunciado: LiveData<String> = _problemEnunciado

    // --- NUEVO: Variable interna para el código correcto ---
    private var correctCode = "735" // Valor por defecto por seguridad

    // Control de spam de mensajes
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true
        val isPuzzleSolved = gameViewModel.isClaustroPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem("GEMA_AZUL")

        _showPuzzle.value = false

        if (hasGema) {
            _backgroundImage.value = R.drawable.cofre_claustro_abierto
            _hideInteractButton.value = true
            _isGemaVisible.value = false
        } else if (isPuzzleSolved) {
            _backgroundImage.value = R.drawable.cofre_claustro_abierto
            _hideInteractButton.value = true
            _isGemaVisible.value = true
        } else if (isDugUp) {
            _backgroundImage.value = R.drawable.cerradura_claustro
            _hideInteractButton.value = true
            _isGemaVisible.value = false
        } else {
            _backgroundImage.value = R.drawable.claustro_sin_cofre_izq
            _hideInteractButton.value = false
            _isGemaVisible.value = false
        }
    }

    // --- ACCIONES ---
    fun onInteractClicked() {
        if (gameViewModel.hasItem("PALA")) {
            gameViewModel.setClaustroChestDugUp(true)
            checkInitialState()
            _soundEvent.value = R.raw.excavar
            showMessageWithDelay("Has desenterrado un cofre antiguo.")
        } else {
            showMessageWithDelay("La tierra está muy dura. Necesito una herramienta.")
        }
    }

    fun onCofreCerradoClicked() {
        val isDugUp = gameViewModel.isClaustroChestDugUp.value == true
        val isSolved = gameViewModel.isClaustroPuzzleSolved.value == true

        if (isDugUp && !isSolved) {
            // AQUÍ ES EL CAMBIO: Cargamos datos antes de mostrar el puzzle
            loadFirebaseProblem()
        }
    }

    // --- CARGA DESDE FIREBASE (Igual que en Piano) ---
    private fun loadFirebaseProblem() {
        _isLoading.value = true
        val templateId = gameViewModel.currentTemplateId.value ?: "sBmVIRrlyWfR0gONDafn"

        // 2. Llamamos al repositorio
        repository.getProblemsForTemplate(
            templateId = templateId,
            onUpdate = { problemsList ->
                _isLoading.value = false

                // CAMBIO: En lugar de buscar el primero (.find), filtramos todos y cogemos uno al azar
                val claustroProblem = problemsList
                    .filter { it.ordenInt == ProblemOrder.CLAUSTRO.id } // 1. Cogemos todos los del claustro
                    .randomOrNull() // 2. Elegimos uno aleatorio

                if (claustroProblem != null) {
                    // Actualizamos datos internos
                    // Usamos toString() y trim() para evitar crashes con números
                    correctCode = claustroProblem.solucion.toString().trim()
                    _problemEnunciado.value = claustroProblem.enunciado
                } else {
                    showMessageWithDelay("No se encontró el problema del claustro. Usando código por defecto.")
                }

                // 4. Abrimos el puzzle (con datos nuevos o viejos)
                _showPuzzle.value = true
            },
            onError = {
                _isLoading.value = false
                // En caso de error, abrimos el puzzle igual para no bloquear al usuario
                _showPuzzle.value = true
                showMessageWithDelay("Error de conexión. Usando sistema de respaldo.")
            }
        )
    }

    fun onGemaClicked() {
        gameViewModel.addItem("GEMA_AZUL")
        _soundEvent.value = R.raw.item_pickup
        showMessageWithDelay("Has conseguido la Gema Azul")
        checkInitialState()
    }

    // --- LÓGICA DEL PUZZLE ---
    fun onPuzzleSubmitClicked(code: String) {
        // Comparamos con la variable correctCode que vino de Firebase
        if (code == correctCode) {
            gameViewModel.setClaustroPuzzleSolved(true)
            _showPuzzle.value = false
            _soundEvent.value = R.raw.abrir_monasterio
            _messageEvent.value = "¡El cofre se ha abierto!"
            checkInitialState()
        } else {
            showMessageWithDelay("Código incorrecto")
        }
    }

    fun onPuzzleCancelClicked() {
        _showPuzzle.value = false
    }

    private fun showMessageWithDelay(message: String) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
}

// --- FACTORY ACTUALIZADA ---
class ClaustroCajaViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        // Creamos el repositorio igual que en PianoViewModelFactory
        val repository = FirestoreRepository()
        return ClaustroCajaViewModel(gameViewModel, repository) as T
    }
}
