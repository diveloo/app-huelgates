package uva.smov.huelgates.ui.iglesia.candelabros

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.ui.GameViewModel

// Movemos la data class aquí o la importamos si está fuera
data class CostQuestion(val concept: String, val type: Int)

class CandelabrosViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // --- LIVEDATA (Estados de la Vista) ---
    private val _isQuizVisible = MutableLiveData<Boolean>(false)
    val isQuizVisible: LiveData<Boolean> = _isQuizVisible

    private val _questionText = MutableLiveData<String>()
    val questionText: LiveData<String> = _questionText

    private val _progressText = MutableLiveData<String>()
    val progressText: LiveData<String> = _progressText

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- LÓGICA INTERNA ---
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0
    private val TOTAL_QUESTIONS = 6

    // Constantes
    val TYPE_FIJO = 0
    val TYPE_VARIABLE = 1

    // --- NUEVO: Variables para el control de tiempo (Delay) ---
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L // 1.5 segundos de espera (ajustable)

    private val questionsList = listOf(
        CostQuestion("Alquiler mensual del local", TYPE_FIJO),
        CostQuestion("Materia prima (harina para pan)", TYPE_VARIABLE),
        CostQuestion("Salario del personal de seguridad", TYPE_FIJO),
        CostQuestion("Comisiones de venta por producto", TYPE_VARIABLE),
        CostQuestion("Seguro anual contra incendios", TYPE_FIJO),
        CostQuestion("Gastos de envío de pedidos", TYPE_VARIABLE)
    )

    // --- ACCIONES ---

    fun onLibroClicked() {
        val isSolved = gameViewModel.isCandelabrosPuzzleSolved.value == true
        if (isSolved) {
            // Usamos delay para evitar spam si le dan muchas veces al libro
            showMessageWithDelay("Ya has completado este puzzle.")
        } else {
            startQuiz()
        }
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    fun onCloseQuizClicked() {
        _isQuizVisible.value = false
    }

    private fun startQuiz() {
        _isQuizVisible.value = true
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun loadQuestion() {
        if (currentQuestionIndex < questionsList.size) {
            val q = questionsList[currentQuestionIndex]
            _progressText.value = "Pregunta ${currentQuestionIndex + 1}/$TOTAL_QUESTIONS"
            _questionText.value = q.concept
        }
    }

    fun checkAnswer(selectedType: Int) {
        val currentQ = questionsList[currentQuestionIndex]

        if (selectedType == currentQ.type) {
            // ACIERTO
            correctAnswersCount++

            // Usamos delay para el feedback intermedio
            showMessageWithDelay("¡Correcto!")

            currentQuestionIndex++

            if (currentQuestionIndex >= TOTAL_QUESTIONS) {
                finishQuiz(true)
            } else {
                loadQuestion()
            }
        } else {
            // FALLO
            // Usamos delay para evitar que salga muchas veces si pulsan rápido
            showMessageWithDelay("Incorrecto. ¡Debes empezar de nuevo!")
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun finishQuiz(success: Boolean) {
        _isQuizVisible.value = false

        if (success) {
            // 1. GUARDAR ESTADO GLOBAL (Aquí activamos la Gema)
            gameViewModel.setCandelabrosPuzzleSolved(true)

            // El mensaje de victoria lo mostramos DIRECTO (sin delay) para asegurar que se ve al terminar
            _messageEvent.value = "¡Excelente! Parece que ha aparecido algo en el pasillo..."
        }
    }

    // --- NUEVO: Función auxiliar para controlar el spam de mensajes ---
    private fun showMessageWithDelay(message: String) {
        val currentTime = System.currentTimeMillis()
        // Si ha pasado más tiempo que el delay definido, mostramos el mensaje
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    // Limpieza
    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

class CandelabrosViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CandelabrosViewModel(gameViewModel) as T
    }
}
