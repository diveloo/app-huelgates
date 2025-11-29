package uva.smov.huelgates.ui.salaCapitular.armarioIzq

import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem // Asegúrate de importar tu modelo
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

// Mantenemos tu data class visual
data class Question(
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int
)

class ArmarioIzqViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val repository = FirestoreRepository() // Instanciamos repositorio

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

    // Para manejar estados de carga
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // --- EVENTOS ---
    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- LÓGICA INTERNA ---
    private var TOTAL_QUESTIONS_TO_WIN = 5 // Se actualizará según lo que bajemos de la BD
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0

    // 0: Cerrado, 1: Abierto(Alicates), 2: Vacío
    private var estadoCofre = 0

    // AHORA LA LISTA ES MUTABLE Y VACÍA AL INICIO
    private var questionsList: MutableList<Question> = mutableListOf()

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val hasAlicates = gameViewModel.hasItem("ALICATES")
        val isQuizSolved = gameViewModel.isArmarioQuizSolved.value == true

        if (hasAlicates) {
            estadoCofre = 2
            _backgroundImage.value = R.drawable.cofre_alicates_vacio
        } else if (isQuizSolved) {
            estadoCofre = 1
            _backgroundImage.value = R.drawable.cofre_alicates_abierto
        } else {
            estadoCofre = 0
            _backgroundImage.value = R.drawable.cofre_alicates_cerrado

            // Si el cofre está cerrado, precargamos las preguntas
            if (questionsList.isEmpty()) {
                loadQuestionsFromGame()
            }
        }

        _isQuizVisible.value = false
        _isBackVisible.value = true
    }

    // --- CARGA DE DATOS (MODIFICADO) ---
    private fun loadQuestionsFromGame() {
        _isLoading.value = true
        val gameId = gameViewModel.currentGameId.value
        if (gameId == null) {
            _isLoading.value = false
            _messageEvent.value = "Error: No se ha iniciado una partida."
            return
        }

        repository.getGameById(gameId,
            onSuccess = { game ->
                _isLoading.value = false
                if (game == null) {
                    _messageEvent.value = "Error al cargar la partida."
                    return@getGameById
                }

                // 1. Filtrar solo los problemas de Orden 5
                val quizProblems = game.problems.filter { it.ordenInt == ProblemOrder.CAPITULAR.id }

                // 2. Mapear de 'Problem' (BD) a 'Question' (UI)
                val mappedQuestions = quizProblems.mapNotNull { problem ->
                    // Extraemos opciones en variable local para asegurar smart-cast / null-check
                    val opts = problem.opciones
                    
                    // Validamos que tenga opciones y solución
                    if (!opts.isNullOrEmpty() && problem.solucion.toString().isNotEmpty()) {

                        // --- CAMBIO AQUÍ ---
                        // 1. Convertimos "1", "2", "3"... a Int
                        val solucionNum = problem.solucion.toString().trim().toIntOrNull()
                        
                        if (solucionNum != null){
                            val correctIndex = solucionNum

                            // 3. Verificamos que el índice sea válido para evitar crashes
                            if (correctIndex >= 0 && correctIndex < opts.size) {
                                Question(
                                    text = problem.enunciado,
                                    options = opts,
                                    correctOptionIndex = correctIndex
                                )
                            } else {
                                null // El número de solución se sale del rango de opciones
                            }
                        } else {
                            null // La solución no era un número válido
                        }
                    } else {
                        null
                    }
                }


                // 3. Actualizar lista y barajar preguntas para que no salgan siempre igual
                questionsList.clear()
                questionsList.addAll(mappedQuestions.shuffled())

                // Ajustamos el total necesario para ganar según las preguntas disponibles (máximo 5)
                TOTAL_QUESTIONS_TO_WIN = if(questionsList.size < 5 && questionsList.isNotEmpty()) questionsList.size else 5

            },
            onFailure = { // <-- CORREGIDO
                _isLoading.value = false
                _messageEvent.value = "Error cargando preguntas. Revisa tu conexión."
            }
        )
    }

    // --- INTERACCIÓN CON EL COFRE ---
    fun onCofreClicked() {
        when (estadoCofre) {
            0 -> {
                if (questionsList.isNotEmpty()) {
                    startQuiz()
                } else {
                    _messageEvent.value = "Cargando preguntas..."
                    loadQuestionsFromGame() // Reintentar carga si falló
                }
            }
            1 -> pickUpAlicates()
            2 -> _messageEvent.value = "El cofre ya está vacío."
        }
    }

    // --- RESTO DE LÓGICA IGUAL ---
    private fun pickUpAlicates() {
        gameViewModel.addItem("ALICATES")
        estadoCofre = 2
        _backgroundImage.value = R.drawable.cofre_alicates_vacio
        _messageEvent.value = "Has recogido unos ALICATES"
        _soundEvent.value = R.raw.item_pickup
    }

    private fun startQuiz() {
        _isQuizVisible.value = true
        _isBackVisible.value = false
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun loadQuestion() {
        if (questionsList.isEmpty()) return

        if (currentQuestionIndex >= questionsList.size) currentQuestionIndex = 0

        _currentQuestion.value = questionsList[currentQuestionIndex]
        _progressText.value = "Pregunta ${correctAnswersCount + 1}/$TOTAL_QUESTIONS_TO_WIN"
    }

    fun onAnswerSelected(selectedIndex: Int) {
        if (questionsList.isEmpty()) return

        val currentQ = questionsList[currentQuestionIndex]

        if (selectedIndex == currentQ.correctOptionIndex) {
            // ACIERTO
            correctAnswersCount++
            currentQuestionIndex++ // Pasamos a la siguiente pregunta de la lista

            if (correctAnswersCount >= TOTAL_QUESTIONS_TO_WIN) {
                onVictory()
            } else {
                loadQuestion()
            }
        } else {
            // FALLO
            gameViewModel.applyPenaltyWrongAnswer()
            _messageEvent.value = "Incorrecto. ¡Debes empezar de nuevo!"
            _soundEvent.value = R.raw.puerta_cerrada
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        // Barajamos de nuevo al reiniciar para que no se aprendan el orden de memoria
        questionsList.shuffle()
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    // ... (Resto de funciones onVictory, onCloseQuizClicked, onBackClicked, etc. iguales) ...
    private fun onVictory() {
        _isQuizVisible.value = false
        _isBackVisible.value = true
        gameViewModel.setArmarioQuizSolved(true)
        estadoCofre = 1
        _backgroundImage.value = R.drawable.cofre_alicates_abierto
        _messageEvent.value = "¡Has abierto el cofre!"
        _soundEvent.value = R.raw.abrir_monasterio
    }

    fun onCloseQuizClicked() {
        _isQuizVisible.value = false
        _isBackVisible.value = true
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onSoundHandled() { _soundEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}
class ArmarioIzqViewModelFactory(
    private val gameViewModel: GameViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArmarioIzqViewModel::class.java)) {
            return ArmarioIzqViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}