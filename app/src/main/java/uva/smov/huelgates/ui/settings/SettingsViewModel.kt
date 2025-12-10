// /app/src/main/java/uva/smov/huelgates/ui/settings/SettingsViewModel.kt
package uva.smov.huelgates.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.preference.PreferenceManager
import uva.smov.huelgates.ui.SoundManager

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    // Claves para guardar las preferencias
    private companion object {
        const val KEY_MUSIC_ENABLED = "music_enabled"
        const val KEY_SFX_ENABLED = "sfx_enabled"
        const val KEY_MUSIC_VOLUME = "music_volume"
        const val KEY_SFX_VOLUME = "sfx_volume"
    }

    // Instancia de SharedPreferences
    private val prefs = PreferenceManager.getDefaultSharedPreferences(application)

    // LiveData para que el Fragment observe el estado actual de la música
    private val _musicEnabled = MutableLiveData<Boolean>()
    val musicEnabled: LiveData<Boolean> get() = _musicEnabled

    // LiveData para el volumen de la música (0-100)
    private val _musicVolume = MutableLiveData<Int>()
    val musicVolume: LiveData<Int> get() = _musicVolume

    // LiveData para que el Fragment observe el estado de los efectos de sonido
    private val _sfxEnabled = MutableLiveData<Boolean>()
    val sfxEnabled: LiveData<Boolean> get() = _sfxEnabled

    // LiveData para el volumen de los efectos (0-100)
    private val _sfxVolume = MutableLiveData<Int>()
    val sfxVolume: LiveData<Int> get() = _sfxVolume

    init {
        // Cargamos los valores iniciales guardados en el LiveData
        _musicEnabled.value = prefs.getBoolean(KEY_MUSIC_ENABLED, true) // true por defecto
        _musicVolume.value = prefs.getInt(KEY_MUSIC_VOLUME, 50)
        
        _sfxEnabled.value = prefs.getBoolean(KEY_SFX_ENABLED, true)     // true por defecto
        _sfxVolume.value = prefs.getInt(KEY_SFX_VOLUME, 50)
    }

    /**
     * Funcion que el Fragment llamará cuando el usuario cambie la opción de música.
     * Guarda la preferencia y actualiza el estado de la música.
     */
    fun onMusicSettingChanged(isEnabled: Boolean) {
        val current = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
        if (current == isEnabled) return

        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, isEnabled).apply()
        _musicEnabled.value = isEnabled

        // Aplica el cambio a la música en tiempo real
        if (isEnabled) {
            SoundManager.startMusic(getApplication())
        } else {
            SoundManager.pauseMusic()
        }
    }

    fun onMusicVolumeChanged(volume: Int) {
        val current = prefs.getInt(KEY_MUSIC_VOLUME, 50)
        if (current == volume) return

        prefs.edit().putInt(KEY_MUSIC_VOLUME, volume).apply()
        _musicVolume.value = volume
        
        // Actualizar volumen en tiempo real
        SoundManager.updateMusicVolume(getApplication())
    }

    /**
     * Funcion que el Fragment llamará para los efectos de sonido.
     * Solo guarda la preferencia.
     */
    fun onSfxSettingChanged(isEnabled: Boolean) {
        val current = prefs.getBoolean(KEY_SFX_ENABLED, true)
        if (current == isEnabled) return
        
        prefs.edit().putBoolean(KEY_SFX_ENABLED, isEnabled).apply()
        _sfxEnabled.value = isEnabled
    }

    fun onSfxVolumeChanged(volume: Int) {
        val current = prefs.getInt(KEY_SFX_VOLUME, 50)
        if (current == volume) return

        prefs.edit().putInt(KEY_SFX_VOLUME, volume).apply()
        _sfxVolume.value = volume
    }
}
