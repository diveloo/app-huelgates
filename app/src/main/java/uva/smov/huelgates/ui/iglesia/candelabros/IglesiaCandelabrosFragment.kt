package uva.smov.huelgates.ui.iglesia.candelabros

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentIglesiaCandelabrosBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager
import uva.smov.huelgates.util.showCustomToast

class IglesiaCandelabrosFragment : Fragment() {

    private var _binding: FragmentIglesiaCandelabrosBinding? = null
    private val binding get() = _binding!!

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: CandelabrosViewModel by viewModels {
        CandelabrosViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIglesiaCandelabrosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.buttonBackToAltar.setOnClickListener { viewModel.onBackClicked() }
        binding.btnLibroCostes.setOnClickListener { viewModel.onLibroClicked() }
        binding.btnBackFromQuizIglesia.setOnClickListener { viewModel.onCloseQuizClicked() } // Botón de volver del Quiz

        binding.btnFijo.setOnClickListener { viewModel.checkAnswer(viewModel.OPTION_INDEX_0) }
        binding.btnVariable.setOnClickListener { viewModel.checkAnswer(viewModel.OPTION_INDEX_1) }

        binding.buttonGemaNaranjaCandelabros.setOnClickListener { viewModel.onGemaClicked() }

        binding.btnShowImageIglesia.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseFullscreenImageIglesia.setOnClickListener { viewModel.onToggleImageClicked() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkInitialState()
    }

    private fun observeViewModel() {
        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizLibro.visibility = if (isVisible) View.VISIBLE else View.GONE
            updateHelperButtonsVisibility()
        }

        viewModel.questionText.observe(viewLifecycleOwner) { question ->
            binding.textQuizQuestion.text = question
        }

        viewModel.progressText.observe(viewLifecycleOwner) { progress ->
            binding.textQuizProgress.text = progress
        }

        viewModel.answerOptions.observe(viewLifecycleOwner) { options ->
            if (options != null && options.size >= 2) {
                binding.btnFijo.text = options[0]
                binding.btnVariable.text = options[1]
            }
        }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            updateHelperButtonsVisibility()
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.fullscreenImageIglesia)
            }
        }

        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.fullscreenImageContainerIglesia.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { message ->
            message?.let {
                showCustomToast(requireContext(), it)
                viewModel.onMessageHandled()
            }
        }

        viewModel.navigateBack.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().popBackStack()
                viewModel.onNavigationHandled()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { 
            // Puedes mostrar un ProgressBar o similar
        }

        viewModel.isGemaNaranjaVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaNaranjaCandelabros.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.soundEvent.observe(viewLifecycleOwner) { soundResId ->
            soundResId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }
    }

    private fun updateHelperButtonsVisibility() {
        val quizVisible = viewModel.isQuizVisible.value == true
        val imageAvailable = !viewModel.problemImageUrl.value.isNullOrEmpty()

        binding.btnShowImageIglesia.visibility = if (quizVisible && imageAvailable) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
