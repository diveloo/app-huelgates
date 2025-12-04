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
import uva.smov.huelgates.R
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
            Toast.makeText(context, R.string.completa_campos.toString(), Toast.LENGTH_SHORT).show()
            return
        }

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null || tiempo <= 0) {
            Toast.makeText(context, R.string.error_positive_time.toString(), Toast.LENGTH_SHORT).show()
            return
        }

        val creatorId = Firebase.auth.currentUser?.uid
        if (creatorId == null) {
            Toast.makeText(context, R.string.error_user_not_authenticated.toString(), Toast.LENGTH_SHORT).show()
            return
        }

        // Comprobar si el código de acceso ya existe
        firestoreRepository.isCodigoAccesoUnique(codigo) { isUnique ->
            if (!isAdded) return@isCodigoAccesoUnique // Evita el crash

            if (isUnique) {
                val templateData = mapOf(
                    R.string.nombre_sesion.toString() to nombre,
                    R.string.tiempo_limite_min.toString() to tiempo,
                    R.string.codigo_acceso.toString() to codigo,
                    R.string.creador_id.toString() to creatorId,
                    R.string.activa_minus.toString() to false,
                    R.string.fecha_creacion.toString() to FieldValue.serverTimestamp() // Timestamp del servidor
                )

                firestoreRepository.createTemplate(templateData) { success, error ->
                    if (!isAdded) return@createTemplate // Evita el crash

                    if (success) {
                        Toast.makeText(context, R.string.session_created.toString(), Toast.LENGTH_SHORT).show()
                        findNavController().navigateUp()
                    } else {
                        Toast.makeText(context, R.string.error_crear_sesion.toString()+"${error?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                Toast.makeText(context, R.string.codigo_acceso_en_uso_1.toString()+ "'$codigo' " + R.string.codigo_acceso_en_uso_2.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
