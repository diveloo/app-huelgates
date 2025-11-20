package uva.smov.huelgates.ui.gameover
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R

class GameOverFragment : Fragment(R.layout.fragment_game_over) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Obtener el argumento de si ganó o perdió
        // (Definiremos este argumento en el paso 3)
        val hasWon = arguments?.getBoolean("hasWon") ?: false

        val tvTitle = view.findViewById<TextView>(R.id.tv_game_result_title)
        val tvMessage = view.findViewById<TextView>(R.id.tv_game_result_message)
        val btnHome = view.findViewById<Button>(R.id.btn_back_to_home)

        // 2. Configurar la UI según el resultado
        if (hasWon) {
            tvTitle.text = "¡MISIÓN CUMPLIDA!"
            tvTitle.setTextColor(Color.parseColor("#388E3C")) // Verde
            tvMessage.text = "Has logrado colocar la corona con todas las gemas."
        } else {
            tvTitle.text = "¡TIEMPO AGOTADO!"
            tvTitle.setTextColor(Color.parseColor("#D32F2F")) // Rojo
            tvMessage.text = "Se acabó el tiempo. No has logrado completar la misión."
        }

        // 3. Cargar las estadísticas (Aquí conectarías tu adapter igual que en StatsFragment)
        cargarEstadisticas(view)

        // 4. Botón para volver al inicio
        btnHome.setOnClickListener {
            findNavController().navigate(R.id.action_gameOver_to_home)
        }

        // 5. Bloquear el botón atrás para obligar a usar el botón de pantalla
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Redirigir al home
                findNavController().navigate(R.id.action_gameOver_to_home)
            }
        })
    }

    private fun cargarEstadisticas(view: View) {
        // TODO: Implementar aquí la lógica de tu RecyclerView de puntuaciones
        // Puedes copiar la lógica de tu StatsFragment o usar el mismo ViewModel compartido
    }
}
