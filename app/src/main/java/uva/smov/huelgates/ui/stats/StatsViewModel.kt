package uva.smov.huelgates.ui.stats

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Game

class StatsViewModel : ViewModel() {

    private val repository = FirestoreRepository()

    private val _leaderboard = MutableLiveData<List<Game>>()
    val leaderboard: LiveData<List<Game>> = _leaderboard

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
                _leaderboard.value = games
                _isLoading.value = false
            },
            onError = { exception ->
                Log.e("StatsViewModel", "Error loading leaderboard", exception)
                _errorMessage.value = "Error al cargar la clasificación."
                _isLoading.value = false
            }
        )
    }
}