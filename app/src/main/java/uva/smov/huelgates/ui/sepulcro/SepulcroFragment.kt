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

        val itemsActuales = gameViewModel.inventoryItems.value.orEmpty()
        val gemasConseguidas = itemsActuales.intersect(gemasNecesarias)
        val cantidadFaltante = gemasNecesarias.size - gemasConseguidas.size

        if (cantidadFaltante == 0) {
            // ¡TIENE TODAS! -> VICTORIA

            // 1. Actualizamos el estado en el ViewModel y Firestore
            gameViewModel.completarMisionConExito()

            // 2. Preparamos el argumento para indicar que ha ganado
            val bundle = Bundle().apply {
                putBoolean("hasWon", true)
            }

            // 3. NAVEGACIÓN EXPLÍCITA: Vamos directamente al Game Over
            // Asegúrate de que esta acción exista en tu nav_graph.xml (ver nota abajo)
            findNavController().navigate(R.id.action_sepulcro_to_gameOver, bundle)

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
