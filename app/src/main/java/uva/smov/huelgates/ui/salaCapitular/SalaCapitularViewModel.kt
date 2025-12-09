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

    private val _hintText = MutableLiveData<Int>()
    val hintText: LiveData<Int> = _hintText

    /**
     * Evalúa qué pista mostrar. (La lógica interna no cambia)
     */
    fun checkHints() {
        // 1. Comprobar estado de la Gema Roja (¿La tiene o ya la puso?)
        // Nota: GEMA_ROJA suele ser el premio final de esta sala, así que si la tiene, la sala está "casi" hecha.
        // Pero si la lógica es "para conseguir la gema roja necesitas abrir el armario"...

        val hasRedGem = gameViewModel.hasItem("GEMA_ROJA")
        val consumedRedGem = gameViewModel.hasConsumedItem("GEMA_ROJA") // Por si acaso se implementa colocarla
        val isRedGemFound = hasRedGem || consumedRedGem

        // 2. Comprobar estado de la Llave (¿La tiene o ya la usó?)
        val hasKey = gameViewModel.hasItem("LLAVE")
        val consumedKey = gameViewModel.hasConsumedItem("LLAVE")
        val isKeyFound = hasKey || consumedKey

        // LÓGICA DE PISTAS:
        // - Si NO ha encontrado la gema roja -> Su objetivo es encontrarla.
        //   - Si NO ha encontrado la llave -> Probablemente la necesita para abrir algo (ej. silla -> armario).
        //   - Si YA tiene la llave -> Debe usarla (en el armario derecho).

        val textResId = when {
            !hasRedGem -> R.string.hint_capitular_wardrobes
            hasRedGem && !hasKey -> R.string.hint_capitular_seats
            else -> 0 // 0 indica sin pista
        }
        
        if (textResId != 0) {
            _hintText.value = textResId
        } else {
             // Opcional: manejar el caso de "sin pista" si es necesario, 
             // pero el Fragment chequea isNotEmpty() en el código original. 
             // Ahora checkearemos null o 0.
             _hintText.value = 0
        }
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