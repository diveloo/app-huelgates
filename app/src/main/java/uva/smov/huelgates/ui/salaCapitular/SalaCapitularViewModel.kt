package uva.smov.huelgates.ui.salaCapitular

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SalaCapitularViewModel : ViewModel() {

    private val _hintText = MutableLiveData<String>()
    val hintText: LiveData<String> = _hintText

    /**
     * Evalúa qué pista mostrar.
     * Ajustado para aceptar Set<String> que es lo que usa GameViewModel.
     */
    fun checkHints(inventory: Set<String>) {
        val hasRedGem = inventory.contains("GEMA_ROJA")
        val hasKey = inventory.contains("LLAVE")

        val text = when {
            !hasRedGem -> "Revisa bien en los armarios"
            hasRedGem && !hasKey -> "Mira bien en los asientos de la sala..."
            else -> ""
        }
        _hintText.value = text
    }
}
