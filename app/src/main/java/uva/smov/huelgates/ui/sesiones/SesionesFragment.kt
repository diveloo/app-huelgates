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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.FragmentSesionesBinding

class SesionesFragment : Fragment() {

    private var _binding: FragmentSesionesBinding? = null
    private val binding get() = _binding!!

    private lateinit var auth: FirebaseAuth
    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var sesionesAdapter: SesionesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSesionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = Firebase.auth
        firestoreRepository = FirestoreRepository()

        if (auth.currentUser == null) {
            findNavController().navigateUp()
            return
        }

        setupRecyclerView()
        loadTemplates()

        binding.btnNuevaSesion.setOnClickListener {
            Toast.makeText(context, "Crear nueva sesión...", Toast.LENGTH_SHORT).show()
        }

        binding.btnBackSesiones.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        sesionesAdapter = SesionesAdapter(
            templates = emptyList(),
            onEditClick = { template ->
                val bundle = Bundle().apply {
                    putString("templateId", template.templateId)
                    putString("sessionName", template.nombreSesion)
                }
                findNavController().navigate(R.id.action_sesiones_to_problem_list, bundle)
            },
            onActivateClick = { template ->
                toggleSessionActivation(template)
            }
        )
        binding.recyclerSesiones.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = sesionesAdapter
        }
    }

    private fun loadTemplates() {
        val creatorId = auth.currentUser!!.uid
        firestoreRepository.getTemplatesForUser(creatorId,
            onUpdate = { templates ->
                if (_binding == null) return@getTemplatesForUser // Evita el crash si la vista se destruye
                if (templates.isEmpty()) {
                    binding.recyclerSesiones.visibility = View.GONE
                    binding.textNoSesiones.visibility = View.VISIBLE
                } else {
                    binding.recyclerSesiones.visibility = View.VISIBLE
                    binding.textNoSesiones.visibility = View.GONE
                    sesionesAdapter.updateTemplates(templates)
                }
            },
            onError = { error ->
                if (_binding == null) return@getTemplatesForUser // Evita el crash si la vista se destruye
                Log.w("SesionesFragment", "Error escuchando los documentos.", error)
                binding.recyclerSesiones.visibility = View.GONE
                binding.textNoSesiones.text = "Error al cargar las sesiones."
                binding.textNoSesiones.visibility = View.VISIBLE
            }
        )
    }

    private fun toggleSessionActivation(template: Template) {
        firestoreRepository.toggleTemplateActivation(template,
            onSuccess = { newState ->
                val actionText = if (newState) "activada" else "desactivada"
                Toast.makeText(context, "\'${template.nombreSesion}\' ha sido $actionText.", Toast.LENGTH_SHORT).show()
            },
            onFailure = { e ->
                Toast.makeText(context, "Error al actualizar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
