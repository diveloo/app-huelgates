package uva.smov.huelgates.ui.capitular.armario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArmarioSalaCapitularDerBinding

// Este es el nuevo Fragment para la vista del armario DERECHO CERRADO
class ArmarioDerechoFragment : Fragment() {

    private var _binding: FragmentArmarioSalaCapitularDerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioSalaCapitularDerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Al pulsar en el área de las puertas, navegar a la vista del armario ABIERTO
        binding.clickableAreaPuertas.setOnClickListener {
            // ▼▼▼ LÍNEA CORREGIDA ▼▼▼
            // Usamos el ID correcto definido en el nav graph.
            findNavController().navigate(R.id.action_armarioDerechoCerrado_to_abierto)
        }

        // Botón para volver a la Sala Capitular
        binding.buttonBackToCapitularFromArmario.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
