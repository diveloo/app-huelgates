// Archivo: /app/src/main/java/uva/smov/huelgates/ui/arco/ArcoViewModel.kt

package uva.smov.huelgates.ui.arco

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

// El ViewModel ahora recibe GameViewModel para poder aplicar penalizaciones.
class ArcoViewModel(application: Application, private val gameViewModel: GameViewModel) : AndroidViewModel(application) {

    // LiveData para el texto de la pista (sin cambios)
    private val _hintText = MutableLiveData<String>().apply {
        value = application.getString(R.string.sigue_senda_camino)
    }
    val hintText: LiveData<String> = _hintText

    /**
     * Se llama cuando el usuario solicita una pista.
     * Esta función notifica al GameViewModel para que aplique la penalización.
     */
    fun onHintRequested() {
        gameViewModel.applyPenaltyLocationHint()
    }
}

/**
 * Factory necesaria para crear una instancia de ArcoViewModel,
 * pasándole el GameViewModel como parámetro en su constructor.
 */
class ArcoViewModelFactory(private val application: Application, private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArcoViewModel::class.java)) {
            return ArcoViewModel(application, gameViewModel) as T
        }
        throw IllegalArgumentException(application.getString(R.string.unknown_viewmodel_class))
    }
}