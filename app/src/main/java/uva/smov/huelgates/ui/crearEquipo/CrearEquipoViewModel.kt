// Archivo: /app/src/main/java/uva/smov/huelgates/ui/crearEquipo/CrearEquipoViewModel.kt

// VERIFICADO: El paquete es 'crearEquipo'
package uva.smov.huelgates.ui.crearEquipo

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Game

class CrearEquipoViewModel : ViewModel() {

    private val repository = FirestoreRepository()

    // Notifica al Fragment que la partida se creó y devuelve el ID
    private val _gameCreatedEvent = MutableLiveData<String?>()
    val gameCreatedEvent: LiveData<String?> = _gameCreatedEvent

    // --- AÑADIDO: LiveData para el estado de carga ---
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // --- AÑADIDO: LiveData para manejar errores ---
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    /**
     * CORREGIDO: La función ahora acepta la lista de integrantes.
     */
    fun crearNuevaPartida(templateId: String, nombreEquipo: String, integrantes: List<String>) {
        if (nombreEquipo.isBlank()) {
            _error.value = "El nombre del equipo no puede estar vacío."
            return
        }

        _isLoading.value = true // Inicia la carga

        repository.createGame(templateId, nombreEquipo, integrantes,
            onSuccess = { newGameId ->
                _isLoading.value = false // Finaliza la carga
                _gameCreatedEvent.value = newGameId // ¡Éxito!
            },
            onFailure = { exception ->
                _isLoading.value = false // Finaliza la carga
                _error.value = "Error al crear la partida: ${exception.message}"
            }
        )
    }

    // Resetea el evento para que no se dispare de nuevo (ej. al girar pantalla)
    fun onGameCreationHandled() {
        _gameCreatedEvent.value = null
    }

    // --- AÑADIDO: Método para resetear el error una vez mostrado ---
    fun onErrorHandled() {
        _error.value = null
    }
}