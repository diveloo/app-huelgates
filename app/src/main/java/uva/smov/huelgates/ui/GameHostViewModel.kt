package uva.smov.huelgates.ui

import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class GameHostViewModel : ViewModel() {

    // LiveData para el texto del tiempo (ej. "49:59")
    private val _tiempoRestante = MutableLiveData<String>()
    val tiempoRestante: LiveData<String> get() = _tiempoRestante

    // LiveData para saber si el juego acabó
    private val _juegoTerminado = MutableLiveData<Boolean>()
    val juegoTerminado: LiveData<Boolean> get() = _juegoTerminado

    private var timer: CountDownTimer? = null

    // TIEMPO INICIAL: 50 Minutos (en milisegundos)
    private val TIEMPO_INICIAL_MS = 1 * 60 * 1000L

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
}
