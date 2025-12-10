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
    }

    // Instancia de SharedPreferences
    private val prefs = PreferenceManager.getDefaultSharedPreferences(application)

    // LiveData para que el Fragment observe el estado actual de la música
    private val _musicEnabled = MutableLiveData<Boolean>()
    val musicEnabled: LiveData<Boolean> get() = _musicEnabled

    // LiveData para que el Fragment observe el estado de los efectos de sonido
    private val _sfxEnabled = MutableLiveData<Boolean>()
    val sfxEnabled: LiveData<Boolean> get() = _sfxEnabled

    init {
        // Cargamos los valores iniciales guardados en el LiveData
        _musicEnabled.value = prefs.getBoolean(KEY_MUSIC_ENABLED, true) // true por defecto
        _sfxEnabled.value = prefs.getBoolean(KEY_SFX_ENABLED, true)     // true por defecto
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
}
