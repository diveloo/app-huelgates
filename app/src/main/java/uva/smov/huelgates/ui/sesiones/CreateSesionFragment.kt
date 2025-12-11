package uva.smov.huelgates.ui.sesiones

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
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

        setupErrorHandling()

        binding.btnCreateSesionConfirm.setOnClickListener {
            saveNewSesion()
        }

        binding.btnBackCreateSesion.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupErrorHandling() {
        binding.editTextNombreSesionCreate.doOnTextChanged { _, _, _, _ ->
            binding.inputLayoutNombreSesionCreate.error = null
        }
        binding.editTextTiempoCreate.doOnTextChanged { _, _, _, _ ->
            binding.inputLayoutTiempoCreate.error = null
        }
        binding.editTextCodigoCreate.doOnTextChanged { _, _, _, _ ->
            binding.inputLayoutCodigoCreate.error = null
        }
    }

    private fun saveNewSesion() {
        val nombre = binding.editTextNombreSesionCreate.text.toString().trim()
        val tiempoStr = binding.editTextTiempoCreate.text.toString().trim()
        val codigo = binding.editTextCodigoCreate.text.toString().trim()
        
        var hasError = false

        if (nombre.isEmpty()) {
            binding.inputLayoutNombreSesionCreate.error = "Campo obligatorio"
            setErrorTextColor(binding.inputLayoutNombreSesionCreate)
            hasError = true
        }

        if (tiempoStr.isEmpty()) {
            binding.inputLayoutTiempoCreate.error = "Campo obligatorio"
            setErrorTextColor(binding.inputLayoutTiempoCreate)
            hasError = true
        }
        
        if (codigo.isEmpty()) {
            binding.inputLayoutCodigoCreate.error = "Campo obligatorio"
            setErrorTextColor(binding.inputLayoutCodigoCreate)
            hasError = true
        }

        if (hasError) return

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null || tiempo <= 0) {
            binding.inputLayoutTiempoCreate.error = "Debe ser positivo"
            setErrorTextColor(binding.inputLayoutTiempoCreate)
            return
        }

        if (tiempo > 240) {
            binding.inputLayoutTiempoCreate.error = "Máximo 240 min"
            setErrorTextColor(binding.inputLayoutTiempoCreate)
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
                binding.inputLayoutCodigoCreate.error = "El código ya existe"
                setErrorTextColor(binding.inputLayoutCodigoCreate)
            }
        }
    }
    
    private fun setErrorTextColor(textInputLayout: com.google.android.material.textfield.TextInputLayout) {
        textInputLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
