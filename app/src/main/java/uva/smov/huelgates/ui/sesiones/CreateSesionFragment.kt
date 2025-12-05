package uva.smov.huelgates.ui.sesiones

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.databinding.FragmentCreateSesionBinding

class CreateSesionFragment : Fragment() {

    private var _binding: FragmentCreateSesionBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateSesionBinding.inflate(inflater, container, false)
        firestoreRepository = FirestoreRepository()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCreateSesionConfirm.setOnClickListener {
            saveNewSesion()
        }

        binding.btnBackCreateSesion.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun saveNewSesion() {
        val nombre = binding.editTextNombreSesionCreate.text.toString().trim()
        val tiempoStr = binding.editTextTiempoCreate.text.toString().trim()
        val codigo = binding.editTextCodigoCreate.text.toString().trim()

        if (nombre.isEmpty() || tiempoStr.isEmpty() || codigo.isEmpty()) {
            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null || tiempo <= 0) {
            Toast.makeText(context, "El tiempo debe ser un número positivo", Toast.LENGTH_SHORT).show()
            return
        }

        val creatorId = Firebase.auth.currentUser?.uid
        if (creatorId == null) {
            Toast.makeText(context, "Error: Usuario no autenticado.", Toast.LENGTH_SHORT).show()
            return
        }

        // Comprobar si el código de acceso ya existe
        firestoreRepository.isCodigoAccesoUnique(codigo) { isUnique ->
            if (!isAdded) return@isCodigoAccesoUnique // Evita el crash

            if (isUnique) {
                val templateData = mapOf(
                    "nombreSesion" to nombre,
                    "tiempoLimiteMin" to tiempo,
                    "codigoAcceso" to codigo,
                    "creadorId" to creatorId,
                    "activa" to false,
                    "fechaCreacion" to FieldValue.serverTimestamp() // Timestamp del servidor
                )

                firestoreRepository.createTemplate(templateData) { success, error ->
                    if (!isAdded) return@createTemplate // Evita el crash

                    if (success) {
                        Toast.makeText(context, "Sesión creada con éxito", Toast.LENGTH_SHORT).show()
                        findNavController().navigateUp()
                    } else {
                        Toast.makeText(context, "Error al crear la sesión: ${error?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                Toast.makeText(context, "El código de acceso '$codigo' ya está en uso. Por favor, elige otro.", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
