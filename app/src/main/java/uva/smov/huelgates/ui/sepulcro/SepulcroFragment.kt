// Archivo: app/src/main/java/uva/smov/huelgates/ui/sepulcro/SalaSepulcroFragment.kt
package uva.smov.huelgates.ui.sepulcro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.databinding.FragmentSalaSepulcroBinding

class SepulcroFragment : Fragment() {

    private var _binding: FragmentSalaSepulcroBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalaSepulcroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centra la imagen al iniciar
        binding.horizontalScrollViewSepulcro.post {
            val imageWidth = binding.sepulcroBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewSepulcro.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewSepulcro.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToIglesiaFromSepulcro.setOnClickListener {
            // Actualiza la ubicación en el ViewModel a "IGLESIA"
            locationViewModel.updateLocation("IGLESIA")
            // Vuelve a la pantalla anterior (Iglesia)
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
