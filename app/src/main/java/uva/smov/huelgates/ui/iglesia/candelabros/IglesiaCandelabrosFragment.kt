package uva.smov.huelgates.ui.iglesia.candelabros

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentIglesiaCandelabrosBinding
import uva.smov.huelgates.ui.GameViewModel

class IglesiaCandelabrosFragment : Fragment() {

    private var _binding: FragmentIglesiaCandelabrosBinding? = null
    private val binding get() = _binding!!

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: CandelabrosViewModel by viewModels {
        CandelabrosViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentIglesiaCandelabrosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.buttonBackToAltar.setOnClickListener { viewModel.onBackClicked() }
        binding.btnLibroCostes.setOnClickListener { viewModel.onLibroClicked() }
        binding.btnCerrarQuiz.setOnClickListener { viewModel.onCloseQuizClicked() }
        
        // CORREGIDO: Usamos OPTION_INDEX_0 y OPTION_INDEX_1 definidos en el ViewModel
        binding.btnFijo.setOnClickListener { viewModel.checkAnswer(viewModel.OPTION_INDEX_0) }
        binding.btnVariable.setOnClickListener { viewModel.checkAnswer(viewModel.OPTION_INDEX_1) }
    }

    private fun setupObservers() {
        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizLibro.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonBackToAltar.visibility = if (isVisible) View.GONE else View.VISIBLE
        }
        viewModel.questionText.observe(viewLifecycleOwner) { text -> binding.textQuizQuestion.text = text }
        viewModel.progressText.observe(viewLifecycleOwner) { text -> binding.textQuizProgress.text = text }
        
        // Nuevo Observer para actualizar los textos de los botones
        viewModel.answerOptions.observe(viewLifecycleOwner) { options ->
            if (options.size >= 2) {
                binding.btnFijo.text = options[0]
                binding.btnVariable.text = options[1]
            }
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }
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
