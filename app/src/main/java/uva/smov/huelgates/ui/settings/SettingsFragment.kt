package uva.smov.huelgates.ui.settings

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSettingsBinding
import java.util.Locale

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    // Inicializa el ViewModel usando la delegación de KTX
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupLanguageSpinner()
        setupObservers()
        setupListeners()
    }

    /**
     * Configura los observadores que reaccionan a los cambios en el ViewModel
     * y actualizan la UI.
     */
    private fun setupObservers() {
        // Observa el LiveData de la música
        viewModel.musicEnabled.observe(viewLifecycleOwner) { isEnabled ->
            // Actualiza el switch solo si su estado es diferente, para evitar bucles infinitos.
            if (binding.switchMusic.isChecked != isEnabled) {
                binding.switchMusic.isChecked = isEnabled
            }
        }

        // Observa el LiveData de los efectos de sonido
        viewModel.sfxEnabled.observe(viewLifecycleOwner) { isEnabled ->
            if (binding.switchSfx.isChecked != isEnabled) {
                binding.switchSfx.isChecked = isEnabled
            }
        }
    }

    /**
     * Configura los listeners que notifican al ViewModel sobre las interacciones del usuario.
     */
    private fun setupListeners() {
        binding.switchMusic.setOnCheckedChangeListener { _, isChecked ->
            viewModel.onMusicSettingChanged(isChecked)
        }

        binding.switchSfx.setOnCheckedChangeListener { _, isChecked ->
            viewModel.onSfxSettingChanged(isChecked)
        }
    }

    private fun setupLanguageSpinner() {
        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            languages
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.languageSpinner.adapter = adapter

        // Seleccionar el idioma actual
        val currentLang = Locale.getDefault().language
        val index = when (currentLang) {
            "en" -> 1
            "fr" -> 2
            else -> 0 // "es" por defecto
        }
        binding.languageSpinner.setSelection(index)

        binding.languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedLang = when (position) {
                    1 -> "en"
                    2 -> "fr"
                    else -> "es"
                }

                // Solo cambiamos si el idioma seleccionado es diferente al actual
                if (selectedLang != Locale.getDefault().language) {
                    setLocale(selectedLang)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setLocale(language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        
        // Actualizamos la configuración del contexto de la aplicación para que afecte a toda la app
        requireContext().createConfigurationContext(config)
        resources.updateConfiguration(config, resources.displayMetrics)
        requireContext().applicationContext.resources.updateConfiguration(config, resources.displayMetrics)
        
        // Recrear la actividad para aplicar los cambios
        requireActivity().recreate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
