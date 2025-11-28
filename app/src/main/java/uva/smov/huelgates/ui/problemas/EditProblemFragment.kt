package uva.smov.huelgates.ui.problemas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputLayout
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.FragmentEditProblemBinding

class EditProblemFragment : Fragment() {

    private var _binding: FragmentEditProblemBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private var templateId: String? = null
    private var problemId: String? = null
    private var currentProblem: Problem? = null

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

        binding.btnSaveProblemEdit.setOnClickListener {
            saveProblemChanges()
        }

        binding.btnAddOptionEdit.setOnClickListener {
            addOptionField()
        }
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
        val nuevoProblemId = binding.editTextProblemIdEdit.text.toString().trim()
        val nuevoEnunciado = binding.editTextEnunciadoEdit.text.toString().trim()
        val nuevaSolucion = binding.editTextSolucionEdit.text.toString().trim()
        val nuevaPista = binding.editTextPistaEdit.text.toString().trim()

        if (nuevoProblemId.isEmpty() || nuevoEnunciado.isEmpty() || nuevaSolucion.isEmpty()) {
            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(context, "Deben haber al menos 2 opciones.", Toast.LENGTH_SHORT).show()
                    return
                }
            } else { // V/F
                if (nuevasOpciones.size != 2) {
                    Toast.makeText(context, "Debe haber exactamente 2 opciones.", Toast.LENGTH_SHORT).show()
                    return
                }
            }
        }

        val problemUpdates = mutableMapOf<String, Any?>(
            "problemId" to nuevoProblemId,
            "enunciado" to nuevoEnunciado,
            "solucion" to nuevaSolucion,
            "pista" to nuevaPista,
            "opciones" to nuevasOpciones
        )

        firestoreRepository.updateProblem(templateId!!, problemId!!, problemUpdates) {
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
