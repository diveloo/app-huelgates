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

    // CONSTANTES DE IDs FIJOS (Independientes del idioma)
    private val ID_PALA = "PALA"
    private val ID_LLAVE = "LLAVE"
    private val ID_PARTITURA = "PARTITURA"
    private val ID_LINTERNA = "LINTERNA"
    private val ID_ALICATES = "ALICATES"

    private val ID_GEMA_ROJA = "GEMA_ROJA"
    private val ID_GEMA_AZUL = "GEMA_AZUL"
    private val ID_GEMA_MORADA = "GEMA_MORADA"
    private val ID_GEMA_NARANJA = "GEMA_NARANJA"
    private val ID_GEMA_VERDE = "GEMA_VERDE"

    // ==========================================
    //                 ÚTILES
    // ==========================================

    fun getPalaImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_PALA, ignoreCase = true) }) R.drawable.pala else null
    }

    fun getLlaveImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_LLAVE, ignoreCase = true) }) R.drawable.llave else null
    }

    fun getPartituraImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_PARTITURA, ignoreCase = true) }) R.drawable.partitura else null
    }

    fun getLinternaImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_LINTERNA, ignoreCase = true) }) R.drawable.linterna else null
    }

    fun getAlicatesImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_ALICATES, ignoreCase = true) }) R.drawable.alicates else null
    }

    // ==========================================
    //            GEMAS (QUEST ITEMS)
    // ==========================================

    fun getGemaRojaImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_GEMA_ROJA, ignoreCase = true) }) R.drawable.gema_roja else null
    }

    fun getGemaAzulImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_GEMA_AZUL, ignoreCase = true) }) R.drawable.gema_azul else null
    }

    fun getGemaMoradaImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_GEMA_MORADA, ignoreCase = true) }) R.drawable.gema_morada else null
    }

    fun getGemaNaranjaImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_GEMA_NARANJA, ignoreCase = true) }) R.drawable.gema_naranja else null
    }

    fun getGemaVerdeImageResource(items: Set<String>): Int? {
        return if (items.any { it.equals(ID_GEMA_VERDE, ignoreCase = true) }) R.drawable.gema_verde else null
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