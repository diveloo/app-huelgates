package uva.smov.huelgates.ui

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {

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


    // LiveData para el texto del tiempo (ej. "49:59")
    private val _tiempoRestante = MutableLiveData<String>()
    val tiempoRestante: LiveData<String> get() = _tiempoRestante

    // Variable interna para guardar los ms restantes (útil para cálculo de puntos)
    private var _millisRestantes: Long = 0

    // LiveData para saber si el juego acabó
    private val _juegoTerminado = MutableLiveData<Boolean>()
    val juegoTerminado: LiveData<Boolean> get() = _juegoTerminado

    private var timer: CountDownTimer? = null

    // TIEMPO INICIAL: 50 Minutos (en milisegundos)
    private val TIEMPO_INICIAL_MS = 50 * 60 * 1000L
    private val _currentTemplateId = MutableLiveData<String>()
    val currentTemplateId: LiveData<String> = _currentTemplateId
    private val _currentGameId = MutableLiveData<String?>()
    val currentGameId: LiveData<String?> = _currentGameId
    private val _juegoGanado = MutableLiveData<Boolean>()
    val juegoGanado: LiveData<Boolean> get() = _juegoGanado

    // --- PUNTUACIÓN ---
    private val _score = MutableLiveData<Double>(0.0) // Cambiado a Double para manejar 1.5
    val score: LiveData<Double> = _score

    // Constantes de Puntuación
    private val POINTS_PER_GEM = 800.0
    private val POINTS_WIN = 1000.0
    private val POINTS_PER_SECOND_LEFT = 1.5
    private val PENALTY_LOCATION_HINT = -75.0
    private val PENALTY_FORMULA_HINT = -200.0
    private val PENALTY_RESULT_HINT = -800.0
    private val PENALTY_WRONG_ANSWER = -50.0

    // Método para iniciar el contador
    fun iniciarAventura() {
        if (timer != null) return

        _juegoTerminado.value = false
        _millisRestantes = TIEMPO_INICIAL_MS // Reset interno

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

    fun completarMisionConExito() {
        timer?.cancel()
        
        // Calcular puntos finales
        var currentScore = _score.value ?: 0.0
        
        // 1. 1000 por conseguir la corona y poner las gemas
        currentScore += POINTS_WIN
        
        // 2. 1,5 puntos por cada segundo que sobre
        val secondsLeft = _millisRestantes / 1000
        val timeBonus = secondsLeft * POINTS_PER_SECOND_LEFT
        currentScore += timeBonus
        
        _score.value = currentScore
        _juegoGanado.value = true
    }

    // Función para añadir un item al inventario
    fun addItem(itemId: String) {
        val currentItems = _inventoryItems.value.orEmpty().toMutableSet()
        if (currentItems.add(itemId)) {
            _inventoryItems.value = currentItems
            
            // 3. 800 por gema (Detectamos si es gema por el nombre)
            if (itemId.contains("GEMA", ignoreCase = true)) {
                addScore(POINTS_PER_GEM)
            }
        }
    }

    fun hasItem(itemId: String): Boolean {
        return _inventoryItems.value?.contains(itemId) == true
    }

    // --- MÉTODOS DE PUNTUACIÓN PÚBLICOS ---
    
    private fun addScore(points: Double) {
        val current = _score.value ?: 0.0
        _score.value = current + points
    }

    fun applyPenaltyWrongAnswer() {
        addScore(PENALTY_WRONG_ANSWER)
    }

    fun applyPenaltyLocationHint() {
        addScore(PENALTY_LOCATION_HINT)
    }

    fun applyPenaltyFormulaHint() {
        addScore(PENALTY_FORMULA_HINT)
    }
    
    fun applyPenaltyResultHint() {
        addScore(PENALTY_RESULT_HINT)
    }

    // --- SETTERS ---
    fun setTemplateId(id: String){
        _currentTemplateId.value = id
    }

    fun setCurrentGameId(gameId: String) {
        _currentGameId.value = gameId
    }
    fun setClaustroChestDugUp(isDug: Boolean) {
        _isClaustroChestDugUp.value = isDug
    }

    fun setPartituraPicked(picked: Boolean) {
        _isPartituraPicked.value = picked
    }

    fun setPartituraPlaced(placed: Boolean) {
        _isPartituraPlaced.value = placed
    }

    fun setSotanoLightOn(isOn: Boolean) {
        _isSotanoLightOn.value = isOn
    }

    fun setArmarioQuizSolved(solved: Boolean) {
        _isArmarioQuizSolved.value = solved
    }

    fun setArmarioDerChainsBroken(broken: Boolean) {
        _isArmarioDerChainsBroken.value = broken
    }

    fun setClaustroPuzzleSolved(solved: Boolean) {
        _isClaustroPuzzleSolved.value = solved
    }

    fun setPianoPuzzleSolved(solved: Boolean) {
        _isPianoPuzzleSolved.value = solved
    }

    fun setCandelabrosPuzzleSolved(solved: Boolean) {
        _isCandelabrosPuzzleSolved.value = solved
    }

    fun setSotanoPuzzleSolved(solved: Boolean) {
        _isSotanoPuzzleSolved.value = solved
    }
}
