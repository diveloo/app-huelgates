package uva.smov.huelgates.ui.claustro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.databinding.FragmentClaustroCajaBinding

class ClaustroCajaFragment : Fragment() {

    private var _binding: FragmentClaustroCajaBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClaustroCajaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configura el botón para volver a la vista del claustro.
        binding.buttonBackToClaustro.setOnClickListener {
            // Actualiza la ubicación de vuelta a "CLAUSTRO".
            locationViewModel.updateLocation("CLAUSTRO")
            // Navega hacia atrás.
            findNavController().popBackStack()
        }

        // Aquí puedes añadir más lógica si la caja es interactiva.
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
