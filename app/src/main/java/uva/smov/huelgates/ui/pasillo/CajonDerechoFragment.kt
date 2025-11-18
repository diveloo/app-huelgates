package uva.smov.huelgates.ui.pasillo.cajon // Ajusta el nombre del paquete si es necesario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentCajonDerechoBinding // Importa el nuevo ViewBinding

class CajonDerechoFragment : Fragment() {

    private var _binding: FragmentCajonDerechoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCajonDerechoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configura el listener para el botón de volver
        binding.buttonBackToPasillo.setOnClickListener {
            // Utiliza popBackStack() para volver al fragmento anterior (PasilloFragment)
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
