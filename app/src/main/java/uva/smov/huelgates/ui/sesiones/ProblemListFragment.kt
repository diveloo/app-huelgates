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
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.databinding.FragmentProblemListBinding

class ProblemListFragment : Fragment() {

    private var _binding: FragmentProblemListBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var categoryAdapter: ProblemCategoryAdapter
    private var templateId: String? = null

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
        }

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
                binding.editTextNombreSesion.setText(template.nombreSesion)
                binding.editTextTiempo.setText(template.tiempoLimiteMin.toString())
                binding.editTextCodigo.setText(template.codigoAcceso)
            }
        }, {
            error ->
            Log.e("ProblemListFragment", "Error al cargar los detalles de la sesión", error)
        })
    }

    private fun saveSessionDetails() {
        val nombre = binding.editTextNombreSesion.text.toString().trim()
        val tiempoStr = binding.editTextTiempo.text.toString().trim()
        val codigo = binding.editTextCodigo.text.toString().trim()

        if (nombre.isBlank() || tiempoStr.isBlank() || codigo.isBlank()) {
            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null || tiempo <= 0) {
            Toast.makeText(context, "El tiempo debe ser un número positivo", Toast.LENGTH_SHORT).show()
            return
        }

        val creatorId = Firebase.auth.currentUser?.uid
        val localTemplateId = templateId // Crea una copia local inmutable

        if (localTemplateId != null && creatorId != null) {
            firestoreRepository.isTemplateDataUnique(creatorId, localTemplateId, nombre, codigo) { isNameUnique, isCodeUnique ->
                if (!isNameUnique) {
                    Toast.makeText(context, "Ya tienes una sesión con este nombre.", Toast.LENGTH_SHORT).show()
                    return@isTemplateDataUnique
                }
                if (!isCodeUnique) {
                    Toast.makeText(context, "El código de acceso ya existe. Elige otro.", Toast.LENGTH_SHORT).show()
                    return@isTemplateDataUnique
                }

                firestoreRepository.updateTemplateDetails(localTemplateId, nombre, tiempo, codigo, {
                    Toast.makeText(context, "Sesión guardada correctamente", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }, {
                    error ->
                    Toast.makeText(context, "Error al guardar: ${error.message}", Toast.LENGTH_SHORT).show()
                })
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
