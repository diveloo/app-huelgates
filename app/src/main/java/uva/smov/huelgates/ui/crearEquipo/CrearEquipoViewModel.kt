package uva.smov.huelgates.ui.crearequipo

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Game

class CrearEquipoViewModel : ViewModel() {

    private val repository = FirestoreRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _errorText = MutableLiveData<String?>()
    val errorText: LiveData<String?> = _errorText

    private val _navigateToGame = MutableLiveData<String?>() 
    val navigateToGame: LiveData<String?> = _navigateToGame

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun startGame(teamName: String, players: List<String>, templateId: String) {
        if (validate(teamName, players)) {
            // Antes de crear, aseguramos que el usuario esté autenticado (anónimamente)
            ensureAuthenticated {
                createGameInFirestore(teamName, players, templateId)
            }
        }
    }

    private fun validate(teamName: String, players: List<String>): Boolean {
        if (teamName.isBlank()) {
            _errorText.value = "Debes introducir un nombre de equipo."
            return false
        }
        val validPlayers = players.filter { it.isNotBlank() }
        if (validPlayers.isEmpty()) {
            _errorText.value = "El equipo debe tener al menos un jugador."
            return false
        }
        return true
    }

    private fun ensureAuthenticated(onSuccess: () -> Unit) {
        if (auth.currentUser != null) {
            onSuccess()
        } else {
            _isLoading.value = true
            auth.signInAnonymously()
                .addOnSuccessListener {
                    onSuccess()
                }
                .addOnFailureListener { e ->
                    _isLoading.value = false
                    _errorText.value = "Error de autenticación: ${e.message}"
                }
        }
    }

    private fun createGameInFirestore(teamName: String, players: List<String>, templateId: String) {
        _isLoading.value = true
        
        val validPlayers = players.filter { it.isNotBlank() }
        
        // Obtenemos el ID del usuario anónimo actual (ya NO asignamos userId)
        // El campo userId se eliminó de Game.kt porque las reglas no lo exigen.
        
        val newGame = Game(
            templateId = templateId,
            nombreEquipo = teamName,
            integrantes = validPlayers
        )

        repository.createGame(newGame, 
            onSuccess = { gameId ->
                _isLoading.value = false
                _navigateToGame.value = gameId
            },
            onFailure = { e ->
                _isLoading.value = false
                _errorText.value = "Error al crear la partida: ${e.message}"
            }
        )
    }
    
    fun onErrorShown() {
        _errorText.value = null
    }
    
    fun onNavigationHandled() {
        _navigateToGame.value = null
    }
}
