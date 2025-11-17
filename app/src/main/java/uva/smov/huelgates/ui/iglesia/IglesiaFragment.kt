// Archivo: app/src/main/java/uva/smov/huelgates/ui/iglesia/IglesiaFragment.kt
package uva.smov.huelgates.ui.iglesia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentIglesiaBinding
import uva.smov.huelgates.ui.SoundManager

class IglesiaFragment : Fragment() {

    private var _binding: FragmentIglesiaBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIglesiaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centra la imagen al iniciar
        binding.horizontalScrollViewIglesia.post {
            val imageWidth = binding.iglesiaBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewIglesia.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewIglesia.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToPasilloFromIglesia.setOnClickListener {
            locationViewModel.updateLocation("PASILLO")
            findNavController().popBackStack()
        }

        // ★★★ LÓGICA NUEVA PARA ENTRAR AL SEPULCRO ★★★
        binding.clickAreaPuertaSepulcro.setOnClickListener {
            SoundManager.playSound(requireContext(),R.raw.abrir_puerta)
            locationViewModel.updateLocation("SEPULCRO") // Actualiza la ubicación
            findNavController().navigate(R.id.action_iglesiaFragment_to_salaSepulcroFragment) // Navega
        }

        // ★★★ LÓGICA NUEVA PARA IR AL ALTAR ★★★
        binding.clickAreaAltar.setOnClickListener {
            locationViewModel.updateLocation("ALTAR") // Actualiza la ubicación
            findNavController().navigate(R.id.action_iglesiaFragment_to_iglesiaAltarFragment)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
