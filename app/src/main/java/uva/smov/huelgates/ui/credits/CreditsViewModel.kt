package uva.smov.huelgates.ui.credits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.R

class CreditsViewModel(application: Application) : AndroidViewModel(application) {

    private val _text = MutableLiveData<String>().apply {
        value = getApplication<Application>().getString(R.string.this_is_slideshow_fragment)
    }
    val text: LiveData<String> = _text
}

class CreditsViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreditsViewModel::class.java)) {
            return CreditsViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}