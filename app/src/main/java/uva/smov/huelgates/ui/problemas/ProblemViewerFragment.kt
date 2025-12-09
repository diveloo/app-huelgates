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
import com.bumptech.glide.Glide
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

        binding.textTituloProblemViewer.text = categoryName ?: getString(R.string.problemas)


        setupRecyclerView()

        binding.btnBackProblemViewer.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnCloseFullscreenImageViewer.setOnClickListener {
            binding.fullscreenImageContainerViewer.visibility = View.GONE
        }

        if (templateId != null && categoryOrder != -1) {
            loadProblemsForCategory(templateId!!, categoryOrder)
        } else {
            Log.e("ProblemViewerFragment", getString(R.string.argumentos_faltan))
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
            },
            onImageClick = { imageUrl ->
                binding.fullscreenImageContainerViewer.visibility = View.VISIBLE
                Glide.with(this@ProblemViewerFragment)
                    .load(imageUrl)
                    .into(binding.fullscreenImageViewer)
            }
        )
        binding.recyclerProblems.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = problemAdapter
        }
    }

    private fun deleteProblem(problem: Problem) {
        val imageUrl = problem.urlImagenAdjunta
        if (!imageUrl.isNullOrEmpty()) {
            firestoreRepository.deleteImage(imageUrl) { success, error ->
                if (!success) {
                    Log.w("ProblemViewerFragment", getString(R.string.eliminar_img)+" ${error?.message}")
                    // Opcional: podrías mostrar un Toast aquí, pero por UX es mejor continuar
                }
                deleteProblemFromFirestore(problem)
            }
        } else {
            deleteProblemFromFirestore(problem)
        }
    }

    private fun deleteProblemFromFirestore(problem: Problem) {
        templateId?.let { tid ->
            if (problem.documentId.isNotEmpty()) {
                firestoreRepository.deleteProblem(tid, problem.documentId) { success, error ->
                    if (success) {
                        Toast.makeText(context, R.string.msg_problema_eliminado, Toast.LENGTH_SHORT).show()
                        // No es necesario el navigateUp si la lista se actualiza sola
                    } else {
                        Toast.makeText(context, getString(R.string.error_eliminar)+" ${error?.message}", Toast.LENGTH_SHORT).show()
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
                Log.e("ProblemViewerFragment", getString(R.string.error_cargar_problemas), error)
                Toast.makeText(context, R.string.error_cargar_problemas, Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        problemsListener?.remove()
        _binding = null
    }
}
