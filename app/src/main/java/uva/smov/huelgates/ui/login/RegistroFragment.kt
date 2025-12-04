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
import uva.smov.huelgates.R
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

        // Usamos los IDs correctos del XML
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
        // ViewBinding convierte snake_case a camelCase
        val usuarioUnico = binding.edittextUsuarioReg.text.toString().trim()
        val contrasena = binding.edittextPasswordReg.text.toString().trim()
        val confirmarContrasena = binding.edittextPasswordConfirm.text.toString().trim()

        if (usuarioUnico.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(requireContext(), R.string.completa_campos, Toast.LENGTH_SHORT).show()
            return
        }

        if (contrasena != confirmarContrasena) {
            Toast.makeText(requireContext(), R.string.contrasenas_no_coinciden, Toast.LENGTH_SHORT).show()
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
                                Toast.makeText(requireContext(), R.string.registro_exitoso, Toast.LENGTH_LONG).show()
                                // Volver a la pantalla de inicio de sesión
                                findNavController().navigateUp()
                            },
                            onFailure = { e ->
                                Toast.makeText(requireContext(), getString(R.string.error_guardar_usuario, e.message), Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                } else {
                    Toast.makeText(requireContext(), getString(R.string.fallo_registro, task.exception?.message), Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
