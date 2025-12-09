package uva.smov.huelgates.ui.salaCapitular.armarioDer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentArmarioSalaCapitularAbiertoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ArmarioDerAbiertoFragment : Fragment() {

    private var _binding: FragmentArmarioSalaCapitularAbiertoBinding? = null
    private val binding get() = _binding!!

    // 1. GameViewModel Compartido
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local
    private val viewModel: ArmarioDerAbiertoViewModel by viewModels {
        ArmarioDerAbiertoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioSalaCapitularAbiertoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar estado (¿Gema recogida o no?)
        viewModel.checkInitialState()

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        // Clic en la gema
        binding.clickableGema.setOnClickListener {
            viewModel.onGemaClicked()
        }

        // Botón Volver
        binding.buttonBackToCapitularFromAbierto.setOnClickListener {
            viewModel.onBackClicked()
        }
    }

    private fun setupObservers() {
        // 1. Imagen de Fondo
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.armarioBackgroundImage.setImageResource(resId)
        }

        // 2. Visibilidad de la Gema (Clickable)
        viewModel.isGemVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.clickableGema.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.clickableGema.isEnabled = isVisible
        }

        // 3. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 4. Mensajes (Toast)
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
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
