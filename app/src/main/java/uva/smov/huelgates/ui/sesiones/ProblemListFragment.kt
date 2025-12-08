package uva.smov.huelgates.ui.sesiones

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.databinding.FragmentProblemListBinding

class ProblemListFragment : Fragment() {

    private var _binding: FragmentProblemListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProblemListViewModel by viewModels()
    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var categoryAdapter: ProblemCategoryAdapter
    private var templateId: String? = null

    // Lista de nombres de categorías para pasar al siguiente fragmento
    // Inicializada en onViewCreated para tener acceso a context y getString()
    private lateinit var categoryNames: ArrayList<String>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProblemListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializamos la lista con los Strings reales obtenidos de los recursos
        categoryNames = arrayListOf(
            getString(R.string.cat_piano),
            getString(R.string.cat_claustro),
            getString(R.string.cat_sotano),
            getString(R.string.cat_iglesia),
            getString(R.string.cat_capitular)
        )

        firestoreRepository = FirestoreRepository()

        arguments?.let {
            templateId = it.getString("templateId")
        }

        setupRecyclerView()
        setupButtons()
        setupObservers()

        val localTemplateId = templateId
        if (localTemplateId != null) {
            viewModel.deactivateSessionIfNeeded(localTemplateId)
            loadProblems(localTemplateId)
            loadTemplateDetails(localTemplateId)
        } else {
            Log.e("ProblemListFragment", "templateId es null. No se pueden cargar los datos.")
        }
    }

    private fun setupObservers() {
        viewModel.sessionDeactivated.observe(viewLifecycleOwner) { wasDeactivated ->
            if (wasDeactivated) {
                Toast.makeText(context, "Sesión desactivada. Recuerda volver a activarla si quieres que esté disponible.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupButtons() {
        binding.btnBackProblemList.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnGuardarSesion.setOnClickListener {
            saveSessionDetails()
        }

        binding.btnCrearProblema.setOnClickListener {
            val bundle = Bundle().apply {
                putString("templateId", templateId)
                putStringArrayList("categories", categoryNames)
            }
            findNavController().navigate(R.id.action_problemListFragment_to_createProblemFragment, bundle)
        }
    }

    private fun setupRecyclerView() {
        categoryAdapter = ProblemCategoryAdapter(categoryNames) { categoryOrder ->
            val categoryName = if (categoryOrder > 0 && categoryOrder <= categoryNames.size) {
                categoryNames[categoryOrder - 1]
            } else {
                getString(R.string.problemas)
            }

            val bundle = Bundle().apply {
                putString("templateId", templateId)
                putInt("categoryOrder", categoryOrder)
                putString("categoryName", categoryName as String?)
            }
            findNavController().navigate(R.id.action_problemListFragment_to_problemViewerFragment, bundle)
        }
        binding.recyclerProblemCategories.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = categoryAdapter
        }
    }

    private fun loadProblems(templateId: String) {
        firestoreRepository.getProblemsForTemplate(templateId,
            onUpdate = { problems ->
                if (_binding == null) return@getProblemsForTemplate
                categoryAdapter.updateProblems(problems)
            },
            onError = { error ->
                if (_binding == null) return@getProblemsForTemplate
                Log.e("ProblemListFragment", getString(R.string.error_loading_problems), error)
                categoryAdapter.updateProblems(emptyList())
            }
        )
    }

    private fun loadTemplateDetails(templateId: String) {
        firestoreRepository.getTemplateById(templateId, {
            template ->
            if (_binding == null) return@getTemplateById
            if (template != null) {
                binding.editTextNombreSesion.setText(template.nombreSesion)
                binding.editTextTiempo.setText(template.tiempoLimiteMin.toString())
                binding.editTextCodigo.setText(template.codigoAcceso)
            }
        }, {
            error ->
            Log.e("ProblemListFragment", getString(R.string.error_cargar_detalles_sesion), error)
        })
    }

    private fun saveSessionDetails() {
        val nombre = binding.editTextNombreSesion.text.toString().trim()
        val tiempoStr = binding.editTextTiempo.text.toString().trim()
        val codigo = binding.editTextCodigo.text.toString().trim()

        if (nombre.isBlank() || tiempoStr.isBlank() || codigo.isBlank()) {
            Toast.makeText(context, R.string.completa_campos, Toast.LENGTH_SHORT).show()
            return
        }

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null || tiempo <= 0) {
            Toast.makeText(context, getString(R.string.error_tiempo_invalido), Toast.LENGTH_SHORT).show()
            return
        }

        val creatorId = Firebase.auth.currentUser?.uid
        val localTemplateId = templateId

        if (localTemplateId != null && creatorId != null) {
            firestoreRepository.isTemplateDataUnique(creatorId, localTemplateId, nombre, codigo) { isNameUnique, isCodeUnique ->
                if (!isNameUnique) {
                    Toast.makeText(context, getString(R.string.msg_sesion_nombre_existe), Toast.LENGTH_SHORT).show()
                    return@isTemplateDataUnique
                }
                if (!isCodeUnique) {
                    Toast.makeText(context, getString(R.string.msg_codigo_existe), Toast.LENGTH_SHORT).show()
                    return@isTemplateDataUnique
                }

                firestoreRepository.updateTemplateDetails(localTemplateId, nombre, tiempo, codigo, {
                    Toast.makeText(context, getString(R.string.session_saved), Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }, {
                    error ->
                    Toast.makeText(context, getString(R.string.error_guardar_form)+ "${error.message}", Toast.LENGTH_SHORT).show()
                })
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
