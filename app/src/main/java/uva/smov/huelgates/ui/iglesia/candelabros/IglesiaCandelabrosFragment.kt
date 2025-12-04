package uva.smov.huelgates.ui.iglesia.candelabros

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentIglesiaCandelabrosBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class IglesiaCandelabrosFragment : Fragment() {

    private var _binding: FragmentIglesiaCandelabrosBinding? = null
    private val binding get() = _binding!!

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: CandelabrosViewModel by viewModels {
        CandelabrosViewModelFactory(requireActivity().application, sharedGameViewModel)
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
        binding.buttonBackToAltar.setOnClickListener {
            viewModel.onBackClicked()
        }
        binding.btnLibroCostes.setOnClickListener {
            viewModel.onLibroClicked()
        }
        binding.btnCerrarQuiz.setOnClickListener {
            viewModel.onCloseQuizClicked()
        }

        binding.btnFijo.setOnClickListener {
            viewModel.checkAnswer(viewModel.OPTION_INDEX_0)
        }
        binding.btnVariable.setOnClickListener {
            viewModel.checkAnswer(viewModel.OPTION_INDEX_1)
        }
        
        binding.buttonGemaNaranjaCandelabros.setOnClickListener {
            viewModel.onGemaClicked()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkInitialState()
    }

    private fun observeViewModel() {
        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizLibro.visibility = if (isVisible) View.VISIBLE else View.GONE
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

        viewModel.messageEvent.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        viewModel.navigateBack.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().popBackStack()
                viewModel.onNavigationHandled()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}