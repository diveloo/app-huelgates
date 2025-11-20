package uva.smov.huelgates.ui.salaPiano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCajonPianoBinding
import uva.smov.huelgates.ui.SoundManager

class CajonPianoFragment : Fragment() {

    private var _binding: FragmentCajonPianoBinding? = null
    private val binding get() = _binding!!

    // Estado del cajón:
    // 0: Cerrado
    // 1: Abierto con linterna
    // 2: Abierto vacío
    private var estadoCajon = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCajonPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón Volver
        binding.buttonBackToSalaPiano.setOnClickListener {
            findNavController().popBackStack()
        }

        // 1. Listener para ABRIR LA PUERTA (Estado 0 -> 1)
        binding.buttonAbrirPuerta.setOnClickListener {
            if (estadoCajon == 0) {
                // Cambiamos imagen a linterna visible
                binding.cajonPianoBackground.setImageResource(R.drawable.cajon_piano_linterna)

                // SoundManager.playSound(requireContext(), R.raw.sonido_puerta)

                // Desactivamos el botón de la puerta para evitar conflictos
                binding.buttonAbrirPuerta.isEnabled = false

                // Activamos el botón de la linterna
                binding.buttonCogerLinterna.visibility = View.VISIBLE

                estadoCajon = 1
            }
        }

        // 2. Listener para COGER LA LINTERNA (Estado 1 -> 2)
        binding.buttonCogerLinterna.setOnClickListener {
            if (estadoCajon == 1) {
                // Cambiamos imagen a cajón vacío
                // Asegúrate de tener esta imagen o usa el nombre correcto
                binding.cajonPianoBackground.setImageResource(R.drawable.cajon_piano_vacio)

                SoundManager.playSound(requireContext(), R.raw.item_pickup)

                // AQUÍ AÑADIRÍAS LA LINTERNA AL INVENTARIO
                // InventoryManager.addItem("linterna")

                // Ocultamos el botón porque ya la has cogido
                binding.buttonCogerLinterna.visibility = View.GONE

                estadoCajon = 2
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
