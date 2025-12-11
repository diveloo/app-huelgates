package uva.smov.huelgates.ui.sesiones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Template

class ProblemListViewModel : ViewModel() {

    private val repository = FirestoreRepository()

    private val _sessionDeactivated = MutableLiveData<Boolean>()
    val sessionDeactivated: LiveData<Boolean> = _sessionDeactivated

    fun deactivateSessionIfNeeded(templateId: String) {
        repository.getTemplateById(templateId, {
            template ->
            if (template != null && template.activa) {
                repository.toggleTemplateActivation(template, { newState ->
                    _sessionDeactivated.value = !newState
                }, { 
                    // No se notifica al usuario si falla, para no interrumpir el flujo
                })
            }
        }, {
            // No se notifica al usuario si falla, para no interrumpir el flujo
        })
    }
}
