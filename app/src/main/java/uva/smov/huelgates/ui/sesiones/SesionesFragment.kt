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
            templatesListener = firestoreRepository.getTemplatesForUser(userId, {
                templates ->
                if (!isAdded) return@getTemplatesForUser // Evita el crash
                if (templates.isEmpty()) {
                    binding.recyclerSesiones.visibility = View.GONE
                    binding.textNoSesiones.visibility = View.VISIBLE
                } else {
                    binding.recyclerSesiones.visibility = View.VISIBLE
                    binding.textNoSesiones.visibility = View.GONE
                    sesionesAdapter.updateTemplates(templates)
                }
            }, {
                error ->
                Log.e("SesionesFragment", "Error al cargar las sesiones", error)
            })
        } else {
            Log.e("SesionesFragment", "No se pudo obtener el ID del usuario actual.")
        }

        binding.btnBackSesiones.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnNuevaSesion.setOnClickListener {
            findNavController().navigate(R.id.action_sesiones_to_create_sesion)
        }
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
            onActivateClick = { template ->
                handleActivationToggle(template)
            },
            onDeleteClick = { template ->
                firestoreRepository.deleteTemplate(template.templateId) { success, error ->
                    if (success) {
                        Toast.makeText(context, getString(R.string.session_deleted), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Error al eliminar la sesión: ${error?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onRankingClick = { templateId ->
                // Navegar a la pantalla de ranking global (historial) para esta sesión
                val bundle = Bundle().apply {
                    putString("templateId", templateId)
                }
                // Asegúrate de que esta acción existe en tu nav_graph
                // Si no tienes una pantalla específica para "Historial de Ranking", podrías reusar StatsFragment
                // o crear un nuevo RankingHistorialFragment.
                // Por ahora asumiremos que vas a stats
                findNavController().navigate(R.id.action_sesiones_to_stats, bundle)
            }
        )

        binding.recyclerSesiones.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = sesionesAdapter
        }
    }

    private fun handleActivationToggle(template: Template) {
        // Si la sesión ya está activa, la desactivamos sin comprobaciones
        if (template.activa) {
            firestoreRepository.toggleTemplateActivation(template, {},
                { error -> Log.e("SesionesFragment", "Error al desactivar", error) })
            return
        }

        // Si se va a activar, comprobamos que esté completa
        firestoreRepository.getAllProblemsForTemplateOnce(template.templateId, { problems ->
            if (!isAdded) return@getAllProblemsForTemplateOnce

            val problemsByOrder = problems.groupBy { it.ordenInt }
            val hasMinProblemsOrder1 = (problemsByOrder[1]?.size ?: 0) >= 1
            val hasMinProblemsOrder2 = (problemsByOrder[2]?.size ?: 0) >= 1
            val hasMinProblemsOrder3 = (problemsByOrder[3]?.size ?: 0) >= 1
            val hasMinProblemsOrder4 = (problemsByOrder[4]?.size ?: 0) >= 5
            val hasMinProblemsOrder5 = (problemsByOrder[5]?.size ?: 0) >= 5

            if (hasMinProblemsOrder1 && hasMinProblemsOrder2 && hasMinProblemsOrder3 && hasMinProblemsOrder4 && hasMinProblemsOrder5) {
                firestoreRepository.toggleTemplateActivation(template, {}, 
                    { error -> Log.e("SesionesFragment", "Error al activar", error) })
            } else {
                val message = getString(R.string.error_session_requirements)
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }, { error ->
            if (!isAdded) return@getAllProblemsForTemplateOnce
            Toast.makeText(context, "Error al comprobar los problemas: ${error.message}", Toast.LENGTH_LONG).show()
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        templatesListener?.remove() // Cancela la suscripción a los cambios
        _binding = null
    }
}
