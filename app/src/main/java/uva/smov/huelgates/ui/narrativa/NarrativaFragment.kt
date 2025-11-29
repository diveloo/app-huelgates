package uva.smov.huelgates.ui.narrativa

import android.net.Uri
import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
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

    // ViewModels y Repositorio
    private val gameViewModel: GameViewModel by activityViewModels()
    private val repository = FirestoreRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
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
            it.alpha = 0.5f
            it.animate().alpha(1f).setDuration(200).start()

            if (SoundManager.isNarrationPlaying()) {
                SoundManager.stopNarration()
                resetUI()
            } else {
                startNarrationAndVideo()
            }
        }
    }

    private fun loadNarrativeText() {
        val templateId = gameViewModel.currentTemplateId.value

        if (templateId == null) {
            Toast.makeText(context, "Error: No se ha podido cargar la información de la aventura.", Toast.LENGTH_LONG).show()
            setFormattedText(50) // Valor por defecto si no hay ID
            return
        }

        repository.getTemplateById(templateId, {
            template ->
                if (template != null) {
                    setFormattedText(template.tiempoLimiteMin)
                } else {
                    Toast.makeText(context, "Error: No se han encontrado los detalles de la aventura.", Toast.LENGTH_LONG).show()
                    setFormattedText(50) // Valor por defecto si el template es nulo
                }
        }, {
            error ->
                Toast.makeText(context, "Error de red: ${error.message}", Toast.LENGTH_LONG).show()
                setFormattedText(50) // Valor por defecto en caso de error de red
        })
    }

    private fun setFormattedText(minutes: Int) {
        val textWithMinutes = getString(R.string.narrativa_introduccion, minutes)
        val formattedText = Html.fromHtml(textWithMinutes, Html.FROM_HTML_MODE_LEGACY)
        binding.narrativeText.text = formattedText
    }

    private fun startNarrationAndVideo() {
        binding.queenImage.visibility = View.INVISIBLE
        binding.queenVideo.visibility = View.VISIBLE

        val videoPath = "android.resource://${requireContext().packageName}/${R.raw.maria_narrando}"
        binding.queenVideo.setVideoURI(Uri.parse(videoPath))

        binding.queenVideo.setOnPreparedListener { mp ->
            mp.isLooping = true
            binding.queenVideo.start()
        }

        SoundManager.playNarration(requireContext(), R.raw.narrativa_maria) {
            resetUI()
        }
    }

    private fun resetUI() {
        if (_binding != null) {
            binding.queenVideo.stopPlayback()
            binding.queenVideo.visibility = View.GONE
            binding.queenImage.visibility = View.VISIBLE
        }
    }

    override fun onPause() {
        super.onPause()
        SoundManager.stopNarration()
        if (_binding != null) {
            binding.queenVideo.stopPlayback()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        SoundManager.stopNarration()
        _binding = null
    }
}