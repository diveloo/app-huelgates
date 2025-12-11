package uva.smov.huelgates.ui.problemas

import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.exifinterface.media.ExifInterface
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.storage.FirebaseStorage
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.FragmentEditProblemBinding
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.UUID

class EditProblemFragment : Fragment() {

    private var _binding: FragmentEditProblemBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private var templateId: String? = null
    private var problemDocumentId: String? = null
    private var currentProblem: Problem? = null

    private var selectedImageUri: Uri? = null
    private var imageMarkedForDeletion = false // Flag para el borrado

    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private lateinit var storage: FirebaseStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storage = FirebaseStorage.getInstance()
        pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.imagePreviewEdit.visibility = View.VISIBLE
                binding.imagePreviewEdit.setImageURI(it)
                binding.btnDeleteImageEdit.visibility = View.VISIBLE
                imageMarkedForDeletion = false
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProblemBinding.inflate(inflater, container, false)
        firestoreRepository = FirestoreRepository()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            templateId = it.getString("templateId")
            problemDocumentId = it.getString("problemId")
        }

        if (templateId == null || problemDocumentId == null) {
            Toast.makeText(context, "Error: No se pudo cargar el problema.", Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
            return
        }

        setupErrorHandling()
        loadProblemData()

        binding.btnBackEditProblem.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSaveProblemEdit.setOnClickListener {
            saveProblemChanges()
        }

        binding.btnAddOptionEdit.setOnClickListener {
            addOptionField()
        }

        binding.btnAdjuntarImagenEdit.setOnClickListener {
            openGallery()
        }

        binding.btnDeleteImageEdit.setOnClickListener {
            imageMarkedForDeletion = true
            binding.imagePreviewEdit.visibility = View.GONE
            binding.btnDeleteImageEdit.visibility = View.GONE
            selectedImageUri = null
        }
    }

    private fun setupErrorHandling() {
        binding.editTextProblemIdEdit.doOnTextChanged { _, _, _, _ -> binding.inputLayoutProblemIdEdit.error = null }
        binding.editTextEnunciadoEdit.doOnTextChanged { _, _, _, _ -> binding.inputLayoutEnunciadoEdit.error = null }
        binding.editTextSolucionEdit.doOnTextChanged { _, _, _, _ -> binding.inputLayoutSolucionEdit.error = null }
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun loadProblemData() {
        firestoreRepository.getProblemById(templateId!!, problemDocumentId!!, {
            problem ->
            if (problem != null) {
                currentProblem = problem
                binding.editTextProblemIdEdit.setText(problem.problemID)
                binding.editTextEnunciadoEdit.setText(problem.enunciado)
                binding.editTextSolucionEdit.setText(problem.solucion?.toString() ?: "")
                binding.editTextPistaEdit.setText(problem.pista ?: "")

                if (!problem.urlImagenAdjunta.isNullOrEmpty()) {
                    binding.imagePreviewEdit.visibility = View.VISIBLE
                    binding.btnDeleteImageEdit.visibility = View.VISIBLE
                    Glide.with(this@EditProblemFragment)
                        .load(problem.urlImagenAdjunta)
                        .into(binding.imagePreviewEdit)
                } else {
                    binding.imagePreviewEdit.visibility = View.GONE
                    binding.btnDeleteImageEdit.visibility = View.GONE
                }

                if (problem.ordenInt == 4 || problem.ordenInt == 5) {
                    binding.optionsContainerEditor.visibility = View.VISIBLE
                    if (problem.ordenInt == 5) {
                        binding.btnAddOptionEdit.visibility = View.VISIBLE
                        binding.inputLayoutSolucionEdit.hint = "Solución (índice 0-3)"
                    } else {
                        binding.inputLayoutSolucionEdit.hint = "Solución (índice 0-1)"
                    }
                    problem.opciones?.forEachIndexed { index, option ->
                        addOptionField(option, index)
                    }
                }

            } else {
                Toast.makeText(context, "No se encontró el problema.", Toast.LENGTH_SHORT).show()
            }
        }, { 
            error ->
            Toast.makeText(context, "Error al cargar: ${error.message}", Toast.LENGTH_SHORT).show()
        })
    }

    private fun addOptionField(text: String? = null, index: Int = -1) {
        val optionsCount = binding.optionsContainerEditor.childCount
        if (optionsCount < 4) {
            val inflater = LayoutInflater.from(requireContext())
            val newOptionLayout = inflater.inflate(R.layout.item_create_option, binding.optionsContainerEditor, false) as TextInputLayout
            val optionIndex = if (index != -1) index else optionsCount
            newOptionLayout.hint = "Opción $optionIndex"
            if (text != null) {
                newOptionLayout.editText?.setText(text)
            }
            binding.optionsContainerEditor.addView(newOptionLayout)
        } else {
            Toast.makeText(context, "Máximo 4 opciones permitidas", Toast.LENGTH_SHORT).show()
        }

        if (binding.optionsContainerEditor.childCount >= 4) {
            binding.btnAddOptionEdit.visibility = View.GONE
        }
    }

    private fun saveProblemChanges() {
        val nuevoProblemID = binding.editTextProblemIdEdit.text.toString().trim()
        val nuevoEnunciado = binding.editTextEnunciadoEdit.text.toString().trim()
        val nuevaSolucion = binding.editTextSolucionEdit.text.toString().trim()
        val nuevaPista = binding.editTextPistaEdit.text.toString().trim()

        var hasError = false
        if (nuevoProblemID.isEmpty()) {
            binding.inputLayoutProblemIdEdit.error = "Campo obligatorio"
            hasError = true
        }
        if (nuevoEnunciado.isEmpty()) {
            binding.inputLayoutEnunciadoEdit.error = "Campo obligatorio"
            hasError = true
        }
        if (nuevaSolucion.isEmpty()) {
            binding.inputLayoutSolucionEdit.error = "Campo obligatorio"
            hasError = true
        }
        
        if (hasError) return

        var nuevasOpciones: List<String>? = null
        val orden = currentProblem?.ordenInt ?: 0

        if (orden == 4 || orden == 5) {
            nuevasOpciones = mutableListOf()
            for (i in 0 until binding.optionsContainerEditor.childCount) {
                val optionLayout = binding.optionsContainerEditor.getChildAt(i) as? TextInputLayout
                val optionText = optionLayout?.editText?.text?.toString()?.trim()
                if (!optionText.isNullOrEmpty()) {
                    (nuevasOpciones as MutableList<String>).add(optionText)
                }
            }
            if (orden == 5) { // Tipo Test
                if (nuevasOpciones.size < 2) {
                    Toast.makeText(context, "Deben haber al menos 2 opciones.", Toast.LENGTH_SHORT).show()
                    return
                }
                val solInt = nuevaSolucion.toIntOrNull()
                if (solInt == null || solInt !in 0 until nuevasOpciones.size) {
                    binding.inputLayoutSolucionEdit.error = "Índice inválido (0-${nuevasOpciones.size - 1})"
                    return
                }
            } else { // V/F
                if (nuevasOpciones.size != 2) {
                    Toast.makeText(context, "Debe haber exactamente 2 opciones.", Toast.LENGTH_SHORT).show()
                    return
                }
                val solInt = nuevaSolucion.toIntOrNull()
                if (solInt == null || solInt !in 0..1) {
                    binding.inputLayoutSolucionEdit.error = "Debe ser 0 o 1"
                    return
                }
            }
        } else if (orden in 1..3) {
            if (!nuevaSolucion.all { it.isDigit() }) {
                binding.inputLayoutSolucionEdit.error = "Debe ser un número"
                return
            }
            if (orden == 3 && nuevaSolucion.length != 4) {
                binding.inputLayoutSolucionEdit.error = "Debe tener 4 cifras"
                return
            }
        }

        binding.progressBarEdit.isVisible = true

        if (imageMarkedForDeletion) {
            val oldImageUrl = currentProblem?.urlImagenAdjunta
            if (!oldImageUrl.isNullOrEmpty()) {
                deleteImageFromStorage(oldImageUrl)
            }
            val updates = createProblemUpdateMap(nuevoProblemID, nuevoEnunciado, nuevaSolucion, nuevaPista, nuevasOpciones, null)
            updateProblemInFirestore(updates)
        } else if (selectedImageUri != null) {
            uploadImageAndUpdateProblem(nuevoProblemID, nuevoEnunciado, nuevaSolucion, nuevaPista, nuevasOpciones)
        } else {
            val updates = createProblemUpdateMap(nuevoProblemID, nuevoEnunciado, nuevaSolucion, nuevaPista, nuevasOpciones, currentProblem?.urlImagenAdjunta)
            updateProblemInFirestore(updates)
        }
    }

    private fun uploadImageAndUpdateProblem(problemID: String, enunciado: String, solucion: String, pista: String, opciones: List<String>?) {
        val imageRef = storage.reference.child("templates/$templateId/$problemID-${UUID.randomUUID()}.jpg")
        selectedImageUri?.let { uri ->
            val compressedImageBytes = getCompressedImageBytes(uri)

            imageRef.putBytes(compressedImageBytes)
                .addOnSuccessListener { 
                    imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        val newImageUrl = downloadUri.toString()
                        val oldImageUrl = currentProblem?.urlImagenAdjunta
                        if (!oldImageUrl.isNullOrEmpty()) {
                            deleteImageFromStorage(oldImageUrl)
                        }
                        val updates = createProblemUpdateMap(problemID, enunciado, solucion, pista, opciones, newImageUrl)
                        updateProblemInFirestore(updates)
                    }.addOnFailureListener {
                        binding.progressBarEdit.isVisible = false
                        Toast.makeText(context, "Error al obtener la URL de la imagen", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { 
                    binding.progressBarEdit.isVisible = false
                    Toast.makeText(context, "Error al subir la imagen", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun getCompressedImageBytes(uri: Uri): ByteArray {
        val maxFileSize = 1 * 1024 * 1024 // 1 MB
        val imageBytes = requireContext().contentResolver.openInputStream(uri)!!.use { it.readBytes() }

        val exif = ByteArrayInputStream(imageBytes).use { ExifInterface(it) }
        val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        val rotationInDegrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }

        val originalBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        val rotatedBitmap = if (rotationInDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationInDegrees.toFloat()) }
            Bitmap.createBitmap(originalBitmap, 0, 0, originalBitmap.width, originalBitmap.height, matrix, true)
        } else {
            originalBitmap
        }

        val outputStream = ByteArrayOutputStream()
        var quality = 100
        var compressedSize: Int

        do {
            outputStream.reset()
            rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            compressedSize = outputStream.size()
            quality -= 5
        } while (compressedSize > maxFileSize && quality > 20)

        return outputStream.toByteArray()
    }

    private fun deleteImageFromStorage(imageUrl: String) {
        if (imageUrl.isEmpty()) return
        val imageRef = try {
            storage.getReferenceFromUrl(imageUrl)
        } catch (e: IllegalArgumentException) {
            Log.e("EditProblemFragment", "URL de imagen no válida para borrado: $imageUrl", e)
            return
        }

        imageRef.delete().addOnSuccessListener {
            Log.d("EditProblemFragment", "Imagen antigua eliminada con éxito: $imageUrl")
        }.addOnFailureListener {
            Log.w("EditProblemFragment", "Error al eliminar la imagen antigua: $imageUrl", it)
        }
    }

    private fun createProblemUpdateMap(problemID: String, enunciado: String, solucion: String, pista: String, opciones: List<String>?, imageUrl: String?): Map<String, Any?> {
        val map = mutableMapOf(
            "problemID" to problemID,
            "enunciado" to enunciado,
            "solucion" to solucion,
            "opciones" to opciones
        ).filterValues { it != null }.toMutableMap()

        map["pista"] = if (pista.isNotEmpty()) pista else null
        map["urlImagenAdjunta"] = imageUrl
        return map
    }

    private fun updateProblemInFirestore(problemUpdates: Map<String, Any?>) {
        firestoreRepository.updateProblem(templateId!!, this.problemDocumentId!!, problemUpdates) { success, error ->
            binding.progressBarEdit.isVisible = false
            if (success) {
                Toast.makeText(context, "Problema actualizado", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else {
                Toast.makeText(context, "Error al guardar: ${error?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
