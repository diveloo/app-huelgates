package uva.smov.huelgates.ui.pasillo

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
import uva.smov.huelgates.databinding.FragmentPasilloBinding
import uva.smov.huelgates.ui.SoundManager // ★ 1. IMPORTA EL GESTOR DE SONIDO UNIFICADO

class PasilloFragment : Fragment() {

    private var _binding: FragmentPasilloBinding? = null
    private val binding get() = _binding!!

    // Obtenemos la instancia del ViewModel compartido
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

        // Centra la imagen al iniciar
        binding.horizontalScrollViewPasillo.post {
            val imageWidth = binding.pasilloBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPasillo.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPasillo.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToCamino.setOnClickListener {
            locationViewModel.updateLocation("CAMINO")
            findNavController().popBackStack()
        }

        // Lógica para entrar a la Sala del Piano
        binding.clickAreaPuertaPiano.setOnClickListener {
            // ★ 2. LLAMA A playSound() DEL GESTOR CENTRALIZADO ★
            SoundManager.playSound(requireContext(), R.raw.abrir_puerta)
            locationViewModel.updateLocation("PIANO")
            findNavController().navigate(R.id.action_pasilloFragment_to_salaPianoFragment)
        }

        // Lógica para entrar a la Sala Capitular
        binding.clickAreaPuertaCapitular.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.abrir_puerta)
            locationViewModel.updateLocation("CAPITULAR")
            findNavController().navigate(R.id.action_pasilloFragment_to_salaCapitularFragment)
        }

        // Lógica para entrar a la Iglesia
        binding.clickAreaPuertaIglesia.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.abrir_puerta)
            locationViewModel.updateLocation("IGLESIA")
            findNavController().navigate(R.id.action_pasilloFragment_to_iglesiaFragment)
        }

        // Lógica para entrar al Sótano
        binding.clickAreaPuertaSotano.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.abrir_puerta)
            locationViewModel.updateLocation("SOTANO")
            findNavController().navigate(R.id.action_pasilloFragment_to_sotanoFragment)
        }

        // Lógica para entrar al Claustro
        binding.clickAreaPuertaClaustro.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.abrir_puerta) // Reutilizamos el sonido
            locationViewModel.updateLocation("CLAUSTRO") // Actualiza la ubicación
            findNavController().navigate(R.id.action_pasilloFragment_to_claustroFragment) // Navega
        }

        binding.clickAreaCajonIzquierdo.setOnClickListener {
            findNavController().navigate(R.id.action_pasilloFragment_to_cajonIzquierdoFragment)
        }

        binding.clickAreaCajonDerecho.setOnClickListener {
            findNavController().navigate(R.id.action_pasilloFragment_to_cajonDerechoFragment)
        }
    }


    // La lógica ahora está completamente centralizada en SoundManager.

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
