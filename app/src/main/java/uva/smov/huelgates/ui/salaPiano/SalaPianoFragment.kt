package uva.smov.huelgates.ui.salaPiano

import android.app.AlertDialog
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

    // ViewModels Compartidos
    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val sharedLocationViewModel: LocationViewModel by activityViewModels()

    // ViewModel Local con Factory
    private val viewModel: SalaPianoViewModel by viewModels {
        SalaPianoViewModelFactory(sharedGameViewModel, sharedLocationViewModel)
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

        // Inicializar estado de la pista y objetos
        viewModel.checkHintState()

        setupScroll()
        setupListeners()
        setupObservers()
    }

    private fun setupScroll() {
        binding.horizontalScrollViewPiano.post {
            val imageWidth = binding.salaPianoBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPiano.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPiano.scrollTo(scrollTo, 0)
            }
        }
    }

    private fun setupListeners() {
        binding.buttonBackToPasillo.setOnClickListener {
            viewModel.onBackClicked()
        }

        // Listener del Botón de Pista
        binding.btnHintPiano.setOnClickListener {
            viewModel.onHintRequested()
            showHintDialog()
        }

        // Listeners de interacción
        binding.buttonPartitura.setOnClickListener { viewModel.onPartituraClicked() }
        binding.buttonAbrirCajonPiano.setOnClickListener { viewModel.onCajonPianoClicked() }
        binding.buttonGemaMorada.setOnClickListener { viewModel.onGemaMoradaClicked() }
    }

    private fun showHintDialog() {
        val currentHintId = viewModel.hintText.value ?: 0
        if (currentHintId == 0) {
            // Fallback por si acaso
            return
        }
        val currentHintString = getString(currentHintId)

        AlertDialog.Builder(requireContext())
            .setTitle("Pista")
            .setIcon(R.drawable.ic_pista)
            .setMessage(currentHintString)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun setupObservers() {
        // 1. Navegación
        viewModel.navigationEvent.observe(viewLifecycleOwner) { destination ->
            destination?.let {
                when (it) {
                    "PASILLO" -> findNavController().popBackStack()
                    "PIANO" -> findNavController().navigate(R.id.action_salaPianoFragment_to_pianoFragment)
                    "CAJON_PIANO" -> findNavController().navigate(R.id.action_salaPianoFragment_to_cajonPianoFragment)
                }
                viewModel.onNavigationHandled()
            }
        }

        // 2. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundResId ->
            soundResId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 3. Visibilidad Gema Morada
        viewModel.isGemaVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaMorada.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonGemaMorada.isEnabled = isVisible
        }

        // 4. Mensajes (Toasts)
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                // Check if it's an Int (Resource ID) or String
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // 5. Visibilidad del Botón de Pista
        viewModel.isHintVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.btnHintPiano.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        // ★ 6. Imagen de Fondo (Sala Piano con/sin partitura)
        viewModel.backgroundRes.observe(viewLifecycleOwner) { resId ->
            binding.salaPianoBackgroundImage.setImageResource(resId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}