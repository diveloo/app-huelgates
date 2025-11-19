package uva.smov.huelgates.ui.capitular

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSillaBinding
import uva.smov.huelgates.ui.SoundManager

class SillaFragment : Fragment() {

    private var _binding: FragmentSillaBinding? = null
    private val binding get() = _binding!!

    // Variable para controlar si ya tenemos la llave (false = está en la silla)
    private var llaveRecogida = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSillaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configuración inicial: Si entramos y la llave ya fue recogida antes, mostramos la silla vacía
        if (llaveRecogida) {
            binding.sillaBackground.setImageResource(R.drawable.sala_capitular_silla_vacia)
            binding.buttonCogerLlave.visibility = View.GONE // Desactivamos el botón de la llave
        } else {
            binding.sillaBackground.setImageResource(R.drawable.sala_capitular_silla_llave)
            binding.buttonCogerLlave.visibility = View.VISIBLE
        }

        // 1. Botón para coger la llave
        binding.buttonCogerLlave.setOnClickListener {
            recogerLlave()
        }

        // 2. Botón Volver
        binding.buttonBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun recogerLlave() {
        // Actualizamos el estado
        llaveRecogida = true

        // Cambiamos la imagen de fondo
        binding.sillaBackground.setImageResource(R.drawable.sala_capitular_silla_vacia)

        // Ocultamos el botón para que no se pueda clicar más
        binding.buttonCogerLlave.visibility = View.GONE

        SoundManager.playSound(requireContext(), R.raw.item_pickup)
        // Feedback al usuario
        Toast.makeText(context, "Has recogido una LLAVE ANTIGUA", Toast.LENGTH_SHORT).show()

        // AQUÍ PUEDES AÑADIR LA LÓGICA DE INVENTARIO (si tienes una clase InventoryManager)
        // Ejemplo: InventoryManager.addItem("llave_antigua")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
