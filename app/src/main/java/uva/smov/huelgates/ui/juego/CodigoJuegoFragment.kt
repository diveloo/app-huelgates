package uva.smov.huelgates.ui.juego

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCodigoJuegoBinding

class CodigoJuegoFragment : Fragment() {

    private var _binding: FragmentCodigoJuegoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflamos el layout usando ViewBinding
        _binding = FragmentCodigoJuegoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lógica del botón "Comenzar"
        binding.buttonComenzarCodigo.setOnClickListener {
            // Aquí podrías añadir lógica para validar si el EditText no está vacío
            // val codigo = binding.edittextCodigo.text.toString()

            // Navegar a la siguiente pantalla (Narrativa)
            findNavController().navigate(R.id.action_codigoJuego_to_nav_narrativa)
        }

        // Lógica del botón "Atrás" (Flecha)
        binding.buttonBackCodigo.setOnClickListener {
            // Vuelve a la pantalla anterior (Home)
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
