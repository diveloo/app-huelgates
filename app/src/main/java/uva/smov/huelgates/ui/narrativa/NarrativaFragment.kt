package uva.smov.huelgates.ui.narrativa

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentNarrativaBinding
import uva.smov.huelgates.ui.SoundManager

class NarrativaFragment : Fragment() {

    private var _binding: FragmentNarrativaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNarrativaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- LÓGICA PARA MOSTRAR EL TEXTO CON FORMATO ---
        val textoConEtiquetasHtml = getString(R.string.narrativa_introduccion)
        val textoFormateado = Html.fromHtml(textoConEtiquetasHtml, Html.FROM_HTML_MODE_LEGACY)
        binding.narrativeText.text = textoFormateado

        // --- LÓGICA DEL BOTÓN "CONTINUAR" ---
        binding.continueButton.setOnClickListener {
            SoundManager.stopNarration()
            findNavController().navigate(R.id.action_narrativa_to_crearEquipo)
        }

        binding.soundIcon.setOnClickListener {
            // Efecto visual al pulsar el icono
            it.alpha = 0.5f
            it.animate().alpha(1f).setDuration(200).start()

            if (SoundManager.isNarrationPlaying()) {
                // --- CASO 1: DETENER ---
                SoundManager.stopNarration()
                resetUI()
            } else {
                // --- CASO 2: INICIAR (Sin flash negro) ---

                // 1. Preparamos el VideoView
                // TRUCO: Ponemos la misma imagen de fondo al VideoView para tapar el agujero negro inicial
                binding.queenVideo.setBackgroundResource(R.drawable.maria3)
                binding.queenVideo.visibility = View.VISIBLE

                // 2. Aseguramos que la imagen estática de encima esté visible y opaca
                binding.queenImage.visibility = View.VISIBLE
                binding.queenImage.alpha = 1f

                val videoPath = "android.resource://" + requireContext().packageName + "/" + R.raw.maria_narrando
                binding.queenVideo.setVideoURI(Uri.parse(videoPath))

                binding.queenVideo.setOnPreparedListener { mp ->
                    mp.isLooping = true

                    // 3. CLAVE: Detectar cuándo se pinta el primer frame real
                    mp.setOnInfoListener { _, what, _ ->
                        if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {

                            // El video ya se ve. Quitamos el fondo temporal del VideoView
                            binding.queenVideo.background = null

                            // Desvanecemos la imagen estática superior suavemente
                            binding.queenImage.animate()
                                .alpha(0f)
                                .setDuration(300)
                                .withEndAction {
                                    if (_binding != null) {
                                        binding.queenImage.visibility = View.GONE
                                    }
                                }
                                .start()
                            return@setOnInfoListener true
                        }
                        false
                    }

                    binding.queenVideo.start()
                }

                // 4. Iniciar Audio
                SoundManager.playNarration(requireContext(), R.raw.narrativa_maria) {
                    resetUI() // Callback al terminar el audio
                }
            }
        }
    }

    // Método auxiliar para volver al estado original
    private fun resetUI() {
        if (_binding != null) {
            binding.queenVideo.stopPlayback()
            binding.queenVideo.visibility = View.GONE

            // Limpiamos fondo por si acaso
            binding.queenVideo.background = null

            // Restauramos la imagen estática
            binding.queenImage.visibility = View.VISIBLE
            binding.queenImage.alpha = 1f // Importante: restaurar opacidad
            binding.queenImage.animate().cancel()
        }
    }

    override fun onPause() {
        super.onPause()
        SoundManager.stopNarration()
        if (_binding != null) {
            resetUI() // Usamos resetUI para asegurar que todo queda limpio
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        SoundManager.stopNarration()
        _binding = null
    }
}
