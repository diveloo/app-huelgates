package uva.smov.huelgates.ui.salaCapitular.armarioIzq

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

// Datos de pregunta (movidos aquí o en un archivo aparte)
data class Question(
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int
)

class ArmarioIzqViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // --- LIVEDATA (Estados Visuales) ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _isQuizVisible = MutableLiveData<Boolean>(false)
    val isQuizVisible: LiveData<Boolean> = _isQuizVisible

    private val _isBackVisible = MutableLiveData<Boolean>(true)
    val isBackVisible: LiveData<Boolean> = _isBackVisible

    // --- LIVEDATA (Quiz) ---
    private val _currentQuestion = MutableLiveData<Question>()
    val currentQuestion: LiveData<Question> = _currentQuestion

    private val _progressText = MutableLiveData<String>()
    val progressText: LiveData<String> = _progressText

    // --- EVENTOS ---
    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- LÓGICA INTERNA ---
    private val TOTAL_QUESTIONS_TO_WIN = 5
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0

    // 0: Cerrado, 1: Abierto(Alicates), 2: Vacío
    private var estadoCofre = 0

    // Lista de preguntas
    private val questionsList = listOf(
        Question("¿Qué mide el PIB?", listOf("El valor de todas las empresas", "El valor monetario de bienes y servicios finales", "El dinero del gobierno"), 1),
        Question("¿Qué es el coste de oportunidad?", listOf("El coste de producir una unidad más", "El valor de la mejor alternativa rechazada", "Precio de mercado"), 1),
        Question("Si aumenta demanda y oferta constante, el precio...", listOf("Sube", "Baja", "Se mantiene"), 0),
        Question("¿Qué es la inflación?", listOf("Bajada de precios", "Aumento de producción", "Aumento generalizado de precios"), 2),
        Question("¿Qué mercado tiene un único vendedor?", listOf("Oligopolio", "Monopolio", "Competencia Perfecta"), 1),
        Question("El cruce de oferta y demanda es:", listOf("Punto de ruptura", "Punto de equilibrio", "Punto muerto"), 1)
    )

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val hasAlicates = gameViewModel.hasItem("ALICATES")
        val isQuizSolved = gameViewModel.isArmarioQuizSolved.value == true

        if (hasAlicates) {
            // ESTADO 3: Ya tenemos los alicates -> Cofre vacío
            estadoCofre = 2
            _backgroundImage.value = R.drawable.cofre_alicates_vacio // Asegúrate de tener esta imagen
        } else if (isQuizSolved) {
            // ESTADO 2: Quiz resuelto pero no cogidos -> Cofre abierto con alicates
            estadoCofre = 1
            _backgroundImage.value = R.drawable.cofre_alicates_abierto // Asegúrate de tener esta imagen
        } else {
            // ESTADO 1: Cerrado -> Quiz pendiente
            estadoCofre = 0
            _backgroundImage.value = R.drawable.cofre_alicates_cerrado// Tu imagen original
        }

        // Resetear visibilidad del quiz al entrar
        _isQuizVisible.value = false
        _isBackVisible.value = true
    }

    // --- INTERACCIÓN CON EL COFRE ---
    fun onCofreClicked() {
        when (estadoCofre) {
            0 -> startQuiz() // Cerrado -> Empezar Quiz
            1 -> pickUpAlicates() // Abierto -> Coger Item
            2 -> _messageEvent.value = "El cofre ya está vacío." // Vacío -> Nada
        }
    }

    // --- LÓGICA DEL ITEM (ALICATES) ---
    private fun pickUpAlicates() {
        // 1. Añadir al inventario global
        gameViewModel.addItem("ALICATES")

        // 2. Actualizar estado local
        estadoCofre = 2

        // 3. Actualizar UI
        _backgroundImage.value = R.drawable.cofre_alicates_vacio
        _messageEvent.value = "Has recogido unos ALICATES"
        _soundEvent.value = R.raw.item_pickup
    }

    // --- LÓGICA DEL QUIZ ---
    private fun startQuiz() {
        _isQuizVisible.value = true
        _isBackVisible.value = false
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun loadQuestion() {
        // Evitar índice fuera de rango (bucle simple)
        if (currentQuestionIndex >= questionsList.size) currentQuestionIndex = 0

        _currentQuestion.value = questionsList[currentQuestionIndex]
        _progressText.value = "Pregunta ${correctAnswersCount + 1}/$TOTAL_QUESTIONS_TO_WIN"
    }

    fun onAnswerSelected(selectedIndex: Int) {
        val currentQ = questionsList[currentQuestionIndex]

        if (selectedIndex == currentQ.correctOptionIndex) {
            // ACIERTO
            correctAnswersCount++
            currentQuestionIndex++

            if (correctAnswersCount >= TOTAL_QUESTIONS_TO_WIN) {
                onVictory()
            } else {
                loadQuestion()
            }
        } else {
            // FALLO
            _messageEvent.value = "Incorrecto. ¡Debes empezar de nuevo!"
            _soundEvent.value = R.raw.puerta_cerrada // Sonido de error (opcional)
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun onVictory() {
        _isQuizVisible.value = false
        _isBackVisible.value = true

        // Marcar estado persistente
        gameViewModel.setArmarioQuizSolved(true)

        // Cambiar a Estado 2 (Abierto con Alicates)
        estadoCofre = 1
        _backgroundImage.value = R.drawable.cofre_alicates_abierto

        _messageEvent.value = "¡Has abierto el cofre!"
        _soundEvent.value = R.raw.abrir_monasterio // Sonido abrir cofre
    }

    fun onCloseQuizClicked() {
        _isQuizVisible.value = false
        _isBackVisible.value = true
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    // --- LIMPIEZA ---
    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

// Factory
class ArmarioIzqViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return ArmarioIzqViewModel(gameViewModel) as T
    }
}
