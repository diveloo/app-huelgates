// Archivo: /app/src/main/java/uva/smov/huelgates/ui/GameViewModel.kt

package uva.smov.huelgates.ui

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import uva.smov.huelgates.data.FirestoreRepository // Importa el repositorio
import kotlin.math.roundToInt

class GameViewModel : ViewModel() {

    // --- AÑADE UNA INSTANCIA DEL REPOSITORIO ---
    private val repository = FirestoreRepository()

    // Usamos un Set (conjunto) para guardar los IDs de los items (ej: "PALA", "LLAVE")
    private val _inventoryItems = MutableLiveData<Set<String>>(emptySet())
    val inventoryItems: LiveData<Set<String>> = _inventoryItems

    //Variable persistente de cofre del claustro desenterrado
    private val _isClaustroChestDugUp = MutableLiveData<Boolean>(false)
    private val _isPartituraPicked = MutableLiveData<Boolean>(false)
    private val _isPartituraPlaced = MutableLiveData<Boolean>(false)
    private val _isSotanoLightOn = MutableLiveData<Boolean>(false)
    private val _isArmarioQuizSolved = MutableLiveData<Boolean>(false)
    private val _isArmarioDerChainsBroken = MutableLiveData<Boolean>(false)
    private val _isClaustroPuzzleSolved = MutableLiveData<Boolean>(false)
    private val _isPianoPuzzleSolved = MutableLiveData<Boolean>(false)
    private val _isCandelabrosPuzzleSolved = MutableLiveData<Boolean>(false)
    private val _isSotanoPuzzleSolved = MutableLiveData<Boolean>(false)
    val isClaustroChestDugUp: LiveData<Boolean> = _isClaustroChestDugUp
    val isPartituraPicked: LiveData<Boolean> = _isPartituraPicked
    val isPartituraPlaced: LiveData<Boolean> = _isPartituraPlaced
    val isSotanoLightOn: LiveData<Boolean> = _isSotanoLightOn
    val isArmarioQuizSolved: LiveData<Boolean> = _isArmarioQuizSolved
    val isArmarioDerChainsBroken: LiveData<Boolean> = _isArmarioDerChainsBroken
    val isClaustroPuzzleSolved: LiveData<Boolean> = _isClaustroPuzzleSolved
    val isPianoPuzzleSolved: LiveData<Boolean> = _isPianoPuzzleSolved
    val isCandelabrosPuzzleSolved: LiveData<Boolean> = _isCandelabrosPuzzleSolved
    val isSotanoPuzzleSolved: LiveData<Boolean> = _isSotanoPuzzleSolved

    private val _tiempoRestante = MutableLiveData<String>()
    val tiempoRestante: LiveData<String> get() = _tiempoRestante

    private var _millisRestantes: Long = 0

    private val _juegoTerminado = MutableLiveData<Boolean>()
    val juegoTerminado: LiveData<Boolean> get() = _juegoTerminado

    private var timer: CountDownTimer? = null

    private val TIEMPO_INICIAL_MS = 50 * 60 * 1000L
    private val _currentTemplateId = MutableLiveData<String>()
    val currentTemplateId: LiveData<String> = _currentTemplateId

    private val _currentGameId = MutableLiveData<String?>()
    val currentGameId: LiveData<String?> = _currentGameId

    private val _juegoGanado = MutableLiveData<Boolean>()
    val juegoGanado: LiveData<Boolean> get() = _juegoGanado

    // --- PUNTUACIÓN ---
    private val _score = MutableLiveData<Double>(0.0)
    val score: LiveData<Double> = _score

    // Constantes de Puntuación
    private val POINTS_PER_GEM = 800.0
    private val POINTS_WIN = 1000.0
    private val POINTS_PER_SECOND_LEFT = 1.5
    private val PENALTY_LOCATION_HINT = -75.0
    private val PENALTY_FORMULA_HINT = -200.0
    private val PENALTY_RESULT_HINT = -800.0
    private val PENALTY_WRONG_ANSWER = -50.0

    // ... (iniciarAventura, onCleared, etc. se mantienen igual) ...

    fun iniciarAventura() {
        if (timer != null) return

        _juegoTerminado.value = false
        _millisRestantes = TIEMPO_INICIAL_MS

        timer = object : CountDownTimer(TIEMPO_INICIAL_MS, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _millisRestantes = millisUntilFinished
                val minutos = (millisUntilFinished / 1000) / 60
                val segundos = (millisUntilFinished / 1000) % 60
                _tiempoRestante.value = String.format("%02d:%02d", minutos, segundos)
            }

            override fun onFinish() {
                _millisRestantes = 0
                _tiempoRestante.value = "00:00"
                _juegoTerminado.value = true
            }
        }.start()
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }

    // --- MÉTODO MODIFICADO ---
    fun completarMisionConExito() {
        timer?.cancel()

        var currentScore = _score.value ?: 0.0

        currentScore += POINTS_WIN

        val secondsLeft = _millisRestantes / 1000
        val timeBonus = (secondsLeft * POINTS_PER_SECOND_LEFT).roundToInt()
        currentScore += timeBonus

        _score.value = currentScore
        _juegoGanado.value = true

        // 3. Guardar el estado final en Firestore
        _currentGameId.value?.let { gameId ->
            val timeTakenSeconds = ((TIEMPO_INICIAL_MS - _millisRestantes) / 1000).toInt()
            repository.finalizeGameWin(gameId, currentScore, timeTakenSeconds)
        }
    }

    // --- MÉTODO MODIFICADO ---
    fun addItem(itemId: String) {
        val currentItems = _inventoryItems.value.orEmpty().toMutableSet()
        if (currentItems.add(itemId)) {
            _inventoryItems.value = currentItems

            if (itemId.contains("GEMA", ignoreCase = true)) {
                addScore(POINTS_PER_GEM)
            }
        }
    }

    fun hasItem(itemId: String): Boolean {
        return _inventoryItems.value?.contains(itemId) == true
    }

    // --- MÉTODO MODIFICADO Y CENTRALIZADO ---
    private fun addScore(points: Double, hintField: String? = null) {
        // 1. Actualiza el valor local para la UI
        val current = _score.value ?: 0.0
        _score.value = current + points

        // 2. Llama al repositorio para actualizar en Firestore
        _currentGameId.value?.let { gameId ->
            repository.updateScoreAndHintCount(gameId, points, hintField)
        }
    }

    // --- MÉTODOS PÚBLICOS MODIFICADOS ---
    fun applyPenaltyWrongAnswer() {
        addScore(PENALTY_WRONG_ANSWER)
    }

    fun applyPenaltyLocationHint() {
        addScore(PENALTY_LOCATION_HINT, "pistasUbicacion")
    }

    fun applyPenaltyFormulaHint() {
        addScore(PENALTY_FORMULA_HINT, "pistasFormula")
    }

    fun applyPenaltyResultHint() {
        addScore(PENALTY_RESULT_HINT, "pistasResultado")
    }

    // --- SETTERS (se mantienen igual) ---
    fun setTemplateId(id: String) {
        _currentTemplateId.value = id
    }

    fun setCurrentGameId(gameId: String) {
        _currentGameId.value = gameId
    }

    fun setClaustroChestDugUp(isDug: Boolean) { _isClaustroChestDugUp.value = isDug }
    fun setPartituraPicked(picked: Boolean) { _isPartituraPicked.value = picked }
    fun setPartituraPlaced(placed: Boolean) { _isPartituraPlaced.value = placed }
    fun setSotanoLightOn(isOn: Boolean) { _isSotanoLightOn.value = isOn }
    fun setArmarioQuizSolved(solved: Boolean) { _isArmarioQuizSolved.value = solved }
    fun setArmarioDerChainsBroken(broken: Boolean) { _isArmarioDerChainsBroken.value = broken }
    fun setClaustroPuzzleSolved(solved: Boolean) { _isClaustroPuzzleSolved.value = solved }
    fun setPianoPuzzleSolved(solved: Boolean) { _isPianoPuzzleSolved.value = solved }
    fun setCandelabrosPuzzleSolved(solved: Boolean) { _isCandelabrosPuzzleSolved.value = solved }
    fun setSotanoPuzzleSolved(solved: Boolean) { _isSotanoPuzzleSolved.value = solved }
}