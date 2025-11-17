package uva.smov.huelgates.ui.sotano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R // Asegúrate de que R esté importado
import uva.smov.huelgates.databinding.FragmentCofreSotanoBinding

class CofreSotanoFragment : Fragment() {

    private var _binding: FragmentCofreSotanoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCofreSotanoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configura el botón para volver a la vista del sótano.
        binding.buttonBackToSotano.setOnClickListener {
            locationViewModel.updateLocation("SOTANO")
            findNavController().popBackStack()
        }

        // ★★★ LÓGICA ACTUALIZADA PARA NAVEGAR AL PUZLE DEL COFRE ★★★
        binding.cofreBackground.setOnClickListener {
            // Actualiza la ubicación
            locationViewModel.updateLocation("PUZLE COFRE")
            // Navega al fragmento del puzle
            findNavController().navigate(R.id.action_cofreSotanoFragment_to_cofrePuzzleFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
