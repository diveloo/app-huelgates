package uva.smov.huelgates.ui.problemas

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.FragmentProblemViewerBinding

class ProblemViewerFragment : Fragment() {

    private var _binding: FragmentProblemViewerBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var problemAdapter: ProblemAdapter
    private var problemsListener: ListenerRegistration? = null

    private var templateId: String? = null
    private var categoryOrder: Int = -1
    private var categoryName: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProblemViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestoreRepository = FirestoreRepository()

        arguments?.let {
            templateId = it.getString("templateId")
            categoryOrder = it.getInt("categoryOrder", -1)
            categoryName = it.getString("categoryName")
        }

        binding.textTituloProblemViewer.text = categoryName ?: R.string.problemas.toString()


        setupRecyclerView()

        binding.btnBackProblemViewer.setOnClickListener {
            findNavController().navigateUp()
        }

        if (templateId != null && categoryOrder != -1) {
            loadProblemsForCategory(templateId!!, categoryOrder)
        } else {
            Log.e("ProblemViewerFragment", R.string.argumentos_faltan.toString())
        }
    }

    private fun setupRecyclerView() {
        problemAdapter = ProblemAdapter(
            emptyList(),
            onEditClick = { problem ->
                val bundle = Bundle().apply {
                    putString("templateId", templateId)
                    putString("problemId", problem.documentId)
                }
                findNavController().navigate(R.id.action_problemViewerFragment_to_editProblemFragment, bundle)
            },
            onDeleteClick = { problem ->
                deleteProblem(problem)
            }
        )
        binding.recyclerProblems.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = problemAdapter
        }
    }

    private fun deleteProblem(problem: Problem) {
        val imageUrl = problem.urlImagenAdjunta
        if (imageUrl.isNotEmpty()) {
            firestoreRepository.deleteImage(imageUrl) { success, error ->
                if (!success) {
                    Log.w("ProblemViewerFragment", R.string.eliminar_img.toString()+" ${error?.message}")
                    // Opcional: podrías mostrar un Toast aquí, pero por UX es mejor continuar
                }
                // Proceder a eliminar el problema de Firestore independientemente del resultado del borrado de la imagen
                deleteProblemFromFirestore(problem)
            }
        } else {
            // Si no hay imagen, eliminar directamente de Firestore
            deleteProblemFromFirestore(problem)
        }
    }

    private fun deleteProblemFromFirestore(problem: Problem) {
        templateId?.let { tid ->
            problem.documentId?.let { pid ->
                firestoreRepository.deleteProblem(tid, pid) { success, error ->
                    if (success) {
                        Toast.makeText(context, R.string.msg_problema_eliminado.toString() , Toast.LENGTH_SHORT).show()
                        // No es necesario el navigateUp si la lista se actualiza sola
                    } else {
                        Toast.makeText(context, R.string.error_eliminar.toString()+" ${error?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun loadProblemsForCategory(templateId: String, order: Int) {
        problemsListener = firestoreRepository.getProblemsForCategory(
            templateId = templateId,
            categoryOrder = order,
            onResult = { problems ->
                problemAdapter.updateProblems(problems)
            },
            onError = { error ->
                Log.e("ProblemViewerFragment", R.string.error_cargar_problemas.toString(), error)
                Toast.makeText(context, R.string.error_cargar_problemas.toString(), Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        problemsListener?.remove()
        _binding = null
    }
}
