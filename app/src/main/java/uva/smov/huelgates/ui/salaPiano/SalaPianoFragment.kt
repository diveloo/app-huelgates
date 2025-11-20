package uva.smov.huelgates.ui.salaPiano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSalaPianoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class SalaPianoFragment : Fragment() {

    private var _binding: FragmentSalaPianoBinding? = null
    private val binding get() = _binding!!

    // 1. Shared ViewModels
    private val locationViewModel: LocationViewModel by activityViewModels()
    private val sharedGameViewModel: GameViewModel by activityViewModels()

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

        // Comprueba si el piano ya se resolvió para mostrar la gema
        viewModel.checkInitialState()

        setupInitialScroll()
        setupClickListeners()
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

        // --- ESTO ES LO QUE FALTABA ---
        // Click en la Gema Morada
        binding.buttonGemaMorada.setOnClickListener {
            viewModel.onGemaMoradaClicked()
        }
    }

    private fun setupObservers() {
        // Observar imagen de fondo
        viewModel.salaImage.observe(viewLifecycleOwner) { resId ->
            binding.salaPianoBackgroundImage.setImageResource(resId)
        }

        // --- ESTO TAMBIÉN FALTABA ---
        // Observar visibilidad de la gema
        viewModel.isGemaMoradaVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaMorada.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonGemaMorada.isEnabled = isVisible
        }

        // Observar mensajes
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // Observar sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
