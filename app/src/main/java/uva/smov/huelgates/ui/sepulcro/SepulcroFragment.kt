package uva.smov.huelgates.ui.sepulcro

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.GameViewModel

class SepulcroFragment : Fragment(R.layout.fragment_sala_sepulcro) {

    // Obtenemos el ViewModel compartido (Activity scope)
    private val gameViewModel: GameViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageButton>(R.id.button_back_to_iglesia_from_sepulcro)
        val corona = view.findViewById<ImageView>(R.id.iv_corona_sepulcro)

        // Botón volver
        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Lógica al pulsar la corona
        corona.setOnClickListener {
            verificarGemasYCompletar()
        }
    }

    private fun verificarGemasYCompletar() {
        // Lista de las 5 gemas necesarias
        val gemasNecesarias = setOf(
            "GEMA_ROJA",
            "GEMA_AZUL",
            "GEMA_MORADA",
            "GEMA_NARANJA",
            "GEMA_VERDE"
        )

        // Obtenemos el inventario actual (puede ser null o vacío, por eso el orEmpty)
        val itemsActuales = gameViewModel.inventoryItems.value.orEmpty()

        // Calculamos cuántas gemas tenemos
        // Intersectamos el set de necesarias con el actual para ver cuáles coinciden
        val gemasConseguidas = itemsActuales.intersect(gemasNecesarias)
        val cantidadFaltante = gemasNecesarias.size - gemasConseguidas.size

        if (cantidadFaltante == 0) {
            // ¡TIENE TODAS! -> VICTORIA
            gameViewModel.completarMisionConExito()
            // La navegación a GameOver la maneja el GameHostFragment al observar juegoGanado
        } else {
            // Faltan gemas
            val mensaje = if (cantidadFaltante == 1) {
                "Te falta 1 gema para completar el desafío."
            } else {
                "Te faltan $cantidadFaltante gemas para completar el desafío."
            }
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
        }
    }
}
