package uva.smov.huelgates.ui.iglesia.candelabros

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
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
    private fun loadQuestionsFromFirebase() {
        _isLoading.value = true
        val templateId = gameViewModel.currentTemplateId.value ?: "sBmVIRrlyWfR0gONDafn"

        Log.d("IglesiaDebug", "Requesting problems for template: $templateId")

        repository.getProblemsForTemplate(
            templateId = templateId,
            onUpdate = { problems ->
                _isLoading.value = false

                // ★ LOGS DE DEPURACIÓN PARA VER QUÉ LLEGA DE FIREBASE ★
                Log.d("IglesiaDebug", "Total problems fetched: ${problems.size}")
                problems.forEach { p ->
                    Log.d("IglesiaDebug", "Problem RAW: ID=${p.problemId}, Orden=${p.orden} (${p.ordenInt}), Solucion='${p.solucion}', Opciones=${p.opciones}")
                }

                // Filtramos por orden 4 (IGLESIA)
                val candelabrosProblems = problems.filter { it.ordenInt == ProblemOrder.IGLESIA.id }
                
                Log.d("IglesiaDebug", "Filtered problems (Order 4): ${candelabrosProblems.size}")

                if (candelabrosProblems.isNotEmpty()) {
                    questionsList.clear()
                    questionsList.addAll(candelabrosProblems.shuffled())
                    
                    TOTAL_QUESTIONS_TO_WIN = if (questionsList.size < 5) questionsList.size else 5

                    if (_isQuizVisible.value == true) {
                        loadQuestion()
                    }
                } else {
                    Log.w("IglesiaDebug", "No problems found for Iglesia (Order 4)")
                    showMessageWithDelay("No se encontraron problemas para la iglesia.")
                }
            },
            onError = { error ->
                _isLoading.value = false
                Log.e("IglesiaDebug", "Error loading problems", error)
                showMessageWithDelay("Error conectando con la memoria de la iglesia.")
            }
        )
    }

    // --- ACCIONES ---
    fun onLibroClicked() {
        val isSolved = gameViewModel.isCandelabrosPuzzleSolved.value == true
        if (isSolved) {
            showMessageWithDelay("Ya has completado este puzzle.")
        } else {
            if (questionsList.isEmpty()) {
                loadQuestionsFromFirebase()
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
            _questionText.value = "Cargando preguntas..."
        }
    }

    private fun loadQuestion() {
        if (questionsList.isEmpty()) return

        if (currentQuestionIndex < questionsList.size) {
            val q = questionsList[currentQuestionIndex]
            
            Log.d("IglesiaDebug", "Loading question index $currentQuestionIndex: $q")

            _progressText.value = "Pregunta ${correctAnswersCount + 1}/$TOTAL_QUESTIONS_TO_WIN"
            
            val rawText = q.enunciado
            val formattedText = rawText.replace("\\n", "\n")
            _questionText.value = if (formattedText.isBlank()) "..." else formattedText

            // Cargar opciones del array, o usar defecto
            if (q.opciones.isNotEmpty() && q.opciones.size >= 2) {
                _answerOptions.value = q.opciones
            } else {
                _answerOptions.value = listOf("Coste Fijo", "Coste Variable")
            }
        }
    }

    fun checkAnswer(selectedIndex: Int) {
        if (questionsList.isEmpty()) return

        val currentQ = questionsList[currentQuestionIndex]
        var isCorrect = false

        Log.d("IglesiaDebug", "Checking answer. SelectedIndex: $selectedIndex, Solution: '${currentQ.solucion}'")

        // 1. Comprobación por ÍNDICE (Caso "solucion": "1")
        // Intentamos convertir la solución a entero. Si es un número válido, lo tratamos como índice.
        val solutionIndex = currentQ.solucion.trim().toIntOrNull()

        if (solutionIndex != null) {
            // Si solutionIndex es 0 o 1, comparamos con el índice del botón pulsado
            isCorrect = (selectedIndex == solutionIndex)
            Log.d("IglesiaDebug", "Checked by Index: $selectedIndex == $solutionIndex -> $isCorrect")
        } else {
            // 2. Comprobación por TEXTO (Fallback)
            // Obtenemos el texto de la opción pulsada
            val selectedText = if (currentQ.opciones.isNotEmpty() && selectedIndex < currentQ.opciones.size) {
                currentQ.opciones[selectedIndex]
            } else {
                // Si no hay opciones dinámicas, usamos los valores por defecto "F" / "V" legacy
                if (selectedIndex == OPTION_INDEX_0) "F" else "V"
            }

            // Comparamos el texto seleccionado con la solución almacenada
            isCorrect = currentQ.solucion.trim().equals(selectedText, ignoreCase = true)
            Log.d("IglesiaDebug", "Checked by Text: '$selectedText' == '${currentQ.solucion}' -> $isCorrect")
            
            // 3. Fallback Legacy: Si falló arriba y no había opciones, probamos F/V explícitamente
            if (!isCorrect && currentQ.opciones.isEmpty()) {
                val legacyCode = if (selectedIndex == OPTION_INDEX_0) "F" else "V"
                isCorrect = currentQ.solucion.trim().equals(legacyCode, ignoreCase = true)
                Log.d("IglesiaDebug", "Checked by Legacy (F/V): '$legacyCode' == '${currentQ.solucion}' -> $isCorrect")
            }
        }

        if (isCorrect) {
            correctAnswersCount++
            showMessageWithDelay("¡Correcto!")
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
            showMessageWithDelay("Incorrecto. ¡Debes empezar de nuevo!")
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
            _messageEvent.value = "¡Excelente! Parece que ha aparecido algo en el pasillo..."
        }
    }

    private fun showMessageWithDelay(message: String) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMessageTime > MESSAGE_DELAY) {
            _messageEvent.value = message
            lastMessageTime = currentTime
        }
    }

    fun onMessageHandled() { _messageEvent.value = null }
    fun onNavigationHandled() { _navigateBack.value = false }
}

class CandelabrosViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return CandelabrosViewModel(gameViewModel) as T
    }
}
