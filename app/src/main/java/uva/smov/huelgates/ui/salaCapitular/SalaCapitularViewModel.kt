// Archivo: /app/src/main/java/uva/smov/huelgates/ui/salaCapitular/SalaCapitularViewModel.kt

package uva.smov.huelgates.ui.salaCapitular

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

// Se añade gameViewModel al constructor para poder aplicar penalizaciones.
class SalaCapitularViewModel(private val gameViewModel: GameViewModel) : ViewModel() {

    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    /**
     * Evalúa qué pista mostrar. (La lógica interna no cambia)
     */
    fun checkHints(inventory: Set<String>) {
        val hasRedGem = inventory.contains("GEMA_ROJA")
        val hasKey = inventory.contains("LLAVE")

        val text = when {
            !hasRedGem -> R.string.hint_capitular_wardrobes
            hasRedGem && !hasKey -> R.string.hint_capitular_seats
            else -> ""
        }
        _hintText.value = text.toString()
    }

    /**
     * Se llama cuando el usuario pulsa el botón de pista.
     * Esta función notifica al GameViewModel para que aplique la penalización.
     */
    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }
}

/**
 * Factory necesaria para crear una instancia de SalaCapitularViewModel,
 * pasándole el GameViewModel como parámetro en su constructor.
 */
class SalaCapitularViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalaCapitularViewModel::class.java)) {
            return SalaCapitularViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}