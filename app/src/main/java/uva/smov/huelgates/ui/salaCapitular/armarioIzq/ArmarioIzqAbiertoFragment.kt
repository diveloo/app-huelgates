package uva.smov.huelgates.ui.salaCapitular.armarioIzq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import uva.smov.huelgates.R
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

        viewModel.checkInitialState()

        setupClickListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.buttonBack.setOnClickListener { viewModel.onBackClicked() }
        binding.buttonClickCofre.setOnClickListener { viewModel.onCofreClicked() }
        binding.btnBackFromQuiz.setOnClickListener { viewModel.onCloseQuizClicked() } // Botón de volver del Quiz

        binding.btnOption1.setOnClickListener { viewModel.onAnswerSelected(0) }
        binding.btnOption2.setOnClickListener { viewModel.onAnswerSelected(1) }
        binding.btnOption3.setOnClickListener { viewModel.onAnswerSelected(2) }
        binding.btnOption4.setOnClickListener { viewModel.onAnswerSelected(3) }

        binding.btnShowImageArmario.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseFullscreenImageArmario.setOnClickListener { viewModel.onToggleImageClicked() }
    }

    private fun setupObservers() {
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.armarioBackground.setImageResource(resId)
        }

        viewModel.isBackVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonBack.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizContainer.visibility = if (isVisible) View.VISIBLE else View.GONE
            updateHelperButtonsVisibility()
        }

        viewModel.currentQuestion.observe(viewLifecycleOwner) { question ->
            binding.textQuizQuestion.text = question.text
            val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
            buttons.forEach { it.visibility = View.GONE }

            question.options.forEachIndexed { index, text ->
                if (index < buttons.size) {
                    buttons[index].text = text
                    buttons[index].visibility = View.VISIBLE
                }
            }
            updateHelperButtonsVisibility()
        }

        // 5. Progreso del Quiz
        viewModel.progressText.observe(viewLifecycleOwner) { progress ->
            binding.textQuizProgress.text = progress
        }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            updateHelperButtonsVisibility()
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.fullscreenImageArmario)
            }
        }

        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.fullscreenImageContainerArmario.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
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

        viewModel.navigateBack.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().popBackStack()
                viewModel.onNavigationHandled()
            }
        }
    }

    private fun updateHelperButtonsVisibility() {
        val quizVisible = viewModel.isQuizVisible.value == true
        val imageAvailable = !viewModel.problemImageUrl.value.isNullOrEmpty()

        binding.btnShowImageArmario.visibility = if (quizVisible && imageAvailable) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
