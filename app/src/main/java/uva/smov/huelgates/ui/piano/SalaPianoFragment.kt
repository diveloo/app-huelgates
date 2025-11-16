// Archivo: app/src/main/java/uva/smov/huelgates/ui/piano/SalaPianoFragment.kt
package uva.smov.huelgates.ui.piano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.databinding.FragmentSalaPianoBinding

class SalaPianoFragment : Fragment() {

    private var _binding: FragmentSalaPianoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalaPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centra la imagen al iniciar
        binding.horizontalScrollViewPiano.post {
            val imageWidth = binding.salaPianoBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPiano.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPiano.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToPasillo.setOnClickListener {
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
