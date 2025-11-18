package uva.smov.huelgates.ui.sotano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSotanoBinding
import uva.smov.huelgates.ui.SoundManager

class SotanoFragment : Fragment() {

    private var _binding: FragmentSotanoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSotanoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centra la imagen al iniciar
        binding.horizontalScrollViewSotano.post {
            val imageWidth = binding.sotanoBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewSotano.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewSotano.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToPasilloFromSotano.setOnClickListener {
            // Actualiza la ubicación en el ViewModel a "PASILLO"
            locationViewModel.updateLocation("PASILLO")
            // Vuelve a la pantalla anterior
            findNavController().popBackStack()
        }

        // ★★★ LÓGICA NUEVA PARA NAVEGAR AL COFRE ★★★
        binding.clickAreaCofre.setOnClickListener {
            // Actualiza la ubicación a "COFRE"
            locationViewModel.updateLocation("COFRE SOTANO")
            // Navega al nuevo fragmento del cofre
            findNavController().navigate(R.id.action_sotanoFragment_to_cofreSotanoFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
