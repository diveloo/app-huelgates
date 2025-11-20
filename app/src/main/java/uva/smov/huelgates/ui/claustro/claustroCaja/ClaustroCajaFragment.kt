package uva.smov.huelgates.ui.claustro.claustroCaja

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentClaustroCajaBinding
import uva.smov.huelgates.ui.GameViewModel

class ClaustroCajaFragment : Fragment() {

    private var _binding: FragmentClaustroCajaBinding? = null
    private val binding get() = _binding!!

    // 1. GameViewModel Compartido (para saber si tengo pala y persistencia)
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local (con Factory para inyectarle el GameViewModel)
    private val viewModel: ClaustroCajaViewModel by viewModels {
        ClaustroCajaViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClaustroCajaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar estado (comprobar persistencia)
        viewModel.checkInitialState()

        // LISTENERS
        binding.buttonBackToClaustro.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.buttonInteractuarTierra.setOnClickListener {
            viewModel.onInteractClicked()
        }

        // OBSERVERS
        setupObservers()
    }

    private fun setupObservers() {
        // 1. Cambios de Imagen de Fondo
        viewModel.backgroundImage.observe(viewLifecycleOwner) { drawableRes ->
            binding.cajaBackground.setImageResource(drawableRes)
        }

        // 2. Mostrar Puzzle (Zoom)
        viewModel.showPuzzle.observe(viewLifecycleOwner) { show ->
            binding.cardViewPuzzle.visibility = if (show) View.VISIBLE else View.GONE
        }

        // 3. Ocultar botón interactivo (cuando ya estamos en el zoom)
        viewModel.hideInteractButton.observe(viewLifecycleOwner) { hide ->
            if (hide) {
                binding.buttonInteractuarTierra.visibility = View.GONE
            } else {
                binding.buttonInteractuarTierra.visibility = View.VISIBLE
            }
        }

        // 4. Mensajes de error (Falta pala)
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
