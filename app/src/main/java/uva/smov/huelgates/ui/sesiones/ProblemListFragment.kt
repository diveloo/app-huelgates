package uva.smov.huelgates.ui.sesiones

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.FragmentProblemListBinding

class ProblemListFragment : Fragment() {

    private var _binding: FragmentProblemListBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var categoryAdapter: ProblemCategoryAdapter
    private var templateId: String? = null
    private var sessionName: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProblemListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestoreRepository = FirestoreRepository()

        arguments?.let {
            templateId = it.getString("templateId")
            sessionName = it.getString("sessionName")
        }

        binding.textTituloProblemList.text = sessionName ?: "Editar Sesión"

        setupRecyclerView()

        binding.btnBackProblemList.setOnClickListener {
            findNavController().navigateUp()
        }

        if (templateId != null) {
            loadProblems(templateId!!)
            loadTemplateDetails(templateId!!)
        } else {
            Log.e("ProblemListFragment", "templateId es null. No se pueden cargar los datos.")
        }

        binding.btnGuardarSesion.setOnClickListener {
            saveSessionDetails()
        }
    }

    private fun setupRecyclerView() {
        categoryAdapter = ProblemCategoryAdapter { categoryOrder ->
            Log.d("ProblemListFragment", "Has hecho clic en la categoría con orden: $categoryOrder")
        }
        binding.recyclerProblemCategories.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = categoryAdapter
        }
    }

    private fun loadProblems(templateId: String) {
        firestoreRepository.getProblemsForTemplate(templateId,
            onUpdate = { problems ->
                categoryAdapter.updateProblems(problems)
            },
            onError = { error ->
                Log.e("ProblemListFragment", "Error al cargar los problemas", error)
            }
        )
    }

    private fun loadTemplateDetails(templateId: String) {
        firestoreRepository.getTemplateById(templateId, {
            template ->
            if (template != null) {
                binding.editTextTiempo.setText(template.tiempoLimiteMin.toString())
                binding.editTextCodigo.setText(template.codigoAcceso)
            }
        }, {
            error ->
            Log.e("ProblemListFragment", "Error al cargar los detalles de la sesión", error)
        })
    }

    private fun saveSessionDetails() {
        val tiempoStr = binding.editTextTiempo.text.toString()
        val codigo = binding.editTextCodigo.text.toString()

        if (tiempoStr.isBlank() || codigo.isBlank()) {
            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null) {
            Toast.makeText(context, "El tiempo debe ser un número válido", Toast.LENGTH_SHORT).show()
            return
        }

        if (templateId != null) {
            firestoreRepository.isAccessCodeUnique(codigo, templateId!!) { isUnique ->
                if (isUnique) {
                    firestoreRepository.updateTemplateDetails(templateId!!, tiempo, codigo, {
                        Toast.makeText(context, "Sesión guardada correctamente", Toast.LENGTH_SHORT).show()
                    }, {
                        error ->
                        Toast.makeText(context, "Error al guardar: ${error.message}", Toast.LENGTH_SHORT).show()
                    })
                } else {
                    Toast.makeText(context, "El código de acceso ya existe. Elige otro.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
