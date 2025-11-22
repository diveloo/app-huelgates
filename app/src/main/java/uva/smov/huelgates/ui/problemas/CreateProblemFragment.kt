package uva.smov.huelgates.ui.problemas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.FragmentCreateProblemBinding

class CreateProblemFragment : Fragment() {

    private var _binding: FragmentCreateProblemBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private var templateId: String? = null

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
            Toast.makeText(context, "Error: No se ha podido identificar la sesión.", Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
            return
        }

        binding.btnBackCreateProblem.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnCreateProblemConfirm.setOnClickListener {
            saveNewProblem()
        }
    }

    private fun setupCategorySpinner(categories: ArrayList<String>) {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategoria.adapter = adapter
    }

    private fun saveNewProblem() {
        val problemId = binding.editTextProblemId.text.toString().trim()
        val enunciado = binding.editTextEnunciado.text.toString().trim()
        val solucion = binding.editTextSolucion.text.toString().trim()
        val pista = binding.editTextPista.text.toString().trim()
        val categoriaSeleccionada = binding.spinnerCategoria.selectedItem.toString()

        if (problemId.isEmpty() || enunciado.isEmpty() || solucion.isEmpty() || categoriaSeleccionada.isEmpty()) {
            Toast.makeText(context, "Por favor, completa los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val orden = categoriaSeleccionada.substringBefore(" ").toIntOrNull()
        if (orden == null) {
            Toast.makeText(context, "La categoría seleccionada no es válida", Toast.LENGTH_SHORT).show()
            return
        }

        val nuevoProblema = Problem(
            problemId = problemId,
            enunciado = enunciado,
            solucion = solucion,
            pista = if (pista.isNotEmpty()) pista else null,
            orden = orden
        )

        firestoreRepository.createProblem(templateId!!, nuevoProblema) { success, error ->
            if (success) {
                Toast.makeText(context, "Problema creado correctamente", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } else {
                Toast.makeText(context, "Error al crear el problema: ${error?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
