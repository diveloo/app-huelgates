package uva.smov.huelgates.ui.problemas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.databinding.FragmentEditProblemBinding

class EditProblemFragment : Fragment() {

    private var _binding: FragmentEditProblemBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private var templateId: String? = null
    private var problemId: String? = null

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
            Toast.makeText(context, "Error: No se pudo cargar el problema.", Toast.LENGTH_LONG).show()
            findNavController().navigateUp()
            return
        }

        loadProblemData()

        binding.btnBackEditProblem.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSaveProblem.setOnClickListener {
            saveProblemChanges()
        }
    }

    private fun loadProblemData() {
        firestoreRepository.getProblemById(templateId!!, problemId!!, {
            problem ->
            if (problem != null) {
                binding.editTextProblemId.setText(problem.problemId)
                binding.editTextEnunciado.setText(problem.enunciado)
                binding.editTextSolucion.setText(problem.solucion?.toString() ?: "")
            } else {
                Toast.makeText(context, "No se encontró el problema.", Toast.LENGTH_SHORT).show()
            }
        }, {
            error ->
            Toast.makeText(context, "Error al cargar: ${error.message}", Toast.LENGTH_SHORT).show()
        })
    }

    private fun saveProblemChanges() {
        val nuevoProblemId = binding.editTextProblemId.text.toString().trim()
        val nuevoEnunciado = binding.editTextEnunciado.text.toString().trim()
        val nuevaSolucion = binding.editTextSolucion.text.toString().trim()

        if (nuevoProblemId.isEmpty() || nuevoEnunciado.isEmpty() || nuevaSolucion.isEmpty()) {
            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // Aquí llamaremos a la función actualizada del repositorio
        firestoreRepository.updateProblem(templateId!!, problemId!!, nuevoProblemId, nuevoEnunciado, nuevaSolucion) {
            success, error ->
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
