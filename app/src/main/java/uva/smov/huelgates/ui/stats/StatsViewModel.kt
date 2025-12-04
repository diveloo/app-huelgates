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

    private val _leaderboard = MutableLiveData<List<RankedGame>>()
    val leaderboard: LiveData<List<RankedGame>> = _leaderboard

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _gameDeletedEvent = MutableLiveData<Boolean>()
    val gameDeletedEvent: LiveData<Boolean> = _gameDeletedEvent

    private var currentTemplateId: String? = null

    fun loadLeaderboard(templateId: String) {
        currentTemplateId = templateId
        if (templateId.isBlank()) {
            _errorMessage.value = "No se ha podido identificar la sesión."
            return
        }

        _isLoading.value = true
        repository.getLeaderboardForTemplate(templateId,
            onResult = { games ->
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

    fun deleteGame(game: Game) {
        _isLoading.value = true
        repository.deleteGame(game.gameId) { success, exception ->
            if (success) {
                _gameDeletedEvent.value = true
            } else {
                _errorMessage.value = "Error al eliminar el equipo: ${exception?.message}"
            }
            _isLoading.value = false
        }
    }

    fun onGameDeleted() {
        _gameDeletedEvent.value = false
        currentTemplateId?.let { loadLeaderboard(it) }
    }

    private fun calculateRanks(games: List<Game>): List<RankedGame> {
        val rankedList = mutableListOf<RankedGame>()
        if (games.isEmpty()) {
            return rankedList
        }

        var currentRank = 1
        rankedList.add(RankedGame(games[0], currentRank))

        for (i in 1 until games.size) {
            val previousGame = games[i - 1]
            val currentGame = games[i]

            if (currentGame.puntuacion < previousGame.puntuacion) {
                currentRank++
            }

            rankedList.add(RankedGame(currentGame, currentRank))
        }

        return rankedList
    }
}
