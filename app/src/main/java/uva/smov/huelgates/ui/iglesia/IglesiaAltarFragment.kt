package uva.smov.huelgates.ui.iglesia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentIglesiaAltarBinding
import uva.smov.huelgates.ui.SoundManager

class IglesiaAltarFragment : Fragment() {

    private var _binding: FragmentIglesiaAltarBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIglesiaAltarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón para volver a la vista principal de la iglesia
        binding.buttonBackToIglesia.setOnClickListener {
            // Actualiza la ubicación de vuelta a la IGLESIA
            locationViewModel.updateLocation("IGLESIA")
            // Vuelve al fragmento anterior en la pila de navegación
            findNavController().popBackStack()
        }

        // ★★★ LÓGICA NUEVA PARA NAVEGAR A LOS CANDELABROS ★★★
        binding.clickAreaCopa.setOnClickListener {
            // Actualiza la ubicación a "CANDELABROS"
            locationViewModel.updateLocation("CANDELABROS")
            // Navega al nuevo fragmento
            findNavController().navigate(R.id.action_iglesiaAltarFragment_to_iglesiaCandelabrosFragment)
        }

        // Aquí puedes añadir la lógica para interactuar con las llaves
        // Ejemplo:
        // binding.key1Area.setOnClickListener {
        //     // Lógica para cuando se pulsa la llave 1
        // }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
