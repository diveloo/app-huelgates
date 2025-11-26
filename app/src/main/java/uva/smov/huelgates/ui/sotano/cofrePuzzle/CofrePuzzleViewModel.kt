package uva.smov.huelgates.ui.sotano.cofrePuzzle

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel
import kotlin.math.abs

class CofrePuzzleViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val repository = FirestoreRepository()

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

    // --- LIVEDATA DE FIREBASE ---
    private val _problemEnunciado = MutableLiveData<String>()
    val problemEnunciado: LiveData<String> = _problemEnunciado

    private val _problemPista = MutableLiveData<String>()
    val problemPista: LiveData<String> = _problemPista

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Variable para guardar el código correcto dinámicamente (por defecto uno de seguridad)
    private var correctCode = "70000"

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

            // Cargamos el problema de Orden 3
            loadFirebaseProblem()
        }
    }

    // --- CARGA DESDE FIREBASE ---
    private fun loadFirebaseProblem() {
        _isLoading.value = true
        val templateId = gameViewModel.currentTemplateId.value ?: "sBmVIRrlyWfR0gONDafn"

        repository.getProblemsForTemplate(
            templateId = templateId,
            onUpdate = { problemsList ->
                _isLoading.value = false

                // 1. FILTRAR POR ORDEN 3 (SÓTANO)
                val sotanoProblem = problemsList
                    .filter {it.ordenInt == ProblemOrder.SOTANO.id}
                    .randomOrNull() //}

                if (sotanoProblem != null) {
                    // 2. Guardamos la solución correcta
                    // Usamos toString() por si viene como número desde Firebase
                    correctCode = sotanoProblem.solucion.toString().trim()

                    // 3. Actualizamos la UI con el enunciado y la pista
                    _problemEnunciado.value = sotanoProblem.enunciado
                    _problemPista.value = sotanoProblem.pista // Ej: "F-E"
                } else {
                    // Fallback si no hay problemas en la BBDD
                    _problemEnunciado.value = "Error: No se encontraron datos del problema."
                    correctCode = "70000"
                }
            },
            onError = {
                _isLoading.value = false
                _problemEnunciado.value = "Error de conexión. Código manual requerido."
                correctCode = "70000"
            }
        )
    }

    // --- ACCIONES ---

    fun onVerifyCode(input: String) {
        // Comparamos con la variable dinámica 'correctCode'
        if (input.trim() == correctCode) {
            // 1. Guardar estado global
            gameViewModel.setSotanoPuzzleSolved(true)

            // 2. Feedback
            _soundEvent.value = R.raw.abrir_monasterio // Sonido de éxito
            _messageEvent.value = "¡Código correcto! El cofre se ha abierto."

            // 3. Actualizar UI
            checkInitialState()
        } else {
            _soundEvent.value = R.raw.puerta_cerrada // Sonido de fallo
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
