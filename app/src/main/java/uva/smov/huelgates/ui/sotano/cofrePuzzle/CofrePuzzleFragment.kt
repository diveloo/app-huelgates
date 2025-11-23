package uva.smov.huelgates.ui.sotano.cofrePuzzle

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
// Asegúrate de que el binding coincida con el nombre de tu XML
import uva.smov.huelgates.databinding.FragmentCofrePuzzleBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class CofrePuzzleFragment : Fragment() {

    private var _binding: FragmentCofrePuzzleBinding? = null
    private val binding get() = _binding!!

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: CofrePuzzleViewModel by viewModels {
        CofrePuzzleViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCofrePuzzleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.checkInitialState()
        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        // Botón Volver
        binding.buttonBackToCofre.setOnClickListener {
            viewModel.onBackClicked()
        }

        // Botón Verificar Código
        binding.btnVerify.setOnClickListener {
            val input = binding.editTextCode.text.toString().trim()
            if (input.isNotEmpty()) {
                viewModel.onVerifyCode(input)
            } else {
                Toast.makeText(context, "Introduce un número", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón Gema Verde
        binding.buttonGemaVerde.setOnClickListener {
            viewModel.onGemClicked()
        }
    }

    private fun setupObservers() {
        // Fondo (Cerradura vs Cofre Abierto)
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cofreBackground.setImageResource(resId)
        }

        // Visibilidad del Panel del Puzzle
        viewModel.isPuzzleVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.cardPuzzleContainer.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            binding.puzzleText.text = enunciado // O HtmlCompat.fromHtml(enunciado...)
        }
        // Visibilidad de la Gema
        viewModel.isGemVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaVerde.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        // Mensajes
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { sound ->
            sound?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // Navegación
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
