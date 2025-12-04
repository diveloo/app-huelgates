package uva.smov.huelgates.ui.claustro.claustroCaja

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentClaustroCajaBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager
import uva.smov.huelgates.ui.claustro.claustroCaja.ClaustroCajaViewModel
import uva.smov.huelgates.ui.claustro.claustroCaja.ClaustroCajaViewModelFactory

class ClaustroCajaFragment : Fragment() {

    private var _binding: FragmentClaustroCajaBinding? = null
    private val binding get() = _binding!!

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: ClaustroCajaViewModel by viewModels {
        ClaustroCajaViewModelFactory(requireActivity().application, sharedGameViewModel)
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
        // Volver
        binding.buttonBackToClaustro.setOnClickListener { findNavController().popBackStack() }
        // Tierra
        binding.buttonInteractuarTierra.setOnClickListener { viewModel.onInteractClicked() }
        // Abrir Puzzle (Click en cofre)
        binding.clickAreaAbrirPuzzle.setOnClickListener {
            viewModel.onCofreCerradoClicked()
            binding.editTextCode.text?.clear()
        }
        // Gema
        binding.buttonGemaAzul.setOnClickListener { viewModel.onGemaClicked() }

        // Botón Pista
        binding.btnHintPuzzleClaustro.setOnClickListener { viewModel.onHintClicked() }

        // ★ NUEVO: Listeners para la imagen superpuesta
        binding.btnShowImageClaustro.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseImageOverlayClaustro.setOnClickListener { viewModel.onToggleImageClicked() }
        
        // NUEVO: Listener para volver del puzzle (flecha)
        binding.btnBackPuzzleClaustro.setOnClickListener { 
            viewModel.onClosePuzzleClicked()
            hideKeyboard()
        }

        // --- PUZZLE (Ahora usando EditText) ---

        // Botón ABRIR
        binding.btnPuzzleSubmit.setOnClickListener {
            val input = binding.editTextCode.text.toString()
            viewModel.onPuzzleSubmitClicked(input)
            hideKeyboard()
        }

        // Botón CANCELAR (Eliminado del layout pero se mantiene la lógica si se necesitara)
        // binding.btnPuzzleCancel.setOnClickListener { ... } 
    }

    private fun setupObservers() {
        // 1. Fondo y Área Click Puzzle
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cajaBackground.setImageResource(resId)

            val isCofreCerrado = (resId == R.drawable.cerradura_claustro)
            val isPuzzleShowing = viewModel.showPuzzle.value == true
            binding.clickAreaAbrirPuzzle.visibility =
                if (isCofreCerrado && !isPuzzleShowing) View.VISIBLE else View.GONE
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            binding.puzzleText.text = enunciado
        }

        // 2. Visibilidad del CardView del Puzzle
        viewModel.showPuzzle.observe(viewLifecycleOwner) { show ->
            binding.cardViewPuzzle.visibility = if (show) View.VISIBLE else View.GONE
            binding.buttonBackToClaustro.visibility = if (show) View.GONE else View.VISIBLE
            binding.btnBackPuzzleClaustro.visibility = if (show) View.VISIBLE else View.GONE

            if (show) {
                binding.clickAreaAbrirPuzzle.visibility = View.GONE
            } else {
                val isCofreCerrado = viewModel.backgroundImage.value == R.drawable.cerradura_claustro
                if (isCofreCerrado) {
                    binding.clickAreaAbrirPuzzle.visibility = View.VISIBLE
                }
            }
        }

        viewModel.isHintAvailable.observe(viewLifecycleOwner) { isAvailable ->
            binding.btnHintPuzzleClaustro.visibility = if (isAvailable) View.VISIBLE else View.GONE
        }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            if (!imageUrl.isNullOrEmpty()) {
                binding.btnShowImageClaustro.visibility = View.VISIBLE
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.imagenAdjuntaProblemaClaustro)
            } else {
                binding.btnShowImageClaustro.visibility = View.GONE
                binding.imagenAdjuntaProblemaClaustro.visibility = View.GONE
            }
        }

        // ★ NUEVO: Observer para la visibilidad de la imagen Overlay
        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            val hasImage = !viewModel.problemImageUrl.value.isNullOrEmpty()
            if (isVisible && hasImage) {
                binding.imagenAdjuntaProblemaClaustro.visibility = View.VISIBLE
                binding.btnCloseImageOverlayClaustro.visibility = View.VISIBLE
            } else {
                binding.imagenAdjuntaProblemaClaustro.visibility = View.GONE
                binding.btnCloseImageOverlayClaustro.visibility = View.GONE
            }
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
                // Check if the message is an Integer (Resource ID) or a String
                val messageText = if (it is Int) {
                    getString(it)
                } else {
                    it.toString()
                }
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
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