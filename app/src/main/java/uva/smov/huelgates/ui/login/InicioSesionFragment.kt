package uva.smov.huelgates.ui.login

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentInicioSesionBinding

class InicioSesionFragment : Fragment() {

    private var _binding: FragmentInicioSesionBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth

    private companion object {
        const val DOMINIO_HUELLGATES = "@huelgates.com"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioSesionBinding.inflate(inflater, container, false)
        auth = Firebase.auth
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonIniciarSesion.setOnClickListener {
            iniciarSesion()
        }

        binding.textRegistrarse.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_registro)
        }

        binding.buttonBackLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun convertirUsuarioAEmail(usuarioUnico: String): String {
        return "$usuarioUnico$DOMINIO_HUELLGATES"
    }

    private fun iniciarSesion() {
        binding.usuarioLayout.error = null
        binding.passwordLayout.error = null

        var hayErrores = false

        val usuarioUnico = binding.edittextUsuario.text.toString().trim()
        val contrasena = binding.edittextPassword.text.toString().trim()

        if (usuarioUnico.isBlank()) {
            binding.usuarioLayout.error = "El nombre de usuario es obligatorio"
            hayErrores = true
        }

        if (contrasena.isBlank()) {
            binding.passwordLayout.error = "La contraseña es obligatoria"
            hayErrores = true
        }

        if (hayErrores) {
            Toast.makeText(context, "Por favor, revisa los campos marcados", Toast.LENGTH_SHORT).show()
            return
        }

        val email = convertirUsuarioAEmail(usuarioUnico)

        auth.signInWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener(requireActivity()) { task ->
                if (!isAdded) return@addOnCompleteListener

                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Inicio de sesión exitoso.", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_login_to_sesiones)
                } else {
                    Log.e("InicioSesion", "Error en el inicio de sesión", task.exception)
                    Toast.makeText(requireContext(), "Fallo en el inicio de sesión: credenciales inválidas", Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
