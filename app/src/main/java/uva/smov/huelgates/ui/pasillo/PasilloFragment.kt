package uva.smov.huelgates.ui.pasillo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.databinding.FragmentPasilloBinding

class PasilloFragment : Fragment() {

    private var _binding: FragmentPasilloBinding? = null
    private val binding get() = _binding!!

    // 1. Obtenemos la instancia del ViewModel compartido
    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPasilloBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 2. Centra la imagen al iniciar (opcional pero recomendado)
        binding.horizontalScrollViewPasillo.post {
            val imageWidth = binding.pasilloBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPasillo.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPasillo.scrollTo(scrollTo, 0)
            }
        }

        // 3. ★★★ AÑADE LA FUNCIONALIDAD AL BOTÓN DE VOLVER ★★★
        binding.buttonBackToCamino.setOnClickListener {
            // Actualiza la ubicación en el ViewModel a "CAMINO"
            locationViewModel.updateLocation("CAMINO")

            // Usa popBackStack() para volver a la pantalla anterior en el gráfico de navegación
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
