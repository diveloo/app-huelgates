// Archivo: app/src/main/java/uva/smov/huelgates/LocationViewModel.kt
package uva.smov.huelgates

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class LocationViewModel : ViewModel() {

    // USA STRINGS PARA IDENTIFICAR LAS SALAS
    private val _currentLocation = MutableLiveData<String>("ARCO") // Ubicación inicial
    val currentLocation: LiveData<String> get() = _currentLocation

    fun updateLocation(newLocation: String) {
        _currentLocation.value = newLocation
    }
}
