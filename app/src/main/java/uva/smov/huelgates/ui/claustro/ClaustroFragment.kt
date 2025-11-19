package uva.smov.huelgates.ui.claustro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentClaustroBinding

class ClaustroFragment : Fragment() {

    private var _binding: FragmentClaustroBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClaustroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centra la imagen al iniciar
        binding.horizontalScrollViewClaustro.post {
            val imageWidth = binding.claustroBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewClaustro.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewClaustro.scrollTo(scrollTo, 0)
            }
        }

        binding.areaCentro.setOnClickListener {
            // Asegúrate de tener creada esta acción en tu nav_graph.xml
            // ID sugerido: action_claustroFragment_to_centroClaustroFragment
            findNavController().navigate(R.id.action_claustroFragment_to_centroClaustroFragment)
        }
        // Funcionalidad al botón de volver
        binding.buttonBackToPasilloFromClaustro.setOnClickListener {
            locationViewModel.updateLocation("PASILLO")
            findNavController().popBackStack()
        }

        // Lógica para las áreas clicables
        setupClickableAreas()
    }

    private fun setupClickableAreas() {
        // Navegación para el área de tierra 1
        binding.tierraArea1.setOnClickListener {
            findNavController().navigate(R.id.action_claustroFragment_to_claustroCajaFragment)
        }

        // ★★★ Navegación para el área de tierra 2 ★★★
        binding.tierraArea2.setOnClickListener {
            findNavController().navigate(R.id.action_claustroFragment_to_claustroSinCajaFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
