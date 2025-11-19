package uva.smov.huelgates.ui.capitular.armario

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArmarioSalaCapitularDerBinding
import uva.smov.huelgates.ui.SoundManager

class ArmarioDerechoFragment : Fragment() {

    private var _binding: FragmentArmarioSalaCapitularDerBinding? = null
    private val binding get() = _binding!!

    // Variable de estado local
    // NOTA: Si sales de la pantalla y vuelves, las cadenas reaparecerán.
    // Para evitarlo, deberías guardar esto en un ViewModel o SharedPreferences.
    private var tieneCadenas = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioSalaCapitularDerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configuración inicial de la imagen
        if (tieneCadenas) {
            binding.armarioDerBackground.setImageResource(R.drawable.sala_capitular_cadenas)
        } else {
            binding.armarioDerBackground.setImageResource(R.drawable.sala_capitular_armario) // O la imagen normal
        }

        // Lógica del botón central
        binding.actionAreaArmarioDer.setOnClickListener {

            if (tieneCadenas) {
                // PASO 1: Quitar las cadenas
                tieneCadenas = false

                SoundManager.playSound(requireContext(), R.raw.cadenas)
                // Cambiar imagen
                binding.armarioDerBackground.setImageResource(R.drawable.sala_capitular_armario)

                // Feedback al usuario
                Toast.makeText(context, "Has quitado las cadenas", Toast.LENGTH_SHORT).show()
                // Opcional: SoundManager.playSound(requireContext(), R.raw.sonido_cadenas)

            } else {
                // PASO 2: Abrir el armario (Navegar al fragmento abierto)
                findNavController().navigate(R.id.action_armarioDerechoCerrado_to_abierto)
            }
        }

        // Botón Volver
        binding.buttonBackToCapitular.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
