package uva.smov.huelgates.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.databinding.FragmentRegistroBinding

class RegistroFragment : Fragment() {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var firestoreRepository: FirestoreRepository

    private companion object {
        const val DOMINIO_HUELLGATES = "@huelgates.com"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistroBinding.inflate(inflater, container, false)
        auth = Firebase.auth
        firestoreRepository = FirestoreRepository()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonRegistrarseFinal.setOnClickListener {
            registrarUsuario()
        }

        binding.buttonBackRegistro.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun convertirUsuarioAEmail(usuarioUnico: String): String {
        return "$usuarioUnico$DOMINIO_HUELLGATES"
    }

    private fun registrarUsuario() {
        binding.usuarioLayoutReg.error = null
        binding.passwordLayoutReg.error = null
        binding.passwordConfirmLayoutReg.error = null

        var hayErrores = false

        val usuarioUnico = binding.edittextUsuarioReg.text.toString().trim()
        val contrasena = binding.edittextPasswordReg.text.toString().trim()
        val confirmarContrasena = binding.edittextPasswordConfirm.text.toString().trim()

        if (usuarioUnico.isBlank()) {
            binding.usuarioLayoutReg.error = "El nombre de usuario es obligatorio"
            hayErrores = true
        }

        if (contrasena.isBlank()) {
            binding.passwordLayoutReg.error = "La contraseña es obligatoria"
            hayErrores = true
        }

        if (confirmarContrasena.isBlank()) {
            binding.passwordConfirmLayoutReg.error = "Confirma la contraseña"
            hayErrores = true
        }

        if (!hayErrores && contrasena != confirmarContrasena) {
            binding.passwordConfirmLayoutReg.error = "Las contraseñas no coinciden"
            hayErrores = true
        }

        if (hayErrores) {
            Toast.makeText(context, "Por favor, revisa los campos marcados", Toast.LENGTH_SHORT).show()
            return
        }

        if (contrasena.length < 6) {
            Toast.makeText(requireContext(), "La contraseña debe tener al menos 6 caracteres.", Toast.LENGTH_SHORT).show()
            return
        }

        val email = convertirUsuarioAEmail(usuarioUnico)

        auth.createUserWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    val userId = firebaseUser?.uid

                    if (userId != null) {
                        firestoreRepository.createUser(userId, usuarioUnico,
                            onSuccess = {
                                Toast.makeText(requireContext(), "Registro exitoso. Ahora puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                                findNavController().navigateUp()
                            },
                            onFailure = { e ->
                                Toast.makeText(requireContext(), "Error al guardar usuario: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                } else {
                    Toast.makeText(requireContext(), "Fallo en el registro: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
