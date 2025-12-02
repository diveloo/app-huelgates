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
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.FragmentSesionesBinding

class SesionesFragment : Fragment() {

    private var _binding: FragmentSesionesBinding? = null
    private val binding get() = _binding!!

    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var sesionesAdapter: SesionesAdapter
    private var templatesListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSesionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestoreRepository = FirestoreRepository()
        setupRecyclerView()

        val userId = Firebase.auth.currentUser?.uid
        if (userId != null) {
            templatesListener = firestoreRepository.getTemplatesForUser(userId, { templates ->
                if (!isAdded) return@getTemplatesForUser
                if (templates.isEmpty()) {
                    binding.recyclerSesiones.visibility = View.GONE
                    binding.textNoSesiones.visibility = View.VISIBLE
                } else {
                    binding.recyclerSesiones.visibility = View.VISIBLE
                    binding.textNoSesiones.visibility = View.GONE
                    sesionesAdapter.updateTemplates(templates)
                }
            }, { error ->
                Log.e("SesionesFragment", "Error al cargar las sesiones", error)
            })
        } else {
            Log.e("SesionesFragment", "No se pudo obtener el ID del usuario actual.")
        }

        binding.btnBackSesiones.setOnClickListener { findNavController().navigateUp() }
        binding.btnNuevaSesion.setOnClickListener { findNavController().navigate(R.id.action_sesiones_to_create_sesion) }
    }

    private fun setupRecyclerView() {
        sesionesAdapter = SesionesAdapter(
            emptyList(),
            onEditClick = { template ->
                val bundle = Bundle().apply {
                    putString("templateId", template.templateId)
                    putString("nombreSesion", template.nombreSesion)
                }
                findNavController().navigate(R.id.action_sesiones_to_problem_list, bundle)
            },
            onActivateClick = { template -> handleActivationToggle(template) },
            onDeleteClick = { template ->
                firestoreRepository.deleteTemplate(template.templateId) { success, error ->
                    if (success) Toast.makeText(context, "Sesión eliminada", Toast.LENGTH_SHORT).show()
                    else Toast.makeText(context, "Error: ${error?.message}", Toast.LENGTH_LONG).show()
                }
            },
            // Lógica de clic en el Trofeo
            onRankingClick = { templateId ->
                // FORMA MANUAL (Funciona siempre)
                val bundle = Bundle().apply {
                    putString("templateId", templateId)
                }
                // Usamos el ID numérico de la acción definido en mobile_navigation.xml
                findNavController().navigate(R.id.action_sesiones_to_stats, bundle)
            }
        )

        binding.recyclerSesiones.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = sesionesAdapter
        }
    }

    private fun handleActivationToggle(template: Template) {
        if (template.activa) {
            firestoreRepository.toggleTemplateActivation(template, {}, { Log.e("SesionesFragment", "Error", it) })
            return
        }

        firestoreRepository.getAllProblemsForTemplateOnce(template.templateId, { problems ->
            if (!isAdded) return@getAllProblemsForTemplateOnce
            val problemsByOrder = problems.groupBy { it.ordenInt }

            val hasMinProblemsOrder1 = (problemsByOrder[1]?.size ?: 0) >= 1
            val hasMinProblemsOrder2 = (problemsByOrder[2]?.size ?: 0) >= 1
            val hasMinProblemsOrder3 = (problemsByOrder[3]?.size ?: 0) >= 1
            val hasMinProblemsOrder4 = (problemsByOrder[4]?.size ?: 0) >= 5
            val hasMinProblemsOrder5 = (problemsByOrder[5]?.size ?: 0) >= 5

            if (hasMinProblemsOrder1 && hasMinProblemsOrder2 && hasMinProblemsOrder3 && hasMinProblemsOrder4 && hasMinProblemsOrder5) {
                firestoreRepository.toggleTemplateActivation(template, {}, { Log.e("SesionesFragment", "Error", it) })
            } else {
                Toast.makeText(context, "La sesión debe tener al menos:\n1 problema de orden 1, 2 y 3.\n5 problemas de orden 4 y 5.", Toast.LENGTH_LONG).show()
            }
        }, { error ->
            if (isAdded) Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        templatesListener?.remove()
        _binding = null
    }
}
