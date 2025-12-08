package uva.smov.huelgates.ui.sotano.cofrePuzzle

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
        binding.buttonBackToCofre.setOnClickListener { viewModel.onBackClicked() }

        binding.btnVerify.setOnClickListener {
            val input = binding.editTextCode.text.toString().trim()
            if (input.isNotEmpty()) {
                viewModel.onVerifyCode(input)
            } else {
                Toast.makeText(context, "Introduce un número", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonGemaVerde.setOnClickListener { viewModel.onGemClicked() }

        binding.btnHintPuzzleSotano.setOnClickListener { viewModel.onHintClicked() }

        binding.btnShowImageSotano.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseFullscreenImageSotano.setOnClickListener { viewModel.onToggleImageClicked() }
    }

    private fun setupObservers() {
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cofreBackground.setImageResource(resId)
        }

        viewModel.isPuzzleVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.cardPuzzleContainer.visibility = if (isVisible) View.VISIBLE else View.GONE
            updateHelperButtonsVisibility()
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            binding.puzzleText.text = enunciado
        }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            updateHelperButtonsVisibility()
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.fullscreenImageSotano)
            }
        }

        viewModel.isHintAvailable.observe(viewLifecycleOwner) { updateHelperButtonsVisibility() }

        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.fullscreenImageContainerSotano.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.isGemVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaVerde.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        viewModel.soundEvent.observe(viewLifecycleOwner) { sound ->
            sound?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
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
        val puzzleVisible = viewModel.isPuzzleVisible.value == true
        val hintAvailable = viewModel.isHintAvailable.value == true
        val imageAvailable = !viewModel.problemImageUrl.value.isNullOrEmpty()

        binding.btnHintPuzzleSotano.visibility = if (puzzleVisible && hintAvailable) View.VISIBLE else View.GONE
        binding.btnShowImageSotano.visibility = if (puzzleVisible && imageAvailable) View.VISIBLE else View.GONE
        
        if (imageAvailable && puzzleVisible) {
            val params = binding.btnShowImageSotano.layoutParams as ConstraintLayout.LayoutParams
            if (hintAvailable) {
                params.topToBottom = R.id.btn_hint_puzzle_sotano
                params.topToTop = ConstraintLayout.LayoutParams.UNSET
                params.topMargin = (8 * resources.displayMetrics.density).toInt()
            } else {
                params.topToBottom = ConstraintLayout.LayoutParams.UNSET
                params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                params.topMargin = (16 * resources.displayMetrics.density).toInt()
            }
            binding.btnShowImageSotano.layoutParams = params
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
