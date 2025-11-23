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

        // Usamos los IDs correctos del XML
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
        // ViewBinding convierte snake_case (edittext_usuario) a camelCase (edittextUsuario)
        val usuarioUnico = binding.edittextUsuario.text.toString().trim()
        val contrasena = binding.edittextPassword.text.toString().trim()

        if (usuarioUnico.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val email = convertirUsuarioAEmail(usuarioUnico)

        auth.signInWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener(requireActivity()) { task ->
                // Añadimos esta comprobación para evitar el crash
                if (!isAdded) return@addOnCompleteListener

                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Inicio de sesión exitoso.", Toast.LENGTH_SHORT).show()
                    // Navegar a la pantalla de Sesiones
                    findNavController().navigate(R.id.action_login_to_sesiones)
                } else {
                    Log.e("InicioSesion", "Error en el inicio de sesión", task.exception)
                    Toast.makeText(requireContext(), "Fallo en el inicio de sesión: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
