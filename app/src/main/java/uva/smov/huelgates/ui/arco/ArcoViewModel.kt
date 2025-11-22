package uva.smov.huelgates.ui.arco

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ArcoViewModel : ViewModel() {

    // Texto de la pista actual
    private val _hintText = MutableLiveData<String>().apply {
        value = "Sigue la senda del camino"
    }
    val hintText: LiveData<String> = _hintText
}
