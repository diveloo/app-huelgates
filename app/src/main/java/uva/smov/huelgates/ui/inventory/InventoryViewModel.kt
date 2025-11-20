package uva.smov.huelgates.ui.inventory

import androidx.lifecycle.ViewModel
import uva.smov.huelgates.R


class InventoryViewModel : ViewModel() {
    // En un escenario real con Inyección de Dependencias (Hilt),
    // inyectaríamos GameViewModel aquí.

    // Como solución intermedia sin Hilt, podemos mapear lógica aquí
    // si le pasamos el set de items.

    fun getPalaImageResource(items: Set<String>): Int? {
        return if (items.contains("PALA")) R.drawable.pala else null
    }

    fun getLlaveImageResource(items: Set<String>): Int? {
        return if (items.contains("LLAVE")) R.drawable.llave else null
    }

    // ... resto de items
}
