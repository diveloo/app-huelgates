package uva.smov.huelgates.ui.salaPiano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSalaPianoBinding
import uva.smov.huelgates.ui.GameViewModel

class SalaPianoFragment : Fragment() {

    private var _binding: FragmentSalaPianoBinding? = null
    private val binding get() = _binding!!

    // 1. Shared ViewModels
    private val locationViewModel: LocationViewModel by activityViewModels()
    private val sharedGameViewModel: GameViewModel by activityViewModels() // Necesario para el Factory

    // 2. ViewModel Local con Factory
    private val viewModel: SalaPianoViewModel by viewModels {
        SalaPianoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalaPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- INICIALIZAR ESTADO (Imagen correcta) ---
        viewModel.checkInitialState()

        // --- SCROLL INICIAL ---
        setupInitialScroll()

        // --- LISTENERS ---
        setupClickListeners()

        // --- OBSERVERS ---
        setupObservers()
    }

    private fun setupInitialScroll() {
        binding.horizontalScrollViewPiano.post {
            val imageWidth = binding.salaPianoBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPiano.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPiano.scrollTo(scrollTo, 0)
            }
        }
    }

    private fun setupClickListeners() {
        // Ir al zoom del piano
        binding.buttonPartitura.setOnClickListener {
            findNavController().navigate(R.id.action_salaPianoFragment_to_pianoFragment)
        }

        // Volver al pasillo
        binding.buttonBackToPasillo.setOnClickListener {
            locationViewModel.updateLocation("PASILLO")
            findNavController().popBackStack()
        }

        // Abrir cajón
        binding.buttonAbrirCajonPiano.setOnClickListener {
            findNavController().navigate(R.id.action_salaPianoFragment_to_cajonPianoFragment)
        }
    }

    private fun setupObservers() {
        // Observamos el cambio de imagen de la sala
        viewModel.salaImage.observe(viewLifecycleOwner) { resId ->
            // Cambiamos la imagen de fondo (asegúrate de que el ID en XML es sala_piano_background_image o similar)
            binding.salaPianoBackgroundImage.setImageResource(resId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
