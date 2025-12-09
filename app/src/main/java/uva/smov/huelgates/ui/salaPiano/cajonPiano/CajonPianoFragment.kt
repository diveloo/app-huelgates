package uva.smov.huelgates.ui.salaPiano.cajonPiano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentCajonPianoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class CajonPianoFragment : Fragment() {

    private var _binding: FragmentCajonPianoBinding? = null
    private val binding get() = _binding!!

    // 1. GameViewModel Compartido (Inventario)
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local
    private val viewModel: CajonPianoViewModel by viewModels {
        CajonPianoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCajonPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializamos estado (Cerrado por defecto al entrar)
        viewModel.checkInitialState()

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        // Botón Volver
        binding.buttonBackToSalaPiano.setOnClickListener {
            viewModel.onBackClicked()
        }

        // Botón Abrir Puerta
        binding.buttonAbrirPuerta.setOnClickListener {
            viewModel.onAbrirPuertaClicked()
        }

        // Botón Coger Linterna
        binding.buttonCogerLinterna.setOnClickListener {
            viewModel.onCogerLinternaClicked()
        }
    }

    private fun setupObservers() {
        // 1. Imagen de Fondo
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cajonPianoBackground.setImageResource(resId)
        }

        // 2. Visibilidad Botón Puerta
        viewModel.isPuertaButtonVisible.observe(viewLifecycleOwner) { visible ->
            binding.buttonAbrirPuerta.visibility = if (visible) View.VISIBLE else View.GONE
            binding.buttonAbrirPuerta.isEnabled = visible
        }

        // 3. Visibilidad Botón Linterna
        viewModel.isLinternaButtonVisible.observe(viewLifecycleOwner) { visible ->
            binding.buttonCogerLinterna.visibility = if (visible) View.VISIBLE else View.GONE
            binding.buttonCogerLinterna.isEnabled = visible
        }

        // 4. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 5. Mensajes
        viewModel.messageEvent.observe(viewLifecycleOwner) { msgResId ->
            msgResId?.let {
                // Obtenemos el texto real usando el ID
                val messageText = getString(it)
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // 6. Navegación
        viewModel.navigateBack.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().popBackStack()
                viewModel.onNavigationHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
