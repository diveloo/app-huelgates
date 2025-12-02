package uva.smov.huelgates.ui.salaCapitular.armarioIzq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArmarioSalaCapitularIzqBinding

class ArmarioIzquierdoFragment : Fragment() {

    private var _binding: FragmentArmarioSalaCapitularIzqBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Este Fragment gestiona la vista del armario IZQUIERDO.
        _binding = FragmentArmarioSalaCapitularIzqBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonAbrirArmario.setOnClickListener {
            // Navegar al fragmento que creaste antes (Armario Abierto)
            findNavController().navigate(R.id.action_armarioIzquierdo_to_armarioIzqAbierto)
        }
        // Configurar el botón de volver a la Sala Capitular.
        binding.buttonBackToCapitularFromArmario.setOnClickListener {
            findNavController().popBackStack() // Vuelve a la pantalla anterior (SalaCapitular).
        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}