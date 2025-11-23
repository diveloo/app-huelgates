package uva.smov.huelgates.ui.iglesia.candelabros

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.ui.GameViewModel

class CandelabrosViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    private val repository = FirestoreRepository() // Instancia del repositorio

    // --- LIVEDATA ---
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

    // Estado de carga (opcional pero recomendado)
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // --- LÓGICA INTERNA ---
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0

    // Ya no es fijo 6, dependerá de cuántos bajemos de la BBDD
    private var TOTAL_QUESTIONS_TO_WIN = 5

    // Constantes para mapear los botones de la UI
    val TYPE_FIJO = 0     // Botón Izquierdo
    val TYPE_VARIABLE = 1 // Botón Derecho

    // Variables para control de delay (anti-spam)
    private var lastMessageTime: Long = 0
    private val MESSAGE_DELAY = 1500L

    // Lista mutable que llenaremos desde Firebase
    private var questionsList: MutableList<Problem> = mutableListOf()

    // --- INICIALIZACIÓN ---

    // Llamamos a esto cuando se pulsa el libro o al iniciar si quieres precargar
    private fun loadQuestionsFromFirebase() {
        _isLoading.value = true
        val templateId = gameViewModel.currentTemplateId.value ?: "sBmVIRrlyWfR0gONDafn"

        repository.getProblemsForTemplate(
            templateId = templateId,
            onUpdate = { problems ->
                _isLoading.value = false

                // 1. FILTRADO: Según tu imagen, el orden es 4
                val candelabrosProblems = problems.filter { it.ordenInt == 4 }

                if (candelabrosProblems.isNotEmpty()) {
                    questionsList.clear()
                    // Barajamos para que el orden sea distinto cada vez
                    questionsList.addAll(candelabrosProblems.shuffled())

                    // Ajustamos el objetivo según disponibilidad (ej: ganar con 5 aciertos o el total que haya)
                    TOTAL_QUESTIONS_TO_WIN = if (questionsList.size < 5) questionsList.size else 5

                    // Si ya estaba el quiz visible, actualizamos la primera pregunta
                    if (_isQuizVisible.value == true) {
                        loadQuestion()
                    }
                }
            },
            onError = {
                _isLoading.value = false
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
            // Si la lista está vacía, intentamos cargarla antes de empezar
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

        // Si estamos cargando, el usuario verá un spinner o texto vacío hasta que llegue la data
        if (questionsList.isNotEmpty()) {
            loadQuestion()
        }
    }

    private fun loadQuestion() {
        if (questionsList.isEmpty()) return

        if (currentQuestionIndex < questionsList.size) {
            val q = questionsList[currentQuestionIndex]
            _progressText.value = "Pregunta ${correctAnswersCount + 1}/$TOTAL_QUESTIONS_TO_WIN"
            _questionText.value = q.enunciado
        }
    }

    // Aquí ocurre la magia de comparar lo que pulsa el usuario con la BBDD
    fun checkAnswer(selectedType: Int) {
        if (questionsList.isEmpty()) return

        val currentQ = questionsList[currentQuestionIndex]

        // TRADUCCIÓN: Convertimos el int del botón (0/1) a String de la BBDD ("F"/"V")
        // Nota: Asumimos que en BBDD "F" es Fijo y "V" es Variable.
        val userRespuesta = if (selectedType == TYPE_FIJO) "F" else "V"

        // Comparamos (ignorando mayúsculas por seguridad)
        val isCorrect = currentQ.solucion.trim().equals(userRespuesta, ignoreCase = true)

        if (isCorrect) {
            // ACIERTO
            correctAnswersCount++
            showMessageWithDelay("¡Correcto!")

            // Avanzamos en la lista (usamos currentQuestionIndex para recorrer el array)
            currentQuestionIndex++

            // Condición de victoria: Hemos acertado el número requerido
            if (correctAnswersCount >= TOTAL_QUESTIONS_TO_WIN) {
                finishQuiz(true)
            } else {
                // Si se nos acaban las preguntas de la lista antes de llegar al objetivo (caso raro)
                if (currentQuestionIndex >= questionsList.size) {
                    // Reiniciamos índices o acabamos el juego (aquí opto por barajar y seguir si faltan aciertos)
                    questionsList.shuffle()
                    currentQuestionIndex = 0
                }
                loadQuestion()
            }
        } else {
            // FALLO
            showMessageWithDelay("Incorrecto. ¡Debes empezar de nuevo!")
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        correctAnswersCount = 0
        questionsList.shuffle() // Rebarajar para que no se aprendan el orden
        loadQuestion()
    }

    private fun finishQuiz(success: Boolean) {
        _isQuizVisible.value = false

        if (success) {
            gameViewModel.setCandelabrosPuzzleSolved(true)
            // Mensaje directo sin delay para asegurar visibilidad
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
