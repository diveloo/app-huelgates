package uva.smov.huelgates.ui.narrativa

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
import android.net.Uri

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
            // Opcional: Detener la narración al cambiar de pantalla
            SoundManager.stopNarration()
            findNavController().navigate(R.id.action_narrativa_to_crearEquipo)
        }

        binding.soundIcon.setOnClickListener {
            // Efecto visual al pulsar
            it.alpha = 0.5f
            it.animate().alpha(1f).setDuration(200).start()

            if (SoundManager.isNarrationPlaying()) {
                // --- CASO 1: ESTÁ SONANDO -> DETENER TODO ---
                SoundManager.stopNarration() // Esto detiene el audio
                resetUI() // Esto detiene el video y vuelve a la imagen estática

                // Opcional: Cambiar icono a "Play" si estuvieras usando iconos distintos
                // binding.soundIcon.setImageResource(R.drawable.ic_play)
            } else {
                // --- CASO 2: ESTÁ PARADO -> EMPEZAR TODO ---

                // 1. UI Video
                binding.queenImage.visibility = View.INVISIBLE
                binding.queenVideo.visibility = View.VISIBLE

                val videoPath =
                    "android.resource://" + requireContext().packageName + "/" + R.raw.maria_narrando
                binding.queenVideo.setVideoURI(Uri.parse(videoPath))

                binding.queenVideo.setOnPreparedListener { mp ->
                    mp.isLooping = true
                    binding.queenVideo.start()
                }

                // 2. Audio
                SoundManager.playNarration(requireContext(), R.raw.narrativa_maria) {
                    resetUI() // Callback al terminar
                }

                // Opcional: Cambiar icono a "Stop"
                // binding.soundIcon.setImageResource(R.drawable.ic_stop)
            }
        }
    }

    // Método auxiliar para volver al estado original
    private fun resetUI() {
        // Verificamos que el binding no sea nulo (por si el usuario salió de la pantalla)
        if (_binding != null) {
            binding.queenVideo.stopPlayback()
            binding.queenVideo.visibility = View.GONE
            binding.queenImage.visibility = View.VISIBLE
        }
    }

    override fun onPause() {
        super.onPause()
        SoundManager.stopNarration()
        // Asegurarse de parar el video si salimos
        if (_binding != null) {
            binding.queenVideo.stopPlayback()
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        // Aseguramos limpieza de recursos
        SoundManager.stopNarration()
        _binding = null
    }
}
