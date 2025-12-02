package uva.smov.huelgates.ui.pasillo.cajonIzquierdo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCajonIzquierdoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class CajonIzquierdoFragment : Fragment() {

    private var _binding: FragmentCajonIzquierdoBinding? = null
    private val binding get() = _binding!!

    // 1. ViewModel Global (Inventario)
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local con Factory
    private val viewModel: CajonIzquierdoViewModel by viewModels {
        CajonIzquierdoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCajonIzquierdoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar estado
        viewModel.checkInitialState()

        // --- LISTENERS ---
        binding.buttonBackToPasilloIzq.setOnClickListener {
            viewModel.onBackClicked()
        }

        binding.buttonAbrirCajon.setOnClickListener {
            viewModel.onAbrirCajonClicked()
        }

        binding.buttonCogerPartitura.setOnClickListener {
            viewModel.onCogerPartituraClicked()
            Toast.makeText(context, R.string.msg_got_sheet_music, Toast.LENGTH_SHORT).show()
        }

        // --- OBSERVERS ---
        setupObservers()
    }

    private fun setupObservers() {
        // 1. Imagen del cajón
        viewModel.cajonImage.observe(viewLifecycleOwner) { imageRes ->
            binding.cajonIzqBackgroundImage.setImageResource(imageRes)
        }

        // 2. Estado del botón de abrir (Cajón)
        viewModel.isButtonAbrirEnabled.observe(viewLifecycleOwner) { isEnabled ->
            binding.buttonAbrirCajon.isEnabled = isEnabled
            // Opcional: Podrías ocultarlo con visibility si prefieres que no sea clickable
        }

        // 3. Estado del botón de coger partitura
        viewModel.showPartituraButton.observe(viewLifecycleOwner) { show ->
            binding.buttonCogerPartitura.visibility = if (show) View.VISIBLE else View.GONE
        }

        // 4. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundResId ->
            soundResId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 5. Navegación (Volver)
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
