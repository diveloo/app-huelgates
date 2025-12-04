package uva.smov.huelgates.ui.problemas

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
    private var problemId: String? = null
    private var currentProblem: Problem? = null

    private var selectedImageUri: Uri? = null
    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private lateinit var storage: FirebaseStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storage = FirebaseStorage.getInstance()
        pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.imagePreviewEdit.setImageURI(it)
                binding.imagePreviewEdit.visibility = View.VISIBLE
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
            problemId = it.getString("problemId")
        }

        if (templateId == null || problemId == null) {
            Toast.makeText(context, R.string.error_cargar_problemas.toString(), Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
            return
        }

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
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun loadProblemData() {
        firestoreRepository.getProblemById(templateId!!, problemId!!, {
            problem ->
            if (problem != null) {
                currentProblem = problem
                binding.editTextProblemIdEdit.setText(problem.problemId)
                binding.editTextEnunciadoEdit.setText(problem.enunciado)
                binding.editTextSolucionEdit.setText(problem.solucion?.toString() ?: "")
                binding.editTextPistaEdit.setText(problem.pista ?: "")

                if (problem.urlImagenAdjunta.isNotEmpty()) {
                    binding.imagePreviewEdit.visibility = View.VISIBLE
                    Glide.with(this@EditProblemFragment)
                        .load(problem.urlImagenAdjunta)
                        .into(binding.imagePreviewEdit)
                }

                if (problem.ordenInt == 4 || problem.ordenInt == 5) {
                    binding.optionsContainerEditor.visibility = View.VISIBLE
                    if (problem.ordenInt == 5) {
                        binding.btnAddOptionEdit.visibility = View.VISIBLE
                        binding.inputLayoutSolucionEdit.hint = R.string.hint_solucion_indice_test.toString()
                    } else {
                        binding.inputLayoutSolucionEdit.hint = R.string.hint_solucion_indice_vf.toString()
                    }
                    problem.opciones?.forEachIndexed { index, option ->
                        addOptionField(option, index)
                    }
                }

            } else {
                Toast.makeText(context, R.string.error_problema_no_encontrado.toString(), Toast.LENGTH_SHORT).show()
            }
        }, { 
            error ->
            Toast.makeText(context, R.string.error_cargar.toString()+" ${error.message}", Toast.LENGTH_SHORT).show()
        })
    }

    private fun addOptionField(text: String? = null, index: Int = -1) {
        val optionsCount = binding.optionsContainerEditor.childCount
        if (optionsCount < 4) {
            val inflater = LayoutInflater.from(requireContext())
            val newOptionLayout = inflater.inflate(R.layout.item_create_option, binding.optionsContainerEditor, false) as TextInputLayout
            val optionIndex = if (index != -1) index else optionsCount
            newOptionLayout.hint = R.string.opcion.toString()+" $optionIndex"
            if (text != null) {
                newOptionLayout.editText?.setText(text)
            }
            binding.optionsContainerEditor.addView(newOptionLayout)
        } else {
            Toast.makeText(context, R.string.error_max_options.toString(), Toast.LENGTH_SHORT).show()
        }

        if (binding.optionsContainerEditor.childCount >= 4) {
            binding.btnAddOptionEdit.visibility = View.GONE
        }
    }

    private fun saveProblemChanges() {
        val nuevoProblemId = binding.editTextProblemIdEdit.text.toString().trim()
        val nuevoEnunciado = binding.editTextEnunciadoEdit.text.toString().trim()
        val nuevaSolucion = binding.editTextSolucionEdit.text.toString().trim()
        val nuevaPista = binding.editTextPistaEdit.text.toString().trim()

        if (nuevoProblemId.isEmpty() || nuevoEnunciado.isEmpty() || nuevaSolucion.isEmpty()) {
            Toast.makeText(context, R.string.completa_campos, Toast.LENGTH_SHORT).show()
            return
        }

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
                    Toast.makeText(context, R.string.error_opciones_min.toString(), Toast.LENGTH_SHORT).show()
                    return
                }
            } else { // V/F
                if (nuevasOpciones.size != 2) {
                    Toast.makeText(context, R.string.error_exact_opciones, Toast.LENGTH_SHORT).show()
                    return
                }
            }
        }

        binding.progressBarEdit.isVisible = true
        val problemUpdates = mutableMapOf<String, Any?>(
            "problemId" to nuevoProblemId,
            "enunciado" to nuevoEnunciado,
            "solucion" to nuevaSolucion,
            "pista" to nuevaPista,
            "opciones" to nuevasOpciones
        )

        if (selectedImageUri != null) {
            uploadImageAndUpdateProblem(nuevoProblemId, nuevoEnunciado, nuevaSolucion, nuevasOpciones)
        } else {
            val updates = createProblemUpdateMap(nuevoProblemId, nuevoEnunciado, nuevaSolucion, nuevasOpciones, currentProblem?.urlImagenAdjunta ?: "")
            updateProblemInFirestore(updates)
        }
    }

    private fun uploadImageAndUpdateProblem(problemId: String, enunciado: String, solucion: String, opciones: List<String>?) {
        val imageRef = storage.reference.child("templates/$templateId/$problemId-${UUID.randomUUID()}.jpg")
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
                        val updates = createProblemUpdateMap(problemId, enunciado, solucion, opciones, newImageUrl)
                        updateProblemInFirestore(updates)
                    }.addOnFailureListener {
                        binding.progressBarEdit.isVisible = false
                        Toast.makeText(context, R.string.error_url_imagen.toString(), Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { 
                    binding.progressBarEdit.isVisible = false
                    Toast.makeText(context, R.string.error_subir_imagen.toString(), Toast.LENGTH_SHORT).show()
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
            Log.e("EditProblemFragment", R.string.url_no_valida.toString()+" $imageUrl", e)
            return
        }

        imageRef.delete().addOnSuccessListener {
            Log.d("EditProblemFragment", R.string.imagen_antigua.toString()+" $imageUrl")
        }.addOnFailureListener {
            Log.w("EditProblemFragment", R.string.error_eliminar_imagen_antigua.toString()+" $imageUrl", it)
        }
    }

    private fun createProblemUpdateMap(problemId: String, enunciado: String, solucion: String, opciones: List<String>?, imageUrl: String): Map<String, Any?> {
        return mutableMapOf(
            "problemId" to problemId,
            "enunciado" to enunciado,
            "solucion" to solucion,
            "opciones" to opciones,
            "urlImagenAdjunta" to imageUrl
        ).filterValues { it != null }
    }

    private fun updateProblemInFirestore(problemUpdates: Map<String, Any?>) {
        firestoreRepository.updateProblem(templateId!!, this.problemId!!, problemUpdates) { success, error ->
            binding.progressBarEdit.isVisible = false
            if (success) {
                Toast.makeText(context, R.string.msg_problema_actualizado.toString(), Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else {
                Toast.makeText(context, R.string.error_guardar_form.toString()+" ${error?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
