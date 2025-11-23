package uva.smov.huelgates.ui.juego

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

class CodigoJuegoViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _navigateToNarrativa = MutableLiveData<Boolean>()
    val navigateToNarrativa: LiveData<Boolean> get() = _navigateToNarrativa

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun verificarCodigo(codigo: String) {
        if (codigo.isBlank()) {
            _errorMessage.value = "Por favor, introduce un código."
            return
        }

        _isLoading.value = true
        db.collection("Templates")
            .whereEqualTo("codigoAcceso", codigo)
            .whereEqualTo("activa", true)
            .get()
            .addOnSuccessListener { documents ->
                _isLoading.value = false
                if (!documents.isEmpty) {
                    // Código válido y sesión activa
                    _navigateToNarrativa.value = true
                } else {
                    _errorMessage.value = "Código incorrecto o sesión no activa."
                }
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                _errorMessage.value = "Error al verificar el código: ${exception.message}"
            }
    }

    fun onNavigationDone() {
        _navigateToNarrativa.value = false
    }

    fun onErrorShown() {
        _errorMessage.value = null
    }
}
