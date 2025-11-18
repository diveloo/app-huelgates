package uva.smov.huelgates.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentInicioSesionBinding

class InicioSesionFragment : Fragment() {

    private var _binding: FragmentInicioSesionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioSesionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonIniciarSesion.setOnClickListener {
            // Simulamos login correcto y vamos a sesiones
            findNavController().navigate(R.id.action_login_to_sesiones)
        }

        binding.textRegistrarse.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_registro)
        }
        // Botón ATRÁS
        binding.buttonBackLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
