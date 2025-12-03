package uva.smov.huelgates.ui.iglesia.candelabros

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.data.ProblemOrder
import uva.smov.huelgates.ui.GameViewModel

class CandelabrosViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val repository = FirestoreRepository()

    // --- LIVEDATA ---
    private val _isQuizVisible = MutableLiveData<Boolean>(false)
    val isQuizVisible: LiveData<Boolean> = _isQuizVisible

    private val _questionText = MutableLiveData<String>()
    val questionText: LiveData<String> = _questionText

    private val _progressText = MutableLiveData<String>()
    val progressText: LiveData<String> = _progressText

    // NUEVO: Opciones dinámicas para los botones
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

    // --- LÓGICA INTERNA ---
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0
    private var TOTAL_QUESTIONS_TO_WIN = 5

    // Indices de los botones (0 = Izquierda, 1 = Derecha)
    val OPTION_INDEX_0 = 0
    val OPTION_INDEX_1 = 1

    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L

    private var questionsList: MutableList<Problem> = mutableListOf()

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
                    questionsList.clear()
                    questionsList.addAll(candelabrosProblems.shuffled()) // Barajamos para que el orden varíe
                    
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

        if (questionsList.isNotEmpty()) {
            loadQuestion()
        } else {
            _questionText.value = gameViewModel.getApplication<Application>().getString(R.string.msg_loading_questions)
        }
    }
    
    private fun loadQuestion() {
        if (questionsList.isEmpty()) return

        if (currentQuestionIndex < questionsList.size) {
            val q = questionsList[currentQuestionIndex]
            
            _progressText.value = gameViewModel.getApplication<Application>().getString(R.string.candelabros_progress, correctAnswersCount + 1, TOTAL_QUESTIONS_TO_WIN)
            
            val rawText = q.enunciado
            val formattedText = rawText.replace("\\n", "\n")
            _questionText.value = if (formattedText.isBlank()) gameViewModel.getApplication<Application>().getString(R.string.ellipsis) else formattedText

            // Cargar opciones del array, o usar defecto (Manejo seguro de nulos)
            val opts = q.opciones
            if (!opts.isNullOrEmpty() && opts.size >= 2) {
                _answerOptions.value = opts
            } else {
                _answerOptions.value = listOf(
                    gameViewModel.getApplication<Application>().getString(R.string.btn_coste_fijo),
                    gameViewModel.getApplication<Application>().getString(R.string.btn_coste_variable)
                )
            }
        }
    }

    fun checkAnswer(selectedIndex: Int) {
        if (questionsList.isEmpty()) return

        val currentQ = questionsList[currentQuestionIndex]
        var isCorrect = false

        // 1. Comprobación por ÍNDICE (Caso "solucion": "1")
        val solutionIndex = currentQ.solucion.toString().trim().toIntOrNull()

        if (solutionIndex != null) {
            // Si solutionIndex es 0 o 1, comparamos con el índice del botón pulsado
            isCorrect = (selectedIndex == solutionIndex)
        } else {
            // 2. Comprobación por TEXTO (Fallback)
            // Obtenemos el texto de la opción pulsada de forma segura
            val opts = currentQ.opciones
            
            val selectedText = if (!opts.isNullOrEmpty() && selectedIndex < opts.size) {
                opts[selectedIndex]
            } else {
                // Si no hay opciones dinámicas, usamos los valores por defecto "F" / "V" legacy
                if (selectedIndex == OPTION_INDEX_0) gameViewModel.getApplication<Application>().getString(R.string.option_f) else gameViewModel.getApplication<Application>().getString(R.string.option_v)
            }

            // Comparamos el texto seleccionado con la solución almacenada
            isCorrect = currentQ.solucion.toString().trim().equals(selectedText, ignoreCase = true)
            
            // 3. Fallback Legacy: Si falló arriba y no había opciones, probamos F/V explícitamente
            if (!isCorrect && opts.isNullOrEmpty()) {
                val legacyCode = if (selectedIndex == OPTION_INDEX_0) gameViewModel.getApplication<Application>().getString(R.string.option_f) else gameViewModel.getApplication<Application>().getString(R.string.option_v)
                isCorrect = currentQ.solucion.toString().trim().equals(legacyCode, ignoreCase = true)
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
        if (success) {
            gameViewModel.setCandelabrosPuzzleSolved(true)
            _isGemaNaranjaVisible.value = true
            _messageEvent.value = gameViewModel.getApplication<Application>().getString(R.string.msg_gem_appeared)
        }
    }

    fun onGemaClicked() {
        gameViewModel.addItem(gameViewModel.getApplication<Application>().getString(R.string.item_gema_naranja))
        _isGemaNaranjaVisible.value = false
        _soundEvent.value = R.raw.item_pickup
        _messageEvent.value = gameViewModel.getApplication<Application>().getString(R.string.msg_got_orange_gem)
    }
    
    fun checkInitialState() {
        // Aparece si: Puzzle Candelabros resuelto Y NO tenemos la gema
        val isSolved = gameViewModel.isCandelabrosPuzzleSolved.value == true
        val hasGema = gameViewModel.hasItem(gameViewModel.getApplication<Application>().getString(R.string.item_gema_naranja))

        if (isSolved && !hasGema) {
            _isGemaNaranjaVisible.value = true
        } else {
            _isGemaNaranjaVisible.value = false
        }
    }

    private fun showMessageWithDelay(message: Int) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = gameViewModel.getApplication<Application>().getString(message)
            lastMessageTime = currentTime
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
    fun onSoundHandled() { _soundEvent.value = null }
}

class CandelabrosViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CandelabrosViewModel(gameViewModel) as T
    }
}
