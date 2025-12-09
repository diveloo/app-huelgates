package uva.smov.huelgates.ui.salaCapitular.armarioIzq

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

// 1. CAMBIO: Añadimos 'imageUrl' a la clase Question
data class Question(
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val imageUrl: String? = null // <--- Nuevo campo
)

class ArmarioIzqViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val repository = FirestoreRepository()

    // --- LIVEDATA (Estados Visuales) ---
    private val _backgroundImage = MutableLiveData<Int>()
    val backgroundImage: LiveData<Int> = _backgroundImage

    private val _problemImageUrl = MutableLiveData<String?>()
    val problemImageUrl: LiveData<String?> = _problemImageUrl

    private val _isImageVisible = MutableLiveData<Boolean>(false)
    val isImageVisible: LiveData<Boolean> = _isImageVisible

    private val _isQuizVisible = MutableLiveData<Boolean>(false)
    val isQuizVisible: LiveData<Boolean> = _isQuizVisible

    private val _isBackVisible = MutableLiveData<Boolean>(true)
    val isBackVisible: LiveData<Boolean> = _isBackVisible

    // --- LIVEDATA (Quiz) ---
    private val _currentQuestion = MutableLiveData<Question>()
    val currentQuestion: LiveData<Question> = _currentQuestion

    private val _progressText = MutableLiveData<String>()
    val progressText: LiveData<String> = _progressText

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // --- EVENTOS ---
    private val _messageEvent = MutableLiveData<Any?>()
    val messageEvent: LiveData<Any?> = _messageEvent

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    // --- LÓGICA INTERNA ---
    private var TOTAL_QUESTIONS_TO_WIN = 5
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0

    private var estadoCofre = 0

    private var questionsList: MutableList<Question> = mutableListOf()

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        val hasAlicates = gameViewModel.hasItem("ALICATES")
        val consumedAlicates = gameViewModel.hasConsumedItem("ALICATES")
        val yaRecogidos = hasAlicates || consumedAlicates
        val isQuizSolved = gameViewModel.isArmarioQuizSolved.value == true

        if (yaRecogidos) {
            estadoCofre = 2
            _backgroundImage.value = R.drawable.cofre_alicates_vacio
        } else if (isQuizSolved) {
            estadoCofre = 1
            _backgroundImage.value = R.drawable.cofre_alicates_abierto
        } else {
            estadoCofre = 0
            _backgroundImage.value = R.drawable.cofre_alicates_cerrado
            if (questionsList.isEmpty()) {
                loadQuestionsFromGame()
            }
        }

        _isQuizVisible.value = false
        _isBackVisible.value = true
        _isImageVisible.value = false
    }

    // --- CARGA DE DATOS ---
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

                val quizProblems = game.problems.filter { it.ordenInt == ProblemOrder.CAPITULAR.id }

                // ELIMINADO: Ya no cogemos la "firstProblemWithImage" aquí.
                // Lo hacemos individualmente en el mapNotNull de abajo.

                val mappedQuestions = quizProblems.mapNotNull { problem ->
                    val opts = problem.opciones
                    if (!opts.isNullOrEmpty() && problem.solucion.toString().isNotEmpty()) {
                        val solucionNum = problem.solucion.toString().trim().toIntOrNull()
                        if (solucionNum != null){
                            val correctIndex = solucionNum
                            if (correctIndex >= 0 && correctIndex < opts.size) {
                                // 2. CAMBIO: Guardamos la URL específica de ESTE problema
                                Question(
                                    text = problem.enunciado,
                                    options = opts,
                                    correctOptionIndex = correctIndex,
                                    imageUrl = problem.urlImagenAdjunta // <--- AQUÍ
                                )
                            } else { null }
                        } else { null }
                    } else { null }
                }

                questionsList.clear()
                questionsList.addAll(mappedQuestions.shuffled())

                TOTAL_QUESTIONS_TO_WIN = if(questionsList.size < 5 && questionsList.isNotEmpty()) questionsList.size else 5
            },
            onFailure = {
                _isLoading.value = false
                _messageEvent.value = "Error cargando preguntas. Revisa tu conexión."
            }
        )
    }

    fun onToggleImageClicked() {
        if (_problemImageUrl.value != null) {
            _isImageVisible.value = !(_isImageVisible.value ?: false)
        }
    }

    fun onCofreClicked() {
        when (estadoCofre) {
            0 -> {
                if (questionsList.isNotEmpty()) {
                    startQuiz()
                } else {
                    _messageEvent.value = "Cargando preguntas..."
                    loadQuestionsFromGame()
                }
            }
            1 -> pickUpAlicates()
            2 -> _messageEvent.value = R.string.msg_chest_empty
        }
    }

    private fun pickUpAlicates() {
        val hasAlicates = gameViewModel.hasItem("ALICATES")
        val consumedAlicates = gameViewModel.hasConsumedItem("ALICATES")

        if (!hasAlicates && !consumedAlicates) {
            gameViewModel.addItem("ALICATES")
            estadoCofre = 2
            _backgroundImage.value = R.drawable.cofre_alicates_vacio
            _messageEvent.value = R.string.msg_got_pliers
            _soundEvent.value = R.raw.item_pickup
        }
    }

    private fun startQuiz() {
        _isQuizVisible.value = true
        _isBackVisible.value = false
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    // 3. CAMBIO: Actualizar la URL visible según la pregunta actual
    private fun loadQuestion() {
        if (questionsList.isEmpty()) return
        if (currentQuestionIndex >= questionsList.size) currentQuestionIndex = 0

        val q = questionsList[currentQuestionIndex]
        _currentQuestion.value = q

        // AQUÍ ESTÁ LA CLAVE:
        // Actualizamos el LiveData con la imagen de la pregunta actual (o null si no tiene)
        _problemImageUrl.value = q.imageUrl

        // Si cambiamos de pregunta, ocultamos el overlay de imagen por si estaba abierto
        _isImageVisible.value = false

        _progressText.value = "Pregunta ${correctAnswersCount + 1}/$TOTAL_QUESTIONS_TO_WIN"
    }

    fun onAnswerSelected(selectedIndex: Int) {
        if (questionsList.isEmpty()) return
        val currentQ = questionsList[currentQuestionIndex]

        if (selectedIndex == currentQ.correctOptionIndex) {
            // ★ NUEVO: Feedback de acierto
            _messageEvent.value = R.string.msg_correct
            
            correctAnswersCount++
            currentQuestionIndex++
            if (correctAnswersCount >= TOTAL_QUESTIONS_TO_WIN) {
                onVictory()
            } else {
                loadQuestion()
            }
        } else {
            gameViewModel.applyPenaltyWrongAnswer()
            _messageEvent.value = R.string.msg_incorrect_restart
            _soundEvent.value = R.raw.puerta_cerrada
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        questionsList.shuffle()
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun onVictory() {
        _isQuizVisible.value = false
        _isBackVisible.value = true
        _isImageVisible.value = false
        gameViewModel.setArmarioQuizSolved(true)

        estadoCofre = 1
        _backgroundImage.value = R.drawable.cofre_alicates_abierto

        _messageEvent.value = R.string.msg_chest_opened_excl
        _soundEvent.value = R.raw.abrir_monasterio
    }

    fun onCloseQuizClicked() {
        _isQuizVisible.value = false
        _isBackVisible.value = true
        _isImageVisible.value = false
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