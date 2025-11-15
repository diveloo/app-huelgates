package uva.smov.huelgates.ui.capitular

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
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

        // Centra la imagen al iniciar
        binding.horizontalScrollViewCapitular.post {
            val imageWidth = binding.salaCapitularBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewCapitular.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewCapitular.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToPasilloFromCapitular.setOnClickListener {
            // Actualiza la ubicación en el ViewModel a "PASILLO"
            locationViewModel.updateLocation("PASILLO")
            // Vuelve a la pantalla anterior
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
