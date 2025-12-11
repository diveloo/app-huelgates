package uva.smov.huelgates.ui.sesiones

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.textfield.TextInputLayout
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

    private val categoryNames = arrayListOf(
        "1 - Sala Piano (resultado numerico)",
        "2 - Claustro (resultado numerico)",
        "3 - Sótano (resultado numerico 4 cifras)",
        "4 - Iglesia (V o F)",
        "5 - Sala Capitular (tipo test)"
    )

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

        setupErrorHandling()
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

    private fun setupErrorHandling() {
        binding.editTextNombreSesion.doOnTextChanged { _, _, _, _ -> binding.inputLayoutNombreSesion.error = null }
        binding.editTextTiempo.doOnTextChanged { _, _, _, _ -> binding.inputLayoutTiempo.error = null }
        binding.editTextCodigo.doOnTextChanged { _, _, _, _ -> binding.inputLayoutCodigo.error = null }
    }

    private fun setupObservers() {
        viewModel.sessionDeactivated.observe(viewLifecycleOwner) { wasDeactivated ->
            if (wasDeactivated) {
                Toast.makeText(context, "Sesión desactivada, recuerda volver a activarla.", Toast.LENGTH_LONG).show()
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
                "Problemas"
            }

            val bundle = Bundle().apply {
                putString("templateId", templateId)
                putInt("categoryOrder", categoryOrder)
                putString("categoryName", categoryName)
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
                Log.e("ProblemListFragment", "Error al cargar los problemas", error)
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
            Log.e("ProblemListFragment", "Error al cargar los detalles de la sesión", error)
        })
    }

    private fun saveSessionDetails() {
        val nombre = binding.editTextNombreSesion.text.toString().trim()
        val tiempoStr = binding.editTextTiempo.text.toString().trim()
        val codigo = binding.editTextCodigo.text.toString().trim()
        
        var hasError = false

        if (nombre.isBlank()) {
            binding.inputLayoutNombreSesion.error = "Campo obligatorio"
            setErrorTextColor(binding.inputLayoutNombreSesion)
            hasError = true
        }
        if (tiempoStr.isBlank()) {
            binding.inputLayoutTiempo.error = "Campo obligatorio"
            setErrorTextColor(binding.inputLayoutTiempo)
            hasError = true
        }
        if (codigo.isBlank()) {
            binding.inputLayoutCodigo.error = "Campo obligatorio"
            setErrorTextColor(binding.inputLayoutCodigo)
            hasError = true
        }

        if (hasError) return

        val tiempo = tiempoStr.toIntOrNull()
        if (tiempo == null || tiempo <= 0) {
            binding.inputLayoutTiempo.error = "Debe ser positivo"
            setErrorTextColor(binding.inputLayoutTiempo)
            return
        }

        if (tiempo > 240) {
            binding.inputLayoutTiempo.error = "Máximo 240 min"
            setErrorTextColor(binding.inputLayoutTiempo)
            return
        }

        val creatorId = Firebase.auth.currentUser?.uid
        val localTemplateId = templateId

        if (localTemplateId != null && creatorId != null) {
            firestoreRepository.isTemplateDataUnique(creatorId, localTemplateId, nombre, codigo) { isNameUnique, isCodeUnique ->
                if (!isAdded) return@isTemplateDataUnique // Evita crash si el fragmento no está adjunto

                if (!isNameUnique) {
                    binding.inputLayoutNombreSesion.error = "Ya existe una sesión con este nombre"
                    setErrorTextColor(binding.inputLayoutNombreSesion)
                    return@isTemplateDataUnique
                }
                if (!isCodeUnique) {
                    binding.inputLayoutCodigo.error = "El código ya existe"
                    setErrorTextColor(binding.inputLayoutCodigo)
                    return@isTemplateDataUnique
                }

                firestoreRepository.updateTemplateDetails(localTemplateId, nombre, tiempo, codigo, {
                    if (!isAdded) return@updateTemplateDetails
                    Toast.makeText(context, "Sesión guardada correctamente", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }, {
                    error ->
                    if (!isAdded) return@updateTemplateDetails
                    Toast.makeText(context, "Error al guardar: ${error.message}", Toast.LENGTH_SHORT).show()
                })
            }
        }
    }
    
    private fun setErrorTextColor(textInputLayout: TextInputLayout) {
        textInputLayout.setErrorTextColor(ColorStateList.valueOf(Color.RED))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
