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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.FragmentSesionesBinding

class SesionesFragment : Fragment() {

    private var _binding: FragmentSesionesBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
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

        db = Firebase.firestore
        auth = Firebase.auth

        if (auth.currentUser == null) {
            findNavController().navigateUp()
            return
        }

        setupRecyclerView()
        loadTemplatesFromFirestore()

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
                Toast.makeText(context, "Editar: ${template.nombreSesion}", Toast.LENGTH_SHORT).show()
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

    private fun loadTemplatesFromFirestore() {
        val creatorId = auth.currentUser!!.uid

        db.collection("Templates")
            .whereEqualTo("creadorId", creatorId)
            .orderBy("fechaCreacion", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("SesionesFragment", "Error escuchando los documentos.", error)
                    binding.recyclerSesiones.visibility = View.GONE
                    binding.textNoSesiones.text = "Error al cargar las sesiones."
                    binding.textNoSesiones.visibility = View.VISIBLE
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val templates = snapshot.toObjects(Template::class.java)
                    if (templates.isEmpty()) {
                        // Si no hay templates, muestra el texto y oculta la lista
                        binding.recyclerSesiones.visibility = View.GONE
                        binding.textNoSesiones.visibility = View.VISIBLE
                    } else {
                        // Si hay templates, muestra la lista y oculta el texto
                        binding.recyclerSesiones.visibility = View.VISIBLE
                        binding.textNoSesiones.visibility = View.GONE
                        sesionesAdapter.updateTemplates(templates)
                    }
                }
            }
    }

    private fun toggleSessionActivation(template: Template) {
        val docRef = db.collection("Templates").document(template.templateId)
        val newState = !template.activa

        docRef.update("activa", newState)
            .addOnSuccessListener {
                val actionText = if (newState) "activada" else "desactivada"
                Toast.makeText(context, "'${template.nombreSesion}' ha sido $actionText.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Error al actualizar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
