package uva.smov.huelgates.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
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

        setupObservers()
        // Los listeners se configuran dentro de los observadores para evitar conflictos de estado inicial
    }

    /**
     * Configura los observadores que reaccionan a los cambios en el ViewModel
     * y actualizan la UI. También configura los listeners para evitar bucles.
     */
    private fun setupObservers() {
        // Observa el LiveData de la música (switch)
        viewModel.musicEnabled.observe(viewLifecycleOwner) { isEnabled ->
            binding.switchMusic.setOnCheckedChangeListener(null)
            
            if (binding.switchMusic.isChecked != isEnabled) {
                binding.switchMusic.isChecked = isEnabled
            }
            // Habilitar/Deshabilitar slider según el switch
            binding.sliderMusicVolume.isEnabled = isEnabled
            
            binding.switchMusic.setOnCheckedChangeListener { _, isChecked ->
                viewModel.onMusicSettingChanged(isChecked)
            }
        }

        // Observa el LiveData del volumen de música (slider)
        viewModel.musicVolume.observe(viewLifecycleOwner) { volume ->
            binding.sliderMusicVolume.clearOnChangeListeners()
            
            if (binding.sliderMusicVolume.value.toInt() != volume) {
                binding.sliderMusicVolume.value = volume.toFloat()
            }
            
            binding.sliderMusicVolume.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    viewModel.onMusicVolumeChanged(value.toInt())
                }
            }
        }

        // Observa el LiveData de los efectos de sonido (switch)
        viewModel.sfxEnabled.observe(viewLifecycleOwner) { isEnabled ->
            binding.switchSfx.setOnCheckedChangeListener(null)
            
            if (binding.switchSfx.isChecked != isEnabled) {
                binding.switchSfx.isChecked = isEnabled
            }
            // Habilitar/Deshabilitar slider según el switch
            binding.sliderSfxVolume.isEnabled = isEnabled
            
            binding.switchSfx.setOnCheckedChangeListener { _, isChecked ->
                viewModel.onSfxSettingChanged(isChecked)
            }
        }

        // Observa el LiveData del volumen de efectos (slider)
        viewModel.sfxVolume.observe(viewLifecycleOwner) { volume ->
            binding.sliderSfxVolume.clearOnChangeListeners()

            if (binding.sliderSfxVolume.value.toInt() != volume) {
                binding.sliderSfxVolume.value = volume.toFloat()
            }

            binding.sliderSfxVolume.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    viewModel.onSfxVolumeChanged(value.toInt())
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
