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
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArmarioSalaCapitularDerBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ArmarioDerechoFragment : Fragment() {

    private var _binding: FragmentArmarioSalaCapitularDerBinding? = null
    private val binding get() = _binding!!

    // 1. GameViewModel Compartido
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local
    private val viewModel: ArmarioDerechoViewModel by viewModels {
        ArmarioDerechoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioSalaCapitularDerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar estado visual
        viewModel.checkInitialState()

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        // Clic principal en el armario (o las cadenas)
        binding.actionAreaArmarioDer.setOnClickListener {
            viewModel.onArmarioClicked()
        }

        // Botón Volver
        binding.buttonBackToCapitular.setOnClickListener {
            viewModel.onBackClicked()
        }
    }

    private fun setupObservers() {
        // 1. Imagen de fondo
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.armarioDerBackground.setImageResource(resId)
        }

        // 2. Mensajes
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // 3. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 4. Navegación (Entrar al armario abierto)
        viewModel.navigateToInside.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().navigate(R.id.action_armarioDerechoCerrado_to_abierto)
                viewModel.onNavigationHandled()
            }
        }

        // 5. Navegación (Volver atrás)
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
