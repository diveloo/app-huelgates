// Archivo: /app/src/main/java/uva/smov/huelgates/ui/GameViewModel.kt

package uva.smov.huelgates.ui

import android.os.CountDownTimer
import androidx.fragment.app.add
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import uva.smov.huelgates.data.FirestoreRepository
import kotlin.math.roundToInt

class GameViewModel : ViewModel() {

    private val repository = FirestoreRepository()



    // Variables de estado de puzzles...
    private val _isClaustroChestDugUp = MutableLiveData<Boolean>(false)
    private val _isChurchDoorUnlocked = MutableLiveData<Boolean>(false)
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

    val isChurchDoorUnlocked: LiveData<Boolean> = _isChurchDoorUnlocked

    val isPartituraPicked: LiveData<Boolean> = _isPartituraPicked
    val isPartituraPlaced: LiveData<Boolean> = _isPartituraPlaced
    val isSotanoLightOn: LiveData<Boolean> = _isSotanoLightOn
    val isArmarioQuizSolved: LiveData<Boolean> = _isArmarioQuizSolved
    val isArmarioDerChainsBroken: LiveData<Boolean> = _isArmarioDerChainsBroken
    val isClaustroPuzzleSolved: LiveData<Boolean> = _isClaustroPuzzleSolved
    val isPianoPuzzleSolved: LiveData<Boolean> = _isPianoPuzzleSolved
    val isCandelabrosPuzzleSolved: LiveData<Boolean> = _isCandelabrosPuzzleSolved
    val isSotanoPuzzleSolved: LiveData<Boolean> = _isSotanoPuzzleSolved

    private val _selectedItem = MutableLiveData<String?>(null)

    val selectedItem: LiveData<String?> = _selectedItem

    // Variable para controlar la visibilidad del menú de herramientas desde otros fragmentos
    private val _toolsMenuVisible = MutableLiveData<Boolean>(true)
    val toolsMenuVisible: LiveData<Boolean> = _toolsMenuVisible

    // Usamos un Set (conjunto) para guardar los IDs de los items (ej: "PALA", "LLAVE")
    private val _inventoryItems = MutableLiveData<Set<String>>(emptySet())
    val inventoryItems: LiveData<Set<String>> = _inventoryItems

    // --- NUEVO: ITEMS CONSUMIDOS (Usados) ---
    private val _consumedItems = MutableLiveData<Set<String>>(emptySet())
    val consumedItems: LiveData<Set<String>> = _consumedItems

    private val _tiempoRestante = MutableLiveData<String>()
    val tiempoRestante: LiveData<String> get() = _tiempoRestante

    private var _millisRestantes: Long = 0

    private val _juegoTerminado = MutableLiveData<Boolean>()
    val juegoTerminado: LiveData<Boolean> get() = _juegoTerminado

    private val _finalGameStats = MutableLiveData<uva.smov.huelgates.data.Game?>()
    val finalGameStats: LiveData<uva.smov.huelgates.data.Game?> = _finalGameStats

    private var timer: CountDownTimer? = null

    // <<-- CAMBIO 1: Variable para el tiempo total, inicializada a 0 (sin valor por defecto) -->>
    private var totalGameTimeMs: Long = 0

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
    private val PENALTY_WRONG_ANSWER = -50.0

    // <<-- CAMBIO 2: Lógica de inicio que obliga a cargar el tiempo de la BD -->>
    fun iniciarAventura() {
        if (timer != null) return

        val templateId = _currentTemplateId.value
        // Si no hay ID de template, no podemos saber el tiempo, así que no iniciamos.
        if (!templateId.isNullOrBlank()) {
            repository.getTemplateById(templateId,
                onSuccess = { template ->
                    if (template != null) {
                        // Asignamos el tiempo estricto de la base de datos
                        totalGameTimeMs = template.tiempoLimiteMin * 60 * 1000L
                        // Iniciamos el timer con ese valor
                        startTimer()
                    }
                },
                onError = {
                    // Si falla la carga (ej. error de red), no iniciamos el juego.
                    // No hay "fallback" a 50 minutos.
                }
            )
        }
    }

    // <<-- CAMBIO 3: Función privada para arrancar el timer una vez tenemos el tiempo -->>
    private fun startTimer() {
        // Configuración inicial
        _juegoTerminado.value = false
        _millisRestantes = totalGameTimeMs

        timer = object : CountDownTimer(totalGameTimeMs, 1000) {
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

    // <<-- CAMBIO 4: Usamos totalGameTimeMs para calcular el tiempo empleado -->>
    fun completarMisionConExito() {
        timer?.cancel()

        var currentScore = _score.value ?: 0.0
        currentScore += POINTS_WIN

        val secondsLeft = _millisRestantes / 1000
        val timeBonus = (secondsLeft * POINTS_PER_SECOND_LEFT).roundToInt()
        currentScore += timeBonus

        _score.value = currentScore
        _juegoGanado.value = true

        // Guardar el estado final en Firestore
        _currentGameId.value?.let { gameId ->
            // Calculamos el tiempo usado restando lo que queda al total configurado
            val timeTakenSeconds = ((totalGameTimeMs - _millisRestantes) / 1000).toInt()
            repository.finalizeGameWin(gameId, currentScore, timeTakenSeconds)
        }
    }

    fun selectItem(itemId: String?) {
        // Si pulsamos el mismo que ya está seleccionado, lo deseleccionamos (toggle)
        if (_selectedItem.value == itemId) {
            _selectedItem.value = null
        } else {
            _selectedItem.value = itemId
        }
    }

    fun isItemEquipped(itemId: String): Boolean {
        return _selectedItem.value == itemId
    }

    fun hasConsumedItem(itemId: String): Boolean {
        return _consumedItems.value?.contains(itemId) == true
    }

    // --- CORRECCIÓN: Notificación explícita de cambios al LiveData ---
    fun addItem(itemId: String) {
        val currentItems = _inventoryItems.value.orEmpty().toMutableSet()
        // Solo actualizamos si el ítem no estaba ya
        if (currentItems.add(itemId)) {
            // Asignamos el NUEVO set para disparar observers
            _inventoryItems.value = currentItems

            if (itemId.contains("GEMA", ignoreCase = true)) {
                addScore(POINTS_PER_GEM)
            }
        }
    }

    // --- NUEVA FUNCIÓN: ELIMINAR ÍTEM (MODIFICADA PARA NO ELIMINAR DEL INVENTARIO) ---
    fun removeItem(itemId: String) {
        // MODIFICACIÓN SOLICITADA:
        // El usuario quiere que los objetos NO se eliminen del inventario al usarse.
        // Por tanto, simplemente registramos que se ha usado en 'consumedItems'
        // pero NO lo quitamos de 'inventoryItems'.

        // 1. Añadimos a la lista de "usados" para lógica de puzzles
        val currentConsumed = _consumedItems.value.orEmpty().toMutableSet()
        currentConsumed.add(itemId)
        _consumedItems.value = currentConsumed

        // 2. Solo deseleccionamos el objeto de la mano, pero sigue disponible
        if (_selectedItem.value == itemId) {
            _selectedItem.value = null
        }

        // NO eliminamos de _inventoryItems
    }

    fun hasItem(itemId: String): Boolean {
        return _inventoryItems.value?.contains(itemId) == true
    }

    private fun addScore(points: Double, hintField: String? = null) {
        val current = _score.value ?: 0.0
        _score.value = current + points

        _currentGameId.value?.let { gameId ->
            repository.updateScoreAndHintCount(gameId, points, hintField)
        }
    }

    fun applyPenaltyWrongAnswer() {
        addScore(PENALTY_WRONG_ANSWER)
    }

    fun applyPenaltyLocationHint() {
        addScore(PENALTY_LOCATION_HINT, "pistasUbicacion")
    }

    fun applyPenaltyFormulaHint() {
        addScore(PENALTY_FORMULA_HINT, "pistasFormula")
    }

    fun loadFinalGameStats() {
        val gameId = _currentGameId.value
        if (gameId != null) {
            repository.getGameById(gameId,
                onSuccess = { game ->
                    _finalGameStats.value = game
                },
                onFailure = {
                    // Manejo de error silencioso o log
                }
            )
        }
    }

    fun resetGameState() {
        // 1. Cancelar timer si existe
        timer?.cancel()
        timer = null

        // 2. Reiniciar banderas de estado de juego
        _juegoGanado.value = false
        _juegoTerminado.value = false

        // 3. Reiniciar puntuación y tiempo
        _score.value = 0.0
        _millisRestantes = 0
        _tiempoRestante.value = ""

        // 4. Reiniciar inventario
        _inventoryItems.value = emptySet()

        // 5. Reiniciar TODOS los estados de los puzzles
        _isClaustroChestDugUp.value = false
        _isPartituraPicked.value = false
        _isPartituraPlaced.value = false
        _isSotanoLightOn.value = false
        _isArmarioQuizSolved.value = false
        _isArmarioDerChainsBroken.value = false
        _isClaustroPuzzleSolved.value = false
        _isPianoPuzzleSolved.value = false
        _isCandelabrosPuzzleSolved.value = false
        _isSotanoPuzzleSolved.value = false

        // 6. Limpiar stats finales
        _finalGameStats.value = null
    }



    // --- SETTERS ---
    fun setTemplateId(id: String) {
        _currentTemplateId.value = id
    }

    fun setCurrentGameId(gameId: String) {
        _currentGameId.value = gameId
    }

    fun setToolsVisible(visible: Boolean) {
        _toolsMenuVisible.value = visible
    }
    fun setClaustroChestDugUp(isDug: Boolean) { _isClaustroChestDugUp.value = isDug }

    fun setChurchDoorUnlocked(unlocked: Boolean) { _isChurchDoorUnlocked.value = unlocked }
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
