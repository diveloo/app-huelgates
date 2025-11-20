package uva.smov.huelgates.ui.salaCapitular

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSalaCapitularBinding

class SalaCapitularFragment : Fragment() {

    private var _binding: FragmentSalaCapitularBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalaCapitularBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centrar la imagen
        binding.horizontalScrollViewCapitular.post {
            val imageWidth = binding.salaCapitularBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewCapitular.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewCapitular.scrollTo(scrollTo, 0)
            }
        }

        // Al pulsar la puerta izquierda, navega al armario izquierdo (nav_armario)
        binding.clickablePuertaIzquierda.setOnClickListener {
            findNavController().navigate(R.id.action_salaCapitular_to_armarioFragment)
        }

        // Al pulsar la puerta derecha, navega al armario derecho (nav_armario_abierto)
        binding.clickablePuertaDerecha.setOnClickListener {
            // ▼▼▼ LÍNEA CORREGIDA ▼▼▼
            findNavController().navigate(R.id.action_salaCapitular_to_armarioAbiertoFragment)
        }

        binding.clickableSillaDerecha.setOnClickListener {
            // Navegar al fragmento de la silla
            findNavController().navigate(R.id.action_salaCapitular_to_sillaFragment)
        }
        // Funcionalidad del botón de volver
        binding.buttonBackToPasilloFromCapitular.setOnClickListener {
            locationViewModel.updateLocation("PASILLO")
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
