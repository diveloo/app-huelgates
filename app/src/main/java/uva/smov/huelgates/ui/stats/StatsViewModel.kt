package uva.smov.huelgates.ui.stats

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Game
import uva.smov.huelgates.data.RankedGame // <-- Asegúrate de tener este import

class StatsViewModel : ViewModel() {

    private val repository = FirestoreRepository()

    // El LiveData ahora contendrá una lista de RankedGame
    private val _leaderboard = MutableLiveData<List<RankedGame>>()
    val leaderboard: LiveData<List<RankedGame>> = _leaderboard

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadLeaderboard(templateId: String) {
        if (templateId.isBlank()) {
            _errorMessage.value = "No se ha podido identificar la sesión."
            return
        }

        _isLoading.value = true
        repository.getLeaderboardForTemplate(templateId,
            onResult = { games ->
                // Procesamos la lista para calcular los rangos correctamente
                _leaderboard.value = calculateRanks(games)
                _isLoading.value = false
            },
            onError = { exception ->
                Log.e("StatsViewModel", "Error loading leaderboard", exception)
                _errorMessage.value = "Error al cargar la clasificación."
                _isLoading.value = false
            }
        )
    }

    /**
     * Calcula el rango para cada equipo usando ranking "denso".
     * Si hay empate, comparten puesto, y el siguiente ocupa el inmediato posterior.
     * Ejemplo: 100, 90, 90, 80 -> Rangos resultantes: 1º, 2º, 2º, 3º
     */
    private fun calculateRanks(games: List<Game>): List<RankedGame> {
        val rankedList = mutableListOf<RankedGame>()
        if (games.isEmpty()) {
            return rankedList
        }

        // Empezamos con el rango 1
        var currentRank = 1

        // Añadimos el primer equipo directamente
        rankedList.add(RankedGame(games[0], currentRank))

        // Recorremos desde el segundo equipo en adelante
        for (i in 1 until games.size) {
            val previousGame = games[i - 1]
            val currentGame = games[i]

            // Si la puntuación es menor que la del anterior, avanzamos el rango en 1.
            // Si es igual, no hacemos nada (se mantiene el mismo rango).
            if (currentGame.puntuacion < previousGame.puntuacion) {
                currentRank++
            }

            rankedList.add(RankedGame(currentGame, currentRank))
        }

        return rankedList
    }
}
