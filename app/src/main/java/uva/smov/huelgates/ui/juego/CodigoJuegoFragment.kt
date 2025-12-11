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

    private val viewModel: CodigoJuegoViewModel by viewModels()
    private val gameViewModel: GameViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCodigoJuegoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()

        binding.codigoJuegoLayout.setEndIconOnClickListener {
            val codigo = binding.edittextCodigo.text.toString().trim()
            
            if (codigo.isBlank()) {
                binding.codigoJuegoLayout.error = "El código no puede estar vacío"
                Toast.makeText(context, "Por favor, introduce un código", Toast.LENGTH_SHORT).show()
            } else {
                binding.codigoJuegoLayout.error = null
                viewModel.verificarCodigo(codigo)
            }
        }

        binding.buttonBackCodigo.setOnClickListener {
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
                binding.codigoJuegoLayout.error = error // Poner el campo en rojo
                Toast.makeText(context, "Por favor, introduce un código válido", Toast.LENGTH_SHORT).show()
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
