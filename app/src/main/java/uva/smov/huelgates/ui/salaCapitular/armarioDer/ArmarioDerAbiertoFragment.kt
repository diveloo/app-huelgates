package uva.smov.huelgates.ui.salaCapitular.armarioDer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArmarioSalaCapitularAbiertoBinding
import uva.smov.huelgates.ui.SoundManager // <-- Importamos nuestro SoundManager

class ArmarioDerAbiertoFragment : Fragment() {

    private var _binding: FragmentArmarioSalaCapitularAbiertoBinding? = null
    private val binding get() = _binding!!

    // Ya no necesitamos la variable mediaPlayer aquí

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioSalaCapitularAbiertoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lógica para recoger la gema
        binding.clickableGema.setOnClickListener {
            // 1. Ocultar el área clicable de la gema para que no se pueda volver a pulsar
            it.visibility = View.GONE

            // 2. Cambiar la imagen de fondo a la que no tiene gema
            binding.armarioBackgroundImage.setImageResource(R.drawable.sala_capitular_armario_sin_gema)

            // 3. Reproducir el sonido de recoger objeto usando el SoundManager
            SoundManager.playSound(requireContext(), R.raw.item_pickup)

            // TODO: Aquí deberías añadir la lógica para agregar la gema al inventario del jugador.
        }

        // Botón para volver
        binding.buttonBackToCapitularFromAbierto.setOnClickListener {
            findNavController().popBackStack() // Vuelve a la pantalla anterior (Armario Cerrado)
        }
    }

    // La función playSound() ya no es necesaria aquí

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        // Ya no es necesario liberar el mediaPlayer aquí, SoundManager lo gestiona.
        // Si quisieras ser extra seguro, podrías llamar a SoundManager.release()
        // en el onDestroy de tu actividad principal.
    }
}
