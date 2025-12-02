package uva.smov.huelgates.ui.juego

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import uva.smov.huelgates.R

class CodigoJuegoViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _navigateToNarrativa = MutableLiveData<String?>()
    val navigateToNarrativa: LiveData<String?> get() = _navigateToNarrativa

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun verificarCodigo(codigo: String) {
        if (codigo.isBlank()) {
            _errorMessage.value = R.string.error_enter_code.toString()
            return
        }

        _isLoading.value = true
        
        // 1. Primero verificamos que el código de la sesión es válido en Firestore
        db.collection("Templates")
            .whereEqualTo("codigoAcceso", codigo)
            .whereEqualTo("activa", true)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val doc = documents.documents[0]
                    val templateId = doc.id
                    
                    // 2. Si el código es válido, iniciamos sesión anónima
                    signInAnonymouslyAndNavigate(templateId)
                } else {
                    _isLoading.value = false
                    _errorMessage.value = R.string.error_invalid_code.toString()
                }
            }
            .addOnFailureListener { exception ->
                _isLoading.value = false
                _errorMessage.value = "Error al verificar el código: ${exception.message}"
            }
    }

    private fun signInAnonymouslyAndNavigate(templateId: String) {
        // Si ya estamos logueados (ej: pruebas), no hace falta reloguear
        if (auth.currentUser != null) {
            _isLoading.value = false
            _navigateToNarrativa.value = templateId
            return
        }

        auth.signInAnonymously()
            .addOnSuccessListener {
                _isLoading.value = false
                // Ahora el usuario tiene un UID temporal y podrá escribir en "Games"
                _navigateToNarrativa.value = templateId
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                _errorMessage.value = "Error de autenticación: ${e.message}"
            }
    }

    fun onNavigationDone() {
        _navigateToNarrativa.value = null
    }

    fun onErrorShown() {
        _errorMessage.value = null
    }
}
