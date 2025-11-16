package uva.smov.huelgates.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSettingsBinding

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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
