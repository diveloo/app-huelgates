package uva.smov.huelgates.ui.salaPiano

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SalaPianoViewModel(
    private val gameViewModel: GameViewModel
) : ViewModel() {

    // Estado visual: Imagen de fondo de la sala
    private val _salaImage = MutableLiveData<Int>()
    val salaImage: LiveData<Int> = _salaImage

    // --- INICIALIZACIÓN ---
    fun checkInitialState() {
        // Consultamos al GameViewModel si la partitura ya está puesta
        // Usamos == true para seguridad contra nulos
        val isPlaced = gameViewModel.isPartituraPlaced.value == true

        if (isPlaced) {
            // Si ya está puesta, mostramos la sala con la partitura
            // IMPORTANTE: Asegúrate de tener esta imagen en tus drawables
            _salaImage.value = R.drawable.salapiano_con
        } else {
            // Si no, la sala normal (vacía)
            _salaImage.value = R.drawable.salapiano_sin
        }
    }
}

// Factory para inyectar el GameViewModel
class SalaPianoViewModelFactory(
    private val gameViewModel: GameViewModel
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(SalaPianoViewModel::class.java)) {
            return SalaPianoViewModel(gameViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
