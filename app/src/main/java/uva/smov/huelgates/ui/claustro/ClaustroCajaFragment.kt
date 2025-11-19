package uva.smov.huelgates.ui.claustro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentClaustroCajaBinding
// import uva.smov.huelgates.managers.SoundManager // Descomenta si usas sonidos

class ClaustroCajaFragment : Fragment() {

    private var _binding: FragmentClaustroCajaBinding? = null
    private val binding get() = _binding!!

    // Usamos una variable de estado para saber en qué paso estamos
    // 0: Tierra normal
    // 1: Cofre desenterrado
    // 2: Zoom en la cerradura
    private var estadoCaja = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClaustroCajaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón volver
        binding.buttonBackToClaustro.setOnClickListener {
            // Si estamos en la cerradura, quizás quieras volver al cofre primero,
            // o salir directamente. Aquí configuramos salir directamente:
            findNavController().popBackStack()
        }

        // Botón interactuar (sirve para la tierra y luego para el cofre)
        binding.buttonInteractuarTierra.setOnClickListener {
            when (estadoCaja) {
                0 -> {
                    // PASO 1: DESENTERRAR EL COFRE
                    // Cambiamos la imagen a la versión con el cofre visible
                    // (Asegúrate de que este sea el nombre correcto de tu imagen del cofre desenterrado)
                    binding.cajaBackground.setImageResource(R.drawable.claustro_caja)

                    // SoundManager.playSound(requireContext(), R.raw.sonido_tierra)

                    // Pasamos al siguiente estado
                    estadoCaja = 1
                }
                1 -> {
                    // PASO 2: ZOOM A LA CERRADURA
                    // Cambiamos la imagen al close-up de la cerradura
                    binding.cajaBackground.setImageResource(R.drawable.cerradura_claustro)

                    // SoundManager.playSound(requireContext(), R.raw.sonido_zoom)

                    // Ocultamos el botón invisible para que no siga cambiando la imagen
                    // (O déjalo activo si quieres añadir interactividad a la cerradura más tarde)
                    binding.buttonInteractuarTierra.visibility = View.GONE

                    binding.cardViewPuzzle.visibility = View.VISIBLE

                    // Pasamos al siguiente estado
                    estadoCaja = 2
                }
                else -> {
                    // Ya estamos en la cerradura
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
