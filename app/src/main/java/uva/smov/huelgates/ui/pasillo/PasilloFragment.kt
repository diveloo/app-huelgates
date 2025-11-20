package uva.smov.huelgates.ui.pasillo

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
import uva.smov.huelgates.databinding.FragmentPasilloBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class PasilloFragment : Fragment() {

    private var _binding: FragmentPasilloBinding? = null
    private val binding get() = _binding!!

    // 1. ViewModels Compartidos
    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val sharedLocationViewModel: LocationViewModel by activityViewModels()

    // 2. ViewModel Local con Factory
    private val viewModel: PasilloViewModel by viewModels {
        PasilloViewModelFactory(sharedGameViewModel, sharedLocationViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPasilloBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupInitialScroll()
        setupClickListeners()
        setupObservers()
    }

    private fun setupInitialScroll() {
        binding.horizontalScrollViewPasillo.post {
            val imageWidth = binding.pasilloBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPasillo.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPasillo.scrollTo(scrollTo, 0)
            }
        }
    }

    private fun setupClickListeners() {
        // Botón Volver
        binding.buttonBackToCamino.setOnClickListener {
            viewModel.onBackClicked()
        }

        // ✅ Puerta Iglesia (La lógica está en el VM)
        binding.clickAreaPuertaIglesia.setOnClickListener {
            viewModel.onPuertaIglesiaClicked()
        }

        // Resto de puertas
        binding.clickAreaPuertaPiano.setOnClickListener { viewModel.onPuertaPianoClicked() }
        binding.clickAreaPuertaCapitular.setOnClickListener { viewModel.onPuertaCapitularClicked() }
        binding.clickAreaPuertaSotano.setOnClickListener { viewModel.onPuertaSotanoClicked() }
        binding.clickAreaPuertaClaustro.setOnClickListener { viewModel.onPuertaClaustroClicked() }

        // Cajones
        binding.clickAreaCajonIzquierdo.setOnClickListener { viewModel.onCajonIzquierdoClicked() }
        binding.clickAreaCajonDerecho.setOnClickListener { viewModel.onCajonDerechoClicked() }
    }

    private fun setupObservers() {
        // 1. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundResId ->
            soundResId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 2. Mensajes (Toast)
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // 3. Navegación
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event?.let {
                when (it) {
                    is PasilloNavigationEvent.ToCamino -> {
                        findNavController().popBackStack()
                    }
                    is PasilloNavigationEvent.ToIglesia -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_iglesiaFragment)
                    }
                    is PasilloNavigationEvent.ToPiano -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_salaPianoFragment)
                    }
                    is PasilloNavigationEvent.ToCapitular -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_salaCapitularFragment)
                    }
                    is PasilloNavigationEvent.ToSotano -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_sotanoFragment)
                    }
                    is PasilloNavigationEvent.ToClaustro -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_claustroFragment)
                    }
                    is PasilloNavigationEvent.ToCajonIzquierdo -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_cajonIzquierdoFragment)
                    }
                    is PasilloNavigationEvent.ToCajonDerecho -> {
                        findNavController().navigate(R.id.action_pasilloFragment_to_cajonDerechoFragment)
                    }
                }
                viewModel.onNavigationHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
