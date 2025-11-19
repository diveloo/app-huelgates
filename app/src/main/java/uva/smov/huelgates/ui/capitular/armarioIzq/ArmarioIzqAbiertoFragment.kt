package uva.smov.huelgates.ui.capitular.armarioIzq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentArmarioIzqAbiertoBinding

class ArmarioIzqAbiertoFragment : Fragment() {

    private var _binding: FragmentArmarioIzqAbiertoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioIzqAbiertoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Botón Volver
        binding.buttonBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // 2. Interacción con el COFRE
        binding.buttonClickCofre.setOnClickListener {
            // AQUÍ IRÁ LA LÓGICA DEL COFRE
            // Por ahora mostramos un mensaje
            Toast.makeText(context, "El cofre está cerrado con candado", Toast.LENGTH_SHORT).show()

            // Futuro: Navegar al detalle del candado o abrirlo si tienes llave
            // findNavController().navigate(R.id.action_armarioIzqAbierto_to_puzzleCandado)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
