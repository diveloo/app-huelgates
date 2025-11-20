package uva.smov.huelgates.ui.salaCapitular.armarioIzq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentArmarioIzqAbiertoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ArmarioIzqAbiertoFragment : Fragment() {

    private var _binding: FragmentArmarioIzqAbiertoBinding? = null
    private val binding get() = _binding!!

    // 1. GameViewModel Compartido
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local
    private val viewModel: ArmarioIzqViewModel by viewModels {
        ArmarioIzqViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioIzqAbiertoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar estado (¿Cerrado? ¿Abierto? ¿Vacío?)
        viewModel.checkInitialState()

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        // Botón Volver
        binding.buttonBack.setOnClickListener {
            viewModel.onBackClicked()
        }

        // Interacción principal con el cofre (la lógica está en el VM)
        binding.buttonClickCofre.setOnClickListener {
            viewModel.onCofreClicked()
        }

        // Botón Cerrar Quiz (X)
        binding.btnCerrarQuiz.setOnClickListener {
            viewModel.onCloseQuizClicked()
        }

        // Opciones del Quiz
        binding.btnOption1.setOnClickListener { viewModel.onAnswerSelected(0) }
        binding.btnOption2.setOnClickListener { viewModel.onAnswerSelected(1) }
        binding.btnOption3.setOnClickListener { viewModel.onAnswerSelected(2) }
    }

    private fun setupObservers() {
        // 1. Imagen de Fondo
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.armarioBackground.setImageResource(resId)
        }

        // 2. Visibilidad del Quiz
        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizContainer.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        // 3. Visibilidad Botón Volver (se oculta durante el quiz)
        viewModel.isBackVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonBack.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        // 4. Datos de la Pregunta
        viewModel.currentQuestion.observe(viewLifecycleOwner) { question ->
            binding.textQuizQuestion.text = question.text
            binding.btnOption1.text = question.options[0]
            binding.btnOption2.text = question.options[1]
            binding.btnOption3.text = question.options[2]
        }

        // 5. Progreso del Quiz
        viewModel.progressText.observe(viewLifecycleOwner) { progress ->
            binding.textQuizProgress.text = progress
        }

        // 6. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 7. Mensajes
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // 8. Navegación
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
