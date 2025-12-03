package uva.smov.huelgates.ui.juego

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCodigoJuegoBinding
import uva.smov.huelgates.ui.GameViewModel

class CodigoJuegoFragment : Fragment() {

    private var _binding: FragmentCodigoJuegoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CodigoJuegoViewModel by viewModels {
        CodigoJuegoViewModelFactory(requireActivity().application)
    }
    private val gameViewModel: GameViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflamos el layout usando ViewBinding
        _binding = FragmentCodigoJuegoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()

        // Lógica del icono de la flecha
        binding.codigoJuegoLayout.setEndIconOnClickListener {
            val codigo = binding.edittextCodigo.text.toString().trim()
            viewModel.verificarCodigo(codigo)
        }

        // Lógica del botón "Atrás" (Flecha)
        binding.buttonBackCodigo.setOnClickListener {
            // Vuelve a la pantalla anterior (Home)
            findNavController().navigateUp()
        }
    }

    private fun setupObservers() {
        viewModel.navigateToNarrativa.observe(viewLifecycleOwner) { templateId ->
            if (templateId != null) {
                gameViewModel.setTemplateId(templateId)
                findNavController().navigate(R.id.action_codigoJuego_to_nav_narrativa)
                viewModel.onNavigationDone()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                viewModel.onErrorShown()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.codigoJuegoLayout.isEnabled = !isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
