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
import com.bumptech.glide.Glide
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

        // ★ NUEVO: Listeners para la imagen
        binding.btnShowImage.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseImageOverlay.setOnClickListener { viewModel.onToggleImageClicked() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkInitialState()
    }

    private fun observeViewModel() {
        // Visibilidad del contenedor del Quiz
        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizLibro.visibility = if (isVisible) View.VISIBLE else View.GONE

            // Gestionar visibilidad del botón "ojo" cuando se abre/cierra el quiz
            if (isVisible) {
                if (!viewModel.problemImageUrl.value.isNullOrEmpty()) {
                    binding.btnShowImage.visibility = View.VISIBLE
                } else {
                    binding.btnShowImage.visibility = View.GONE
                }
            } else {
                binding.btnShowImage.visibility = View.GONE
            }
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

        // ★ NUEVO: Observer de la URL de la imagen
        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            if (!imageUrl.isNullOrEmpty()) {
                // Cargar imagen con Glide en el overlay (aunque esté oculto)
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.imagenAdjuntaProblema)

                // Si el quiz está visible, mostrar el botón
                if (viewModel.isQuizVisible.value == true) {
                    binding.btnShowImage.visibility = View.VISIBLE
                }
            } else {
                binding.btnShowImage.visibility = View.GONE
            }
        }

        // ★ NUEVO: Observer para mostrar/ocultar el Overlay grande
        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            val hasImage = !viewModel.problemImageUrl.value.isNullOrEmpty()

            if (isVisible && hasImage) {
                binding.imagenAdjuntaProblema.visibility = View.VISIBLE
                binding.btnCloseImageOverlay.visibility = View.VISIBLE
            } else {
                binding.imagenAdjuntaProblema.visibility = View.GONE
                binding.btnCloseImageOverlay.visibility = View.GONE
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