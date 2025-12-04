package uva.smov.huelgates.ui.narrativa

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.view.LayoutInflater
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.data.FirestoreRepository
import uva.smov.huelgates.databinding.FragmentNarrativaBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class NarrativaFragment : Fragment() {

    private var _binding: FragmentNarrativaBinding? = null
    private val binding get() = _binding!!

    private val gameViewModel: GameViewModel by activityViewModels()
    private val repository = FirestoreRepository()

    // --- SISTEMA DE DOBLE BUFFER AVANZADO ---
    private var player1: MediaPlayer? = null
    private var player2: MediaPlayer? = null

    // 1 o 2
    private var activePlayerIndex = 1

    private var videoDuration = 0L

    // TIEMPOS DE SINCRONIZACIÓN
    // 1. Tiempo antes del final para ARRANCAR el siguiente video (oculto)
    // Esto da tiempo al motor a decodificar y empezar a pintar frames
    private val PRE_START_TIME = 1000L

    // 2. Tiempo antes del final para hacer el CRUCE visual
    private val CROSSFADE_TIME = 400L

    // Bandera para no repetir la acción de pre-arranque en el mismo ciclo
    private var nextPlayerPrepared = false
    // Bandera para no repetir el cruce en el mismo ciclo
    private var crossfadeDone = false

    private val loopHandler = Handler(Looper.getMainLooper())
    private val checkTimeRunnable = object : Runnable {
        override fun run() {
            checkLoopLogic()
            loopHandler.postDelayed(this, 30) // Check rápido (30ms)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNarrativaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadNarrativeText()
        setupListeners()
    }

    private fun setupListeners() {
        binding.continueButton.setOnClickListener {
            SoundManager.stopNarration()
            findNavController().navigate(R.id.action_narrativa_to_crearEquipo)
        }
        binding.soundIcon.setOnClickListener {
            it.animate().alpha(0.5f).setDuration(100).withEndAction { it.animate().alpha(1f).start() }.start()
            if (SoundManager.isNarrationPlaying()) {
                SoundManager.stopNarration()
                resetUI()
            } else {
                startNarrationAndVideo()
            }
        }
    }

    private fun loadNarrativeText() {
        // (Sin cambios en esta función)
        val templateId = gameViewModel.currentTemplateId.value
        if (templateId == null) {
            setFormattedText(50)
            Toast.makeText(context, R.string.error_loading_narrative, Toast.LENGTH_SHORT).show()
            return
        }
        repository.getTemplateById(
            templateId,
            { t -> setFormattedText(t?.tiempoLimiteMin ?: 50) },
            {
                setFormattedText(50)
                Toast.makeText(context, R.string.error_loading_narrative, Toast.LENGTH_SHORT).show()
            })
    }

    private fun setFormattedText(minutes: Int) {
        val textWithMinutes = getString(R.string.narrativa_introduccion, minutes)
        binding.narrativeText.text = Html.fromHtml(textWithMinutes, Html.FROM_HTML_MODE_LEGACY)
    }

    // --- VIDEO LOGIC ---

    private fun startNarrationAndVideo() {
        binding.queenImage.visibility = View.VISIBLE

        // Inicializamos ambos players
        setupTextureView(binding.queenVideoTexture1, 1)
        setupTextureView(binding.queenVideoTexture2, 2)

        SoundManager.playNarration(requireContext(), R.raw.narrativa_maria) {
            resetUI()
        }
    }

    private fun setupTextureView(textureView: TextureView, playerIndex: Int) {
        textureView.alpha = 0f
        textureView.visibility = View.VISIBLE

        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, w: Int, h: Int) {
                initPlayer(Surface(surface), playerIndex)
            }
            override fun onSurfaceTextureSizeChanged(s: SurfaceTexture, w: Int, h: Int) {}
            override fun onSurfaceTextureDestroyed(s: SurfaceTexture): Boolean { return true }
            override fun onSurfaceTextureUpdated(s: SurfaceTexture) {}
        }

        if (textureView.isAvailable) {
            initPlayer(Surface(textureView.surfaceTexture), playerIndex)
        }
    }

    private fun initPlayer(surface: Surface, index: Int) {
        try {
            val mp = MediaPlayer()
            val uri = Uri.parse("android.resource://${requireContext().packageName}/${R.raw.maria_narrando}")
            mp.setDataSource(requireContext(), uri)
            mp.setSurface(surface)
            mp.setVolume(0f, 0f)
            mp.isLooping = false // Loop manual

            mp.prepareAsync()
            mp.setOnPreparedListener { m ->
                if (index == 1) {
                    player1 = m
                    videoDuration = m.duration.toLong()
                    startFirstPlay()
                } else {
                    player2 = m
                    // Player 2 listo y esperando en frame 0
                }
            }
            mp.setOnErrorListener { _, _, _ -> true }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun startFirstPlay() {
        if (player1 == null) return

        player1?.start()
        // Fade in inicial
        binding.queenVideoTexture1.animate().alpha(1f).setDuration(300).start()

        activePlayerIndex = 1
        nextPlayerPrepared = false
        crossfadeDone = false

        loopHandler.removeCallbacks(checkTimeRunnable)
        loopHandler.post(checkTimeRunnable)
    }

    /**
     * Comprueba constantemente el tiempo para coordinar el loop perfecto.
     */
    private fun checkLoopLogic() {
        val activeMP = if (activePlayerIndex == 1) player1 else player2
        val nextMP = if (activePlayerIndex == 1) player2 else player1

        val activeView = if (activePlayerIndex == 1) binding.queenVideoTexture1 else binding.queenVideoTexture2
        val nextView = if (activePlayerIndex == 1) binding.queenVideoTexture2 else binding.queenVideoTexture1

        if (activeMP != null && activeMP.isPlaying) {
            val currentPos = activeMP.currentPosition.toLong()
            val timeLeft = videoDuration - currentPos

            // 1. FASE DE PRE-ARRANQUE (Ej: falta 1 segundo)
            // Arrancamos el siguiente video (oculto) para que coja inercia.
            if (timeLeft <= PRE_START_TIME && !nextPlayerPrepared && nextMP != null) {
                try {
                    if (nextMP.isPlaying) nextMP.pause()
                    nextMP.seekTo(0)
                    nextMP.start() // ¡ARRANCA AHORA AUNQUE ESTÉ INVISIBLE!
                    nextPlayerPrepared = true
                } catch (e: Exception) { e.printStackTrace() }
            }

            // 2. FASE DE CROSSFADE (Ej: faltan 0.4 segundos)
            // Ahora que el video nuevo ya lleva ~600ms corriendo invisible, hacemos el cambio.
            if (timeLeft <= CROSSFADE_TIME && !crossfadeDone) {

                // Hacemos visible el nuevo (que ya se mueve)
                nextView.animate().alpha(1f).setDuration(CROSSFADE_TIME).start()

                // Ocultamos el viejo
                activeView.animate().alpha(0f).setDuration(CROSSFADE_TIME).withEndAction {
                    // Cuando termine de ocultarse, lo paramos para ahorrar CPU
                    try { activeMP.pause() } catch (e: Exception){}
                }.start()

                // Cambiamos índices
                activePlayerIndex = if (activePlayerIndex == 1) 2 else 1

                // Reseteamos banderas para el siguiente ciclo
                nextPlayerPrepared = false
                crossfadeDone = true // Bloqueamos hasta que reinicie el ciclo

                // Pequeño delay para permitir que las banderas se reseteen lógicamente
                // en el siguiente 'run' cuando detecte que el NUEVO activo tiene mucho tiempo por delante.
                loopHandler.postDelayed({ crossfadeDone = false }, CROSSFADE_TIME + 200)
            }
        }
    }

    private fun releasePlayers() {
        loopHandler.removeCallbacks(checkTimeRunnable)
        try {
            player1?.stop(); player1?.release(); player1 = null
            player2?.stop(); player2?.release(); player2 = null
        } catch (e: Exception) { }
    }

    private fun resetUI() {
        if (_binding != null) {
            binding.queenVideoTexture1.animate().alpha(0f).setDuration(300).start()
            binding.queenVideoTexture2.animate().alpha(0f).setDuration(300)
                .withEndAction {
                    releasePlayers()
                    binding.queenVideoTexture1.visibility = View.GONE
                    binding.queenVideoTexture2.visibility = View.GONE
                }.start()
            binding.queenImage.visibility = View.VISIBLE
        }
    }

    override fun onPause() {
        super.onPause()
        SoundManager.stopNarration()
        releasePlayers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        releasePlayers()
        _binding = null
    }
}
