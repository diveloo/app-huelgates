// Archivo: /app/src/main/java/uva/smov/huelgates/ui/crearEquipo/CrearEquipoViewModel.kt

package uva.smov.huelgates.ui.crearEquipo

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Game
import uva.smov.huelgates.data.Problem

class CrearEquipoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FirestoreRepository()

    private val _gameCreatedEvent = MutableLiveData<String?>()
    val gameCreatedEvent: LiveData<String?> = _gameCreatedEvent

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun crearNuevaPartida(templateId: String, nombreEquipo: String, integrantes: List<String>) {
        if (nombreEquipo.isBlank()) {
            _error.value = getApplication<Application>().getString(R.string.error_empty_team_name)
            return
        }

        _isLoading.value = true

        // 1. Comprobar si el nombre del equipo ya existe
        repository.isTeamNameUnique(templateId, nombreEquipo) { isUnique ->
            if (isUnique) {
                // 2. Si es único, obtener los problemas
                getProblemsAndCreateGame(templateId, nombreEquipo, integrantes)
            } else {
                _isLoading.value = false
                _error.value = getApplication<Application>().getString(R.string.error_team_name_in_use)
            }
        }
    }

    private fun getProblemsAndCreateGame(templateId: String, nombreEquipo: String, integrantes: List<String>) {
        // Obtener todos los problemas de la plantilla
        repository.getAllProblemsForTemplateOnce(templateId,
            onResult = { allProblems ->
                // Seleccionar los problemas aleatorios
                val selectedProblems = selectRandomProblems(allProblems)

                if (selectedProblems == null) {
                    _isLoading.value = false
                    _error.value = getApplication<Application>().getString(R.string.error_not_enough_problems)
                    return@getAllProblemsForTemplateOnce
                }

                // Crear la partida con los problemas seleccionados
                repository.createGame(templateId, nombreEquipo, integrantes, selectedProblems,
                    onSuccess = { newGameId ->
                        _isLoading.value = false
                        _gameCreatedEvent.value = newGameId
                    },
                    onFailure = { exception ->
                        _isLoading.value = false
                        _error.value = getApplication<Application>().getString(R.string.error_creating_game, exception.message)
                    }
                )
            },
            onError = { exception ->
                _isLoading.value = false
                _error.value = getApplication<Application>().getString(R.string.error_loading_problems, exception.message)
            }
        )
    }

    /**
     * Selecciona una combinación aleatoria de problemas según las reglas definidas.
     */
    private fun selectRandomProblems(allProblems: List<Problem>): List<Problem>? {
        val problemsByOrder = allProblems.groupBy { it.ordenInt }
        val finalProblemList = mutableListOf<Problem>()

        // Definimos las reglas: orden -> cantidad a coger
        val rules = mapOf(1 to 1, 2 to 1, 3 to 1, 4 to 5, 5 to 5)

        for ((order, count) in rules) {
            val available = problemsByOrder[order] ?: emptyList()
            if (available.size < count) {
                Log.e("ViewModel", "No hay suficientes problemas para el orden $order. Requeridos: $count, disponibles: ${available.size}")
                return null // No se puede crear la partida si no hay suficientes problemas
            }
            finalProblemList.addAll(available.shuffled().take(count))
        }

        return finalProblemList
    }

    fun onGameCreationHandled() {
        _gameCreatedEvent.value = null
    }

    fun onErrorHandled() {
        _error.value = null
    }
}

class CrearEquipoViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CrearEquipoViewModel::class.java)) {
            return CrearEquipoViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}