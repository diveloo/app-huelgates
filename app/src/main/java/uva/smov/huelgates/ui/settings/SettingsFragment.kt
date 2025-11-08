package uva.smov.huelgates.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter

import androidx.fragment.app.Fragment
import uva.smov.huelgates.databinding.FragmentSettingsBinding
import uva.smov.huelgates.R

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        // --- CONFIGURACIÓN DEL SPINNER ---

        val languageSpinner = binding.languageSpinner

        // 1. Usa el array de idiomas simple (SIN el texto de placeholder)
        val languages = resources.getStringArray(R.array.languages) // Asume que tienes un array con este nombre

        // 2. Crea un ArrayAdapter estándar
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item, // Layout para el ítem seleccionado
            languages
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) // Layout para el desplegable

        languageSpinner.adapter = adapter

        // --- FIN DE LA CONFIGURACIÓN DEL SPINNER ---

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}