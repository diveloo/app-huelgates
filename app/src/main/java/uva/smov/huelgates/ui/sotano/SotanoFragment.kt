package uva.smov.huelgates.ui.sotano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSotanoBinding
import uva.smov.huelgates.ui.SoundManager


class SotanoFragment : Fragment() {

    private var _binding: FragmentSotanoBinding? = null
    private val binding get() = _binding!!

    // Estado de la luz
    private var isLightOn = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSotanoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Estado inicial: Luz apagada, Cofre desactivado
        binding.clickAreaCofre.isEnabled = false
        binding.clickAreaCofre.isClickable = false

        // 1. Listener del Interruptor
        binding.clickAreaInterruptor.setOnClickListener {
            if (!isLightOn) {
                // Encender luz
                binding.sotanoBackgroundImage.setImageResource(R.drawable.sotano)

                SoundManager.playSound(requireContext(), R.raw.interruptor)

                // Activar el cofre
                binding.clickAreaCofre.isEnabled = true
                binding.clickAreaCofre.isClickable = true

                // Actualizar estado
                isLightOn = true

                // Opcional: Desactivar el interruptor si ya no se va a apagar
                binding.clickAreaInterruptor.isEnabled = false
            }
        }

        // 2. Listener del Cofre (Solo funcionará si isEnabled es true)
        binding.clickAreaCofre.setOnClickListener {
            // Navegar al detalle del cofre o lo que tengas planeado
            findNavController().navigate(R.id.action_sotanoFragment_to_cofreSotanoFragment)
        }

        // 3. Listener Volver
        binding.buttonBackToPasilloFromSotano.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
