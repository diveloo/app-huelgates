package uva.smov.huelgates.ui.camino// import android.media.MediaPlayer // Ya no se necesita esta importación
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCaminoBinding
import uva.smov.huelgates.ui.SoundManager // ★ 1. IMPORTA EL GESTOR DE SONIDO UNIFICADO

class CaminoFragment : Fragment() {

    private var _binding: FragmentCaminoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    private var isShovelPicked = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaminoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar el listener para el botón de volver
        binding.buttonBackToArco.setOnClickListener {
            // Actualiza la ubicación al volver atrás
            locationViewModel.updateLocation("ARCO")
            findNavController().popBackStack()
        }

        // Lógica para la carretilla
        binding.clickAreaCarretilla.setOnClickListener {
            if(!isShovelPicked){
                binding.caminoBackgroundImage.setImageResource(R.drawable.camino2)
                it.visibility = View.GONE
                isShovelPicked = true
                SoundManager.playSound(requireContext(), R.raw.item_pickup)
            }
        }

        // Lógica para la puerta del monasterio
        binding.clickAreaPuertaMonasterio.setOnClickListener {
            // ★ 2. LLAMA A playSound() DEL GESTOR CENTRALIZADO ★
            SoundManager.playSound(requireContext(), R.raw.abrir_monasterio)

            // 2. Actualiza la ubicación en el ViewModel
            locationViewModel.updateLocation("PASILLO")

            // 3. Navega al nuevo fragmento
            findNavController().navigate(R.id.action_caminoFragment_to_pasilloFragment)
        }
    }

    // La lógica ahora está centralizada en SoundManager.

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
