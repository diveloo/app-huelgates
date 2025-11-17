package uva.smov.huelgates.ui.sotano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.databinding.FragmentCofrePuzzleBinding

class CofrePuzzleFragment : Fragment() {

    private var _binding: FragmentCofrePuzzleBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCofrePuzzleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configura el botón para volver a la vista del cofre.
        binding.buttonBackToCofre.setOnClickListener {
            locationViewModel.updateLocation("COFRE SOTANO")
            findNavController().popBackStack()
        }

        // Aquí puedes añadir la lógica para introducir el código
        binding.codeInput.setOnClickListener {
            // TODO: Implementar un teclado numérico personalizado.
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
