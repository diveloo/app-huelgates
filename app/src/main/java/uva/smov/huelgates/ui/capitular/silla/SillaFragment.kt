package uva.smov.huelgates.ui.capitular.silla

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSillaBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class SillaFragment : Fragment() {

    private var _binding: FragmentSillaBinding? = null
    private val binding get() = _binding!!

    // 1. ViewModel Global (Inventario)
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local con Factory
    private val viewModel: SillaViewModel by viewModels {
        SillaViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSillaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar estado (¿Mostramos la llave o no?)
        viewModel.checkInitialState()

        // --- LISTENERS ---
        binding.buttonCogerLlave.setOnClickListener {
            viewModel.onCogerLlaveClicked()
            // Feedback visual inmediato (Toast) - Opcional, podrías moverlo a un LiveData en el VM
            Toast.makeText(context, "Has recogido una LLAVE ANTIGUA", Toast.LENGTH_SHORT).show()
        }

        binding.buttonBack.setOnClickListener {
            viewModel.onBackClicked()
        }

        // --- OBSERVERS ---
        setupObservers()
    }

    private fun setupObservers() {
        // 1. Control visual de la escena (Llave presente vs ausente)
        viewModel.showKeyInScene.observe(viewLifecycleOwner) { showKey ->
            if (showKey) {
                // Escena CON llave
                binding.sillaBackground.setImageResource(R.drawable.sala_capitular_silla_llave)
                binding.buttonCogerLlave.visibility = View.VISIBLE
            } else {
                // Escena SIN llave (vacía)
                binding.sillaBackground.setImageResource(R.drawable.sala_capitular_silla_vacia)
                binding.buttonCogerLlave.visibility = View.GONE
            }
        }

        // 2. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundResId ->
            soundResId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 3. Navegación (Volver atrás)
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
