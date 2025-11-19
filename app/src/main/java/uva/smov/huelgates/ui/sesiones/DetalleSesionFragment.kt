package uva.smov.huelgates.ui.sesiones

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentDetalleSesionBinding

class DetalleSesionFragment : Fragment() {

    private var _binding: FragmentDetalleSesionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleSesionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Recuperar argumentos si los pasas (ej. nombre de sesión)
        // val nombreSesion = arguments?.getString("nombreSesion")
        // binding.textTituloDetalle.text = nombreSesion

        // Lógica de botones
        binding.btnBackDetalle.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnGuardarSesion.setOnClickListener {
            Toast.makeText(context, "Sesión Guardada", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }

        binding.btnBorrarSesion.setOnClickListener {
            Toast.makeText(context, "Sesión Borrada", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }

        // Navegación entre problemas (Simulada)
        binding.btnNextProblem.setOnClickListener {
            Toast.makeText(context, "Siguiente problema ->", Toast.LENGTH_SHORT).show()
        }

        binding.btnPrevProblem.setOnClickListener {
            Toast.makeText(context, "<- Anterior problema", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
