package uva.smov.huelgates.ui.pasillo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCajonIzquierdoBinding
import uva.smov.huelgates.ui.SoundManager

// import uva.smov.huelgates.managers.SoundManager // Descomenta si usas sonidos

class CajonIzquierdoFragment : Fragment() {

    private var _binding: FragmentCajonIzquierdoBinding? = null
    private val binding get() = _binding!!

    // Definimos los estados del cajón
    private var estadoCajon = 0 // 0: Cerrado, 1: Abierto con partitura, 2: Vacío

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCajonIzquierdoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {        super.onViewCreated(view, savedInstanceState)

        // Listener para volver atrás
        binding.buttonBackToPasilloIzq.setOnClickListener {
            findNavController().popBackStack()
        }

        // 1. Listener para ABRIR el cajón (Solo funciona si está cerrado)
        binding.buttonAbrirCajon.setOnClickListener {
            if (estadoCajon == 0) {
                // Cambiar imagen
                binding.cajonIzqBackgroundImage.setImageResource(R.drawable.cajon_pasillo_abierto_partitura)

                // Opcional: Sonido
                // SoundManager.playSound(requireContext(), R.raw.sonido_cajon_abrir)

                // ✅ Desactivamos el botón grande del cajón para que no moleste
                binding.buttonAbrirCajon.isEnabled = false

                // ✅ Activamos el botón pequeño de la partitura
                binding.buttonCogerPartitura.visibility = View.VISIBLE

                estadoCajon = 1
            }
        }

        // 2. Listener para COGER LA PARTITURA (Solo visible en estado 1)
        binding.buttonCogerPartitura.setOnClickListener {
            if (estadoCajon == 1) {
                // Cambiar imagen a vacío
                binding.cajonIzqBackgroundImage.setImageResource(R.drawable.cajon_pasillo_vacio)

                // Sonido y lógica de inventario
                SoundManager.playSound(requireContext(), R.raw.item_pickup)
                // InventoryManager.addItem("partitura")

                // ✅ Ocultamos el botón de la partitura porque ya la cogiste
                binding.buttonCogerPartitura.visibility = View.GONE

                estadoCajon = 2
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
