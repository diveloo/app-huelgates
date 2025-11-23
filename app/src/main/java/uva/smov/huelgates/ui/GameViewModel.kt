package uva.smov.huelgates.ui

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {

    // Usamos un Set (conjunto) para guardar los IDs de los items (ej: "PALA", "LLAVE")
    // Usamos Set en vez de List para evitar duplicados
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

    // LiveData para saber si el juego acabó
    private val _juegoTerminado = MutableLiveData<Boolean>()
    val juegoTerminado: LiveData<Boolean> get() = _juegoTerminado

    private var timer: CountDownTimer? = null

    // TIEMPO INICIAL: 50 Minutos (en milisegundos)
    private val TIEMPO_INICIAL_MS = 50 * 60 * 1000L
    private val _currentTemplateId = MutableLiveData<String>()
    val currentTemplateId: LiveData<String> = _currentTemplateId
    private val _juegoGanado = MutableLiveData<Boolean>()
    val juegoGanado: LiveData<Boolean> get() = _juegoGanado

    // Método para iniciar el contador
    fun iniciarAventura() {
        // Si el timer ya existe, no lo reiniciamos para evitar conflictos
        if (timer != null) return

        _juegoTerminado.value = false

        timer = object : CountDownTimer(TIEMPO_INICIAL_MS, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // Formatear milisegundos a minutos y segundos
                val minutos = (millisUntilFinished / 1000) / 60
                val segundos = (millisUntilFinished / 1000) % 60

                // Actualizar el valor observado por la UI
                _tiempoRestante.value = String.format("%02d:%02d", minutos, segundos)
            }

            override fun onFinish() {
                _tiempoRestante.value = "00:00"
                _juegoTerminado.value = true // Notificar fin del juego
            }
        }.start()
    }

        // Limpiar el timer cuando el ViewModel se destruye
        override fun onCleared() {
            super.onCleared()
            timer?.cancel()
        }

        fun completarMisionConExito() {
            timer?.cancel() // Detener el cronómetro
            _juegoGanado.value = true
        }


        // Función para añadir un item al inventario
        fun addItem(itemId: String) {
            val currentItems = _inventoryItems.value.orEmpty().toMutableSet()
            if (currentItems.add(itemId)) {
                _inventoryItems.value = currentItems
            }
        }

        // Función para comprobar si tenemos un item
        fun hasItem(itemId: String): Boolean {
            return _inventoryItems.value?.contains(itemId) == true
        }

        fun setTemplateId(id: String){
            _currentTemplateId.value = id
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
