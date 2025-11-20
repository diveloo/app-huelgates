package uva.smov.huelgates.ui.inventory

import androidx.lifecycle.ViewModel
import uva.smov.huelgates.R

class InventoryViewModel : ViewModel() {

    // En un escenario real con Inyección de Dependencias (Hilt),
    // inyectaríamos GameViewModel aquí.
    // Como solución intermedia, recibimos el set de items desde la vista.

    // ==========================================
    //                 ÚTILES
    // ==========================================

    fun getPalaImageResource(items: Set<String>): Int? {
        return if (items.contains("PALA")) R.drawable.pala else null
    }

    fun getLlaveImageResource(items: Set<String>): Int? {
        return if (items.contains("LLAVE")) R.drawable.llave else null
    }

    fun getPartituraImageResource(items: Set<String>): Int? {
        return if (items.contains("PARTITURA")) R.drawable.partitura else null
    }

    fun getLinternaImageResource(items: Set<String>): Int? {
        return if (items.contains("LINTERNA")) R.drawable.linterna else null
    }

    fun getAlicatesImageResource(items: Set<String>): Int? {
        return if (items.contains("ALICATES")) R.drawable.alicates else null
    }

    // ==========================================
    //            GEMAS (QUEST ITEMS)
    // ==========================================

    fun getGemaRojaImageResource(items: Set<String>): Int? {
        return if (items.contains("GEMA_ROJA")) R.drawable.gema_roja else null
    }

    fun getGemaAzulImageResource(items: Set<String>): Int? {
        return if (items.contains("GEMA_AZUL")) R.drawable.gema_azul else null
    }

    fun getGemaMoradaImageResource(items: Set<String>): Int? {
        return if (items.contains("GEMA_MORADA")) R.drawable.gema_morada else null
    }

    fun getGemaNaranjaImageResource(items: Set<String>): Int? {
        return if (items.contains("GEMA_NARANJA")) R.drawable.gema_naranja else null
    }

    fun getGemaVerdeImageResource(items: Set<String>): Int? {
        return if (items.contains("GEMA_VERDE")) R.drawable.gema_verde else null
    }
}