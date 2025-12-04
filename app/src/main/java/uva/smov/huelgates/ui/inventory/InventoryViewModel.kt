package uva.smov.huelgates.ui.inventory

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import uva.smov.huelgates.R

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    // En un escenario real con Inyección de Dependencias (Hilt),
    // inyectaríamos GameViewModel aquí.
    // Como solución intermedia, recibimos el set de items desde la vista.

    // ==========================================
    //                 ÚTILES
    // ==========================================

    fun getPalaImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_pala))) R.drawable.pala else null
    }

    fun getLlaveImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_llave))) R.drawable.llave else null
    }

    fun getPartituraImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_partitura))) R.drawable.partitura else null
    }

    fun getLinternaImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_linterna))) R.drawable.linterna else null
    }

    fun getAlicatesImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_alicates))) R.drawable.alicates else null
    }

    // ==========================================
    //            GEMAS (QUEST ITEMS)
    // ==========================================

    fun getGemaRojaImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_gema_roja))) R.drawable.gema_roja else null
    }

    fun getGemaAzulImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_gema_azul))) R.drawable.gema_azul else null
    }

    fun getGemaMoradaImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_gema_morada))) R.drawable.gema_morada else null
    }

    fun getGemaNaranjaImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_gema_naranja))) R.drawable.gema_naranja else null
    }

    fun getGemaVerdeImageResource(items: Set<String>): Int? {
        return if (items.contains(getApplication<Application>().getString(R.string.item_gema_verde))) R.drawable.gema_verde else null
    }
}

class InventoryViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            return InventoryViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}