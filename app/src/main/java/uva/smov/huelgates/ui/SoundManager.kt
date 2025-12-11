package uva.smov.huelgates.ui

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.preference.PreferenceManager
import uva.smov.huelgates.R

object SoundManager {

    // --- GESTIÓN DE MÚSICA DE FONDO ---

    private var backgroundMediaPlayer: MediaPlayer? = null
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_MUSIC_VOLUME = "music_volume"
    
    private var narrationPlayer: MediaPlayer? = null

    /**
     * Inicia o reanuda la música de fondo si está habilitada en los ajustes.
     * Es seguro llamar a este método múltiples veces.
     */
    fun startMusic(context: Context) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val isMusicEnabled = prefs.getBoolean(KEY_MUSIC_ENABLED, true)

        if (!isMusicEnabled) {
            pauseMusic() // Nos aseguramos de que esté pausada si se deshabilita
            return
        }

        if (backgroundMediaPlayer == null) {
            backgroundMediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.musica_ambiental)
            backgroundMediaPlayer?.isLooping = true
        }

        // Actualizar volumen siempre antes de start/resume
        val volume = getMusicVolume(context)
        backgroundMediaPlayer?.setVolume(volume, volume)

        if (backgroundMediaPlayer?.isPlaying == false) {
            backgroundMediaPlayer?.start()
        }
    }

    /**
     * Reanuda la música solo si ya fue creada previamente (indicando que el juego ya empezó).
     */
    fun resumeMusicIfStarted(context: Context) {
        if (backgroundMediaPlayer != null) {
            startMusic(context)
        }
    }

    /**
     * Pausa la música de fondo si se estaba reproduciendo.
     */
    fun pauseMusic() {
        if (backgroundMediaPlayer?.isPlaying == true) {
            backgroundMediaPlayer?.pause()
        }
    }

    /**
     * Actualiza el volumen de la música en tiempo real.
     */
    fun updateMusicVolume(context: Context) {
        val volume = getMusicVolume(context)
        backgroundMediaPlayer?.setVolume(volume, volume)
    }

    private fun getMusicVolume(context: Context): Float {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        // Default 50 to match previous hardcoded 0.5f
        val volumeInt = prefs.getInt(KEY_MUSIC_VOLUME, 50)
        return volumeInt / 100f
    }

    /**
     * Libera los recursos de la música de fondo. Crucial al cerrar la app.
     */
    fun releaseMusic() {
        backgroundMediaPlayer?.release()
        backgroundMediaPlayer = null
    }


    // --- GESTIÓN DE EFECTOS DE SONIDO (SFX) ---

    private const val KEY_SFX_ENABLED = "sfx_enabled"
    private const val KEY_SFX_VOLUME = "sfx_volume"

    private fun getSfxVolume(context: Context): Float {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val volumeInt = prefs.getInt(KEY_SFX_VOLUME, 50)
        return volumeInt / 100f
    }

    /**
     * Reproduce un efecto de sonido corto si están habilitados en los ajustes.
     *
     * @param context El contexto de la aplicación.
     * @param soundResId El ID del recurso de sonido en `res/raw` (ej. R.raw.footsteps).
     */
    fun playSound(context: Context, @RawRes soundResId: Int) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val areSfxEnabled = prefs.getBoolean(KEY_SFX_ENABLED, true)

        if (!areSfxEnabled) {
            return // No hacer nada si los SFX están desactivados
        }

        try {
            // Crea una instancia de MediaPlayer solo para este sonido
            val sfxPlayer = MediaPlayer.create(context, soundResId)
            
            val volume = getSfxVolume(context)
            sfxPlayer.setVolume(volume, volume)
            
            // Libera los recursos automáticamente cuando el sonido termina
            sfxPlayer.setOnCompletionListener { player ->
                player.release()
            }
            sfxPlayer.start()
        } catch (e: Exception) {
            // Opcional: registrar el error si el recurso no se encuentra
            e.printStackTrace()
        }
    }
    
    /**
     * Reproduce una narración.
     * @param onComplete Función opcional que se ejecuta cuando el audio termina.
     */
    fun playNarration(context: Context, @RawRes soundResId: Int, onComplete: (() -> Unit)? = null) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val isEnabled = prefs.getBoolean(KEY_SFX_ENABLED, true)

        if (!isEnabled) return

        stopNarration() // Detener anterior

        try {
            narrationPlayer = MediaPlayer.create(context, soundResId)
            
            val volume = getSfxVolume(context)
            narrationPlayer?.setVolume(volume, volume)

            narrationPlayer?.setOnCompletionListener {
                releaseNarration()
                // EJECUTAR LA ACCIÓN DE FINALIZACIÓN (ej. parar video)
                onComplete?.invoke()
            }
            narrationPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Detiene la narración actual. Útil al salir del Fragment.
     */
    fun stopNarration() {
        if (narrationPlayer?.isPlaying == true) {
            narrationPlayer?.stop()
        }
        releaseNarration()
    }

    private fun releaseNarration() {
        narrationPlayer?.release()
        narrationPlayer = null
    }

    fun isNarrationPlaying(): Boolean {
        return narrationPlayer?.isPlaying == true
    }

}
