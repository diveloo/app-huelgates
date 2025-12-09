package uva.smov.huelgates.ui.claustro.claustroCaja

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentClaustroCajaBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ClaustroCajaFragment : Fragment() {

    private var _binding: FragmentClaustroCajaBinding? = null
    private val binding get() = _binding!!

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: ClaustroCajaViewModel by viewModels {
        ClaustroCajaViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentClaustroCajaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.checkInitialState()
        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.buttonBackToClaustro.setOnClickListener { findNavController().popBackStack() }
        binding.buttonInteractuarTierra.setOnClickListener { viewModel.onInteractClicked() }
        binding.clickAreaAbrirPuzzle.setOnClickListener {
            viewModel.onCofreCerradoClicked()
            binding.editTextCode.text?.clear()
        }
        binding.buttonGemaAzul.setOnClickListener { viewModel.onGemaClicked() }
        binding.btnHintPuzzleClaustro.setOnClickListener { viewModel.onHintClicked() }

        binding.btnShowImageClaustro.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseFullscreenImageClaustro.setOnClickListener { viewModel.onToggleImageClicked() }
        
        binding.btnBackPuzzleClaustro.setOnClickListener { 
            viewModel.onClosePuzzleClicked()
            hideKeyboard()
        }

        binding.btnPuzzleSubmit.setOnClickListener {
            val input = binding.editTextCode.text.toString()
            viewModel.onPuzzleSubmitClicked(input)
            hideKeyboard()
        }
    }

    private fun setupObservers() {
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cajaBackground.setImageResource(resId)
            val isCofreCerrado = (resId == R.drawable.cerradura_claustro)
            if (viewModel.showPuzzle.value == false) {
                binding.clickAreaAbrirPuzzle.visibility = if (isCofreCerrado) View.VISIBLE else View.GONE
            }
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            binding.puzzleText.text = enunciado
        }

        viewModel.showPuzzle.observe(viewLifecycleOwner) { show ->
            binding.cardViewPuzzle.visibility = if (show) View.VISIBLE else View.GONE
            binding.buttonBackToClaustro.visibility = if (show) View.GONE else View.VISIBLE
            binding.btnBackPuzzleClaustro.visibility = if (show) View.VISIBLE else View.GONE
            updateHelperButtonsVisibility()
            if (show) {
                binding.clickAreaAbrirPuzzle.visibility = View.GONE
            } else {
                val isCofreCerrado = viewModel.backgroundImage.value == R.drawable.cerradura_claustro
                if (isCofreCerrado) {
                    binding.clickAreaAbrirPuzzle.visibility = View.VISIBLE
                }
            }
        }

        viewModel.isHintAvailable.observe(viewLifecycleOwner) { updateHelperButtonsVisibility() }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            updateHelperButtonsVisibility()
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.fullscreenImageClaustro)
            }
        }

        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.fullscreenImageContainerClaustro.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.hideInteractButton.observe(viewLifecycleOwner) { hide ->
            binding.buttonInteractuarTierra.visibility = if (hide) View.GONE else View.VISIBLE
        }

        viewModel.isGemaVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaAzul.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonGemaAzul.isEnabled = isVisible
        }

        viewModel.soundEvent.observe(viewLifecycleOwner) { sound ->
            sound?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }
    }

    private fun updateHelperButtonsVisibility() {
        val puzzleVisible = viewModel.showPuzzle.value == true
        val hintAvailable = viewModel.isHintAvailable.value == true
        val imageAvailable = !viewModel.problemImageUrl.value.isNullOrEmpty()

        binding.btnHintPuzzleClaustro.visibility = if (puzzleVisible && hintAvailable) View.VISIBLE else View.GONE
        binding.btnShowImageClaustro.visibility = if (puzzleVisible && imageAvailable) View.VISIBLE else View.GONE
        
        if (imageAvailable && puzzleVisible) {
            val params = binding.btnShowImageClaustro.layoutParams as ConstraintLayout.LayoutParams
            if (hintAvailable) {
                params.topToBottom = R.id.btn_hint_puzzle_claustro
                params.topToTop = ConstraintLayout.LayoutParams.UNSET
                params.topMargin = (8 * resources.displayMetrics.density).toInt()
            } else {
                params.topToBottom = ConstraintLayout.LayoutParams.UNSET
                params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                params.topMargin = (16 * resources.displayMetrics.density).toInt()
            }
            binding.btnShowImageClaustro.layoutParams = params
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
