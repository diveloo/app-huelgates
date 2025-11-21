package uva.smov.huelgates.ui.sesiones

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.FragmentProblemListBinding

class ProblemListFragment : Fragment() {

    private var _binding: FragmentProblemListBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var categoryAdapter: ProblemCategoryAdapter // Tu adaptador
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
        } else {
            Log.e("ProblemListFragment", "templateId es null. No se pueden cargar los problemas.")
        }
    }

    private fun setupRecyclerView() {
        // Inicializamos tu adaptador, pasándole el listener para el clic.
        categoryAdapter = ProblemCategoryAdapter { categoryOrder ->
            // Más adelante, aquí gestionaremos el clic en una categoría.
            Log.d("ProblemListFragment", "Has hecho clic en la categoría con orden: $categoryOrder")
        }
        binding.recyclerProblemCategories.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = categoryAdapter
        }
    }

    private fun loadProblems(templateId: String) {
        // Obtenemos los problemas desde Firestore.
        firestoreRepository.getProblemsForTemplate(templateId,
            onUpdate = { problems ->
                // Le pasamos la lista de problemas directamente a tu adaptador.
                // Tu adaptador se encargará de contar y mostrar todo como ya has definido.
                categoryAdapter.updateProblems(problems)
            },
            onError = { error ->
                Log.e("ProblemListFragment", "Error al cargar los problemas", error)
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
