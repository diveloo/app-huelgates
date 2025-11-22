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
        // Volver
        binding.buttonBackToClaustro.setOnClickListener { findNavController().popBackStack() }
        // Tierra
        binding.buttonInteractuarTierra.setOnClickListener { viewModel.onInteractClicked() }
        // Abrir Puzzle (Click en cofre)
        binding.clickAreaAbrirPuzzle.setOnClickListener {
            viewModel.onCofreCerradoClicked()
            // Opcional: Limpiar el EditText al abrir
            binding.editTextCode.text?.clear()
        }
        // Gema
        binding.buttonGemaAzul.setOnClickListener { viewModel.onGemaClicked() }

        // --- PUZZLE (Ahora usando EditText) ---

        // Botón ABRIR
        binding.btnPuzzleSubmit.setOnClickListener {
            val input = binding.editTextCode.text.toString()
            viewModel.onPuzzleSubmitClicked(input)
            hideKeyboard()
        }

        // Botón CANCELAR
        binding.btnPuzzleCancel.setOnClickListener {
            viewModel.onPuzzleCancelClicked()
            hideKeyboard()
        }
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
            // Asignamos el texto descargado al TextView
            binding.puzzleText.text = enunciado
        }

        // 2. Visibilidad del CardView del Puzzle
        viewModel.showPuzzle.observe(viewLifecycleOwner) { show ->
            binding.cardViewPuzzle.visibility = if (show) View.VISIBLE else View.GONE
            binding.buttonBackToClaustro.visibility = if (show) View.GONE else View.VISIBLE

            if (show) {
                // Si se muestra el puzle, ocultamos el área de clic para que no moleste
                binding.clickAreaAbrirPuzzle.visibility = View.GONE
            } else {
                // AL CANCELAR: Comprobamos si el cofre sigue cerrado para volver a mostrar el área de clic
                val isCofreCerrado = viewModel.backgroundImage.value == R.drawable.cerradura_claustro
                if (isCofreCerrado) {
                    binding.clickAreaAbrirPuzzle.visibility = View.VISIBLE
                }
            }
        }

        // Resto de observers (Botón Tierra, Gema, Sonido, Mensaje) igual que antes...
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

    // Utilidad para ocultar el teclado al dar a Aceptar o Cancelar
    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
