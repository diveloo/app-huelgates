package uva.smov.huelgates.ui.arco

// import android.media.MediaPlayer // Ya no se necesita esta importación
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArcoBinding
import uva.smov.huelgates.ui.SoundManager // ★ 1. IMPORTA EL GESTOR DE SONIDO UNIFICADO

class ArcoFragment : Fragment() {

    private var _binding: FragmentArcoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArcoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.horizontalScrollView.post {
            val imageWidth = binding.imageView3.width
            val screenWidth = binding.horizontalScrollView.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollView.scrollTo(scrollTo, 0)
            }
        }

        binding.buttonToCamino.setOnClickListener {
            // ★ 2. LLAMA A playSound() DEL GESTOR CENTRALIZADO ★
            // La lógica para decidir si el sonido suena o no ya está dentro del SoundManager.
            SoundManager.playSound(requireContext(), R.raw.footsteps)

            // Actualizamos la ubicación con una etiqueta String.
            locationViewModel.updateLocation("CAMINO")

            // La navegación sigue funcionando igual.
            findNavController().navigate(R.id.action_arcoFragment_to_caminoFragment)
        }
    }

    // Ya no es necesario, hemos centralizado toda la lógica en SoundManager.

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
