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
import com.bumptech.glide.Glide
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

        // ★ NUEVO: Listeners para la imagen superpuesta
        binding.btnShowImageSotano.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseImageOverlaySotano.setOnClickListener { viewModel.onToggleImageClicked() }
    }

    private fun setupObservers() {
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cofreBackground.setImageResource(resId)
        }

        viewModel.isPuzzleVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.cardPuzzleContainer.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            binding.puzzleText.text = enunciado
        }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            if (!imageUrl.isNullOrEmpty()) {
                binding.btnShowImageSotano.visibility = View.VISIBLE
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.imagenAdjuntaProblemaSotano)
            } else {
                binding.btnShowImageSotano.visibility = View.GONE
                binding.imagenAdjuntaProblemaSotano.visibility = View.GONE
            }
        }

        viewModel.isHintAvailable.observe(viewLifecycleOwner) { isAvailable ->
            binding.btnHintPuzzleSotano.visibility = if (isAvailable) View.VISIBLE else View.GONE
        }

        // ★ NUEVO: Observer para la visibilidad de la imagen Overlay
        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            val hasImage = !viewModel.problemImageUrl.value.isNullOrEmpty()
            if (isVisible && hasImage) {
                binding.imagenAdjuntaProblemaSotano.visibility = View.VISIBLE
                binding.btnCloseImageOverlaySotano.visibility = View.VISIBLE
            } else {
                binding.imagenAdjuntaProblemaSotano.visibility = View.GONE
                binding.btnCloseImageOverlaySotano.visibility = View.GONE
            }
        }

        viewModel.isGemVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaVerde.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
