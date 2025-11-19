package uva.smov.huelgates.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentRegistroBinding

class RegistroFragment : Fragment() {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón Crear Cuenta
        binding.buttonRegistrarseFinal.setOnClickListener {
            val pass = binding.edittextPasswordReg.text.toString()
            val confirmPass = binding.edittextPasswordConfirm.text.toString()
            val usuario = binding.edittextUsuarioReg.text.toString()

            if (usuario.isEmpty() || pass.isEmpty()) {
                Toast.makeText(context, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            } else if (pass != confirmPass) {
                Toast.makeText(context, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            } else {
                // Aquí iría tu lógica de registro real
                Toast.makeText(context, "Usuario registrado (Simulación)", Toast.LENGTH_SHORT).show()
                // Volver al inicio de sesión o entrar a la app
                findNavController().navigateUp()
            }
        }

        // Botón Atrás
        binding.buttonBackRegistro.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
