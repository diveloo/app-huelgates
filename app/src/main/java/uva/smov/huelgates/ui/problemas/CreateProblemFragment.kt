package uva.smov.huelgates.ui.problemas

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.exifinterface.media.ExifInterface
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.storage.FirebaseStorage
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.FragmentCreateProblemBinding
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.UUID

class CreateProblemFragment : Fragment() {

    private var _binding: FragmentCreateProblemBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private var templateId: String? = null

    private var selectedImageUri: Uri? = null
    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private lateinit var storage: FirebaseStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storage = FirebaseStorage.getInstance()
        pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.imagePreviewCreate.setImageURI(it)
                binding.imagePreviewCreate.visibility = View.VISIBLE
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateProblemBinding.inflate(inflater, container, false)
        firestoreRepository = FirestoreRepository()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            templateId = it.getString("templateId")
            val categories = it.getStringArrayList("categories")
            if (categories != null) {
                setupCategorySpinner(categories)
            }
        }

        if (templateId == null) {
            Toast.makeText(context, R.string.error_id_sesion, Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
            return
        }

        binding.btnBackCreateProblem.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnCreateProblemConfirm.setOnClickListener {
            saveNewProblem()
        }

        binding.btnAddOption.setOnClickListener {
            addOptionField()
        }

        binding.btnAdjuntarImagenCreate.setOnClickListener {
            openGallery()
        }
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun setupCategorySpinner(categories: ArrayList<String>) {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategoria.adapter = adapter

        binding.spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val order = position + 1
                while (binding.optionsContainerCreator.childCount > 2) {
                    binding.optionsContainerCreator.removeViewAt(binding.optionsContainerCreator.childCount - 1)
                }

                when (order) {
                    5 -> { // "Sala Capitular (tipo test)"
                        binding.optionsContainerCreator.visibility = View.VISIBLE
                        binding.btnAddOption.visibility = View.VISIBLE
                        binding.inputLayoutSolucion.hint = R.string.hint_solucion_indice_test.toString()
                    }
                    4 -> { // "Iglesia (V o F)"
                        binding.optionsContainerCreator.visibility = View.VISIBLE
                        binding.btnAddOption.visibility = View.GONE
                        binding.inputLayoutSolucion.hint = R.string.hint_solucion_indice_vf.toString()
                    }
                    else -> {
                        binding.optionsContainerCreator.visibility = View.GONE
                        binding.btnAddOption.visibility = View.GONE
                        binding.inputLayoutSolucion.hint = R.string.solucion.toString()
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) { /* No hacer nada */ }
        }
    }

    private fun addOptionField() {
        val optionsCount = binding.optionsContainerCreator.childCount
        if (optionsCount < 4) {
            val inflater = LayoutInflater.from(requireContext())
            val newOptionLayout = inflater.inflate(R.layout.item_create_option, binding.optionsContainerCreator, false) as TextInputLayout
            newOptionLayout.hint = R.string.opcion.toString() +"$optionsCount"
            binding.optionsContainerCreator.addView(newOptionLayout)
        } else {
            Toast.makeText(context, R.string.error_max_options.toString(), Toast.LENGTH_SHORT).show()
        }

        if (binding.optionsContainerCreator.childCount >= 4) {
            binding.btnAddOption.visibility = View.GONE
        }
    }

    private fun saveNewProblem() {
        val problemId = binding.editTextProblemId.text.toString().trim()
        val enunciado = binding.editTextEnunciado.text.toString().trim()
        val solucion = binding.editTextSolucion.text.toString().trim()
        val pista = binding.editTextPista.text.toString().trim()
        val orden = binding.spinnerCategoria.selectedItemPosition + 1

        if (problemId.isEmpty() || enunciado.isEmpty() || solucion.isEmpty()) {
            Toast.makeText(context, R.string.error_campos_obligatorios.toString(), Toast.LENGTH_SHORT).show()
            return
        }

        var opciones: List<String> = emptyList()
        if (orden == 5 || orden == 4) {
            opciones = mutableListOf()
            for (i in 0 until binding.optionsContainerCreator.childCount) {
                val optionLayout = binding.optionsContainerCreator.getChildAt(i) as? TextInputLayout
                val optionText = optionLayout?.editText?.text?.toString()?.trim()
                if (!optionText.isNullOrEmpty()) {
                    opciones.add(optionText)
                }
            }

            if (orden == 5) { // Validación para tipo test
                if (opciones.size < 2) {
                    Toast.makeText(context, R.string.error_min_options_test.toString(), Toast.LENGTH_SHORT).show()
                    return
                }
                val solInt = solucion.toIntOrNull()
                if (solInt == null || solInt !in 0 until opciones.size) {
                    Toast.makeText(context, R.string.error_solution_range_fmt.toString()+" ${opciones.size - 1}", Toast.LENGTH_SHORT).show()
                    return
                }
            } else if (orden == 4) { // Validación para V/F
                if (opciones.size != 2) {
                    Toast.makeText(context, R.string.error_exact_options_vf.toString(), Toast.LENGTH_SHORT).show()
                    return
                }
                val solInt = solucion.toIntOrNull()
                if (solInt == null || solInt !in 0..1) {
                    Toast.makeText(context, R.string.error_solution_binary.toString(), Toast.LENGTH_SHORT).show()
                    return
                }
            }
        } else if (orden in 1..3) { // Validación para problemas numéricos
            if (!solucion.all { it.isDigit() }) {
                Toast.makeText(context, "La solución debe ser un número.", Toast.LENGTH_LONG).show()
                return
            }
            // Validación específica para la longitud del orden 3
            if (orden == 3 && solucion.length != 4) {
                Toast.makeText(context, "La solución debe tener exactamente 4 cifras.", Toast.LENGTH_LONG).show()
                return
            }
        }

        binding.progressBarCreate.isVisible = true

        if (selectedImageUri != null) {
            uploadImageAndSaveProblem(problemId, enunciado, solucion, pista, orden, opciones)
        } else {
            saveProblemToFirestore(problemId, enunciado, solucion, pista, orden, opciones, "")
        }
    }

    private fun uploadImageAndSaveProblem(problemId: String, enunciado: String, solucion: String, pista: String, orden: Int, opciones: List<String>) {
        val imageRef = storage.reference.child("templates/$templateId/$problemId-${UUID.randomUUID()}.jpg")
        selectedImageUri?.let { uri ->
            val compressedImageBytes = getCompressedImageBytes(uri)

            imageRef.putBytes(compressedImageBytes)
                .addOnSuccessListener { 
                    imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        val imageUrl = downloadUri.toString()
                        saveProblemToFirestore(problemId, enunciado, solucion, pista, orden, opciones, imageUrl)
                    }.addOnFailureListener {
                        binding.progressBarCreate.isVisible = false
                        Toast.makeText(context, R.string.error_url_imagen.toString(), Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { 
                    binding.progressBarCreate.isVisible = false
                    Toast.makeText(context, R.string.error_subir_imagen, Toast.LENGTH_SHORT).show()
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

    private fun saveProblemToFirestore(problemId: String, enunciado: String, solucion: String, pista: String, orden: Int, opciones: List<String>, imageUrl: String) {
        val nuevoProblema = Problem(
            problemId = problemId,
            enunciado = enunciado,
            solucion = solucion,
            pista = if (pista.isNotEmpty()) pista else null,
            orden = orden,
            urlImagenAdjunta = imageUrl,
            opciones = opciones
        )

        firestoreRepository.createProblem(templateId!!, nuevoProblema) { success, error ->
            binding.progressBarCreate.isVisible = false
            if (success) {
                Toast.makeText(context, R.string.problem_created.toString(), Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else {
                Toast.makeText(context, R.string.error_crear_problema.toString()+ "${error?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
