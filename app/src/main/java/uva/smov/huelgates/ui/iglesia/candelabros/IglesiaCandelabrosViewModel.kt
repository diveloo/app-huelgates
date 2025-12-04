package uva.smov.huelgates.ui.iglesia.candelabros

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

// Data class para manejar la pregunta con su imagen específica
data class Question(
    val text: String,
    val options: List<String>,
    val solution: String,
    val imageUrl: String? = null // <--- Nuevo campo para la imagen
)

class CandelabrosViewModel(
    application: Application,
    private val gameViewModel: GameViewModel
) : AndroidViewModel(application) {

    private val repository = FirestoreRepository()

    // --- LIVEDATA ---
    private val _isQuizVisible = MutableLiveData<Boolean>(false)
    val isQuizVisible: LiveData<Boolean> = _isQuizVisible

    private val _questionText = MutableLiveData<String>()
    val questionText: LiveData<String> = _questionText

    private val _progressText = MutableLiveData<String>()
    val progressText: LiveData<String> = _progressText

    // Opciones dinámicas para los botones
    private val _answerOptions = MutableLiveData<List<String>>()
    val answerOptions: LiveData<List<String>> = _answerOptions

    private val _messageEvent = MutableLiveData<String?>()
    val messageEvent: LiveData<String?> = _messageEvent

    private val _navigateBack = MutableLiveData<Boolean>()
    val navigateBack: LiveData<Boolean> = _navigateBack

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Visibilidad Gema Naranja
    private val _isGemaNaranjaVisible = MutableLiveData<Boolean>(false)
    val isGemaNaranjaVisible: LiveData<Boolean> = _isGemaNaranjaVisible

    private val _soundEvent = MutableLiveData<Int?>()
    val soundEvent: LiveData<Int?> = _soundEvent

    // ★ NUEVO: URL de la imagen adjunta al problema actual
    private val _problemImageUrl = MutableLiveData<String?>()
    val problemImageUrl: LiveData<String?> = _problemImageUrl

    // ★ NUEVO: Visibilidad del overlay de la imagen
    private val _isImageVisible = MutableLiveData<Boolean>(false)
    val isImageVisible: LiveData<Boolean> = _isImageVisible

    // --- LÓGICA INTERNA ---
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0
    private var TOTAL_QUESTIONS_TO_WIN = 5

    // Indices de los botones (0 = Izquierda, 1 = Derecha)
    val OPTION_INDEX_0 = 0
    val OPTION_INDEX_1 = 1

    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L

    // Usamos nuestra data class Question en lugar de Problem directo
    private var questionsList: MutableList<Question> = mutableListOf()

    // --- INICIALIZACIÓN ---
    private fun loadQuestionsFromGame() {
        _isLoading.value = true
        val gameId = gameViewModel.currentGameId.value
        if (gameId == null) {
            _isLoading.value = false
            showMessageWithDelay(R.string.error_game_not_started)
            return
        }

        repository.getGameById(gameId,
            onSuccess = { game ->
                _isLoading.value = false
                if (game == null) {
                    showMessageWithDelay(R.string.error_loading_game)
                    return@getGameById
                }

                // Filtramos por orden 4 (IGLESIA) desde la lista de la partida
                val candelabrosProblems = game.problems.filter { it.ordenInt == ProblemOrder.IGLESIA.id }

                if (candelabrosProblems.isNotEmpty()) {
                    // Mapeamos los problemas de Firebase a nuestra clase Question
                    val mappedQuestions = candelabrosProblems.map { problem ->
                        val opts = problem.opciones
                        val safeOptions = if (!opts.isNullOrEmpty() && opts.size >= 2) {
                            opts
                        } else {
                            listOf("Coste Fijo", "Coste Variable")
                        }

                        Question(
                            text = problem.enunciado,
                            options = safeOptions,
                            solution = problem.solucion.toString().trim(),
                            imageUrl = problem.urlImagenAdjunta // <--- Guardamos la URL
                        )
                    }

                    questionsList.clear()
                    questionsList.addAll(mappedQuestions.shuffled())

                    TOTAL_QUESTIONS_TO_WIN = questionsList.size

                    if (_isQuizVisible.value == true) {
                        loadQuestion()
                    }
                } else {
                    showMessageWithDelay(R.string.error_no_problems_iglesia)
                }
            },
            onFailure = { error ->
                _isLoading.value = false
                showMessageWithDelay(R.string.error_memory_iglesia)
            }
        )
    }

    // --- ACCIONES ---
    fun onLibroClicked() {
        val isSolved = gameViewModel.isCandelabrosPuzzleSolved.value == true
        if (isSolved) {
            showMessageWithDelay(R.string.msg_puzzle_completed)
        } else {
            if (questionsList.isEmpty()) {
                loadQuestionsFromGame()
                startQuiz()
            } else {
                startQuiz()
            }
        }
    }

    // ★ NUEVO: Alternar visibilidad de la imagen
    fun onToggleImageClicked() {
        if (_problemImageUrl.value != null) {
            _isImageVisible.value = !(_isImageVisible.value ?: false)
        }
    }

    fun onBackClicked() {
        _navigateBack.value = true
    }

    fun onCloseQuizClicked() {
        _isQuizVisible.value = false
        _isImageVisible.value = false // Asegurar que se cierra la imagen también
    }

    private fun startQuiz() {
        _isQuizVisible.value = true
        currentQuestionIndex = 0
        correctAnswersCount = 0

        if (questionsList.isNotEmpty()) {
            loadQuestion()
        } else {
            _questionText.value = getApplication<Application>().getString(R.string.msg_loading_questions)
        }
    }

    private fun loadQuestion() {
        if (questionsList.isEmpty()) return

        if (currentQuestionIndex < questionsList.size) {
            val q = questionsList[currentQuestionIndex]
            
            _progressText.value = getApplication<Application>().getString(R.string.pregunta_formato, correctAnswersCount + 1, TOTAL_QUESTIONS_TO_WIN)
            
            val rawText = q.text
            val formattedText = rawText.replace("\\n", "\n")
            _questionText.value = if (formattedText.isBlank()) getApplication<Application>().getString(R.string.ellipsis) else formattedText

            // Actualizar URL de imagen
            _problemImageUrl.value = q.imageUrl
            _isImageVisible.value = false // Reset visibilidad imagen al cambiar pregunta

            // Cargar opciones del array, o usar defecto (Manejo seguro de nulos)
            val opts = q.options
            if (!opts.isNullOrEmpty() && opts.size >= 2) {
                _answerOptions.value = opts
            } else {
                _answerOptions.value = listOf(
                    getApplication<Application>().getString(R.string.btn_coste_fijo),
                    getApplication<Application>().getString(R.string.btn_coste_variable)
                )
            }
        }
    }

    fun checkAnswer(selectedIndex: Int) {
        if (questionsList.isEmpty()) return

        val currentQ = questionsList[currentQuestionIndex]
        var isCorrect = false

        // 1. Comprobación por ÍNDICE
        val solutionIndex = currentQ.solution.toIntOrNull()

        if (solutionIndex != null) {
            isCorrect = (selectedIndex == solutionIndex)
        } else {
            // 2. Comprobación por TEXTO (Fallback)
            // Obtenemos el texto de la opción pulsada de forma segura
            val opts = currentQ.options
            
            val selectedText = if (!opts.isNullOrEmpty() && selectedIndex < opts.size) {
                opts[selectedIndex]
            } else {
                // Si no hay opciones dinámicas, usamos los valores por defecto "F" / "V" legacy
                if (selectedIndex == OPTION_INDEX_0) getApplication<Application>().getString(R.string.option_f) else getApplication<Application>().getString(R.string.option_v)
            }

            // Comparamos el texto seleccionado con la solución almacenada
            isCorrect = currentQ.solution.trim().equals(selectedText, ignoreCase = true)
            
            // 3. Fallback Legacy: Si falló arriba y no había opciones, probamos F/V explícitamente
            if (!isCorrect && opts.isNullOrEmpty()) {
                val legacyCode = if (selectedIndex == OPTION_INDEX_0) getApplication<Application>().getString(R.string.option_f) else getApplication<Application>().getString(R.string.option_v)
                isCorrect = currentQ.solution.trim().equals(legacyCode, ignoreCase = true)
            }
        }

        if (isCorrect) {
            correctAnswersCount++
            showMessageWithDelay(R.string.msg_correct)
            currentQuestionIndex++

            if (correctAnswersCount >= TOTAL_QUESTIONS_TO_WIN) {
                finishQuiz(true)
            } else {
                if (currentQuestionIndex >= questionsList.size) {
                    questionsList.shuffle()
                    currentQuestionIndex = 0
                }
                loadQuestion()
            }
        } else {
            gameViewModel.applyPenaltyWrongAnswer()
            showMessageWithDelay(R.string.msg_incorrect_restart)
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        correctAnswersCount = 0
        questionsList.shuffle()
        loadQuestion()
    }

    private fun finishQuiz(success: Boolean) {
        _isQuizVisible.value = false
        _isImageVisible.value = false
        if (success) {
            gameViewModel.setCandelabrosPuzzleSolved(true)
            _isGemaNaranjaVisible.value = true
            _messageEvent.value = getApplication<Application>().getString(R.string.msg_gem_appeared)
        }
    }

    fun onGemaClicked() {
        gameViewModel.addItem(getApplication<Application>().getString(R.string.item_gema_naranja))
        _isGemaNaranjaVisible.value = false
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = getApplication<Application>().getString(R.string.msg_got_orange_gem)
    }

    fun checkInitialState() {
        val isSolved = gameViewModel.isCandelabrosPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem(getApplication<Application>().getString(R.string.item_gema_naranja))

        if (isSolved && !hasGema) {
            _isGemaNaranjaVisible.value = true
        } else {
            _isGemaNaranjaVisible.value = false
        }
    }

    private fun showMessageWithDelay(message: Int) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = getApplication<Application>().getString(message)
            lastMessageTime = currentTime
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
    fun onSoundHandled() { _soundEvent.value = null }
}

class CandelabrosViewModelFactory(
    private val application: Application,
    private val gameViewModel: GameViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CandelabrosViewModel(application, gameViewModel) as T
    }
}