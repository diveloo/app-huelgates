package uva.smov.huelgates.ui.salaPiano.piano

import android.media.SoundPool
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentPianoBinding
import uva.smov.huelgates.ui.GameViewModel

class PianoFragment : Fragment() {

    private var _binding: FragmentPianoBinding? = null
    private val binding get() = _binding!!

    private lateinit var soundPool: SoundPool
    private val soundMap = mutableMapOf<Int, Int>()

    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val viewModel: PianoViewModel by viewModels {
        PianoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initSoundPool()

        viewModel.checkInitialState()
        setupClickListeners()
        setupObservers()
    }

    private fun initSoundPool() {
        try {
            soundPool = SoundPool.Builder().setMaxStreams(5).build()
            val context = requireContext()

            soundMap[0] = soundPool.load(context, R.raw.nota_do, 1)
            soundMap[1] = soundPool.load(context, R.raw.nota_re, 1)
            soundMap[2] = soundPool.load(context, R.raw.nota_mi, 1)
            soundMap[3] = soundPool.load(context, R.raw.nota_fa, 1)
            soundMap[4] = soundPool.load(context, R.raw.nota_sol, 1)
            soundMap[5] = soundPool.load(context, R.raw.nota_la, 1)
            soundMap[6] = soundPool.load(context, R.raw.nota_si, 1)
            soundMap[7] = soundPool.load(context, R.raw.nota_do_alto, 1)
            soundMap[8] = soundPool.load(context, R.raw.nota_re_alto, 1)
            soundMap[9] = soundPool.load(context, R.raw.nota_mi_alto, 1)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupClickListeners() {
        binding.partituraBackground.setOnClickListener { viewModel.onPartituraAreaClicked() }
        binding.btnBackPuzzle.setOnClickListener { viewModel.onClosePuzzleClicked() }
        binding.buttonBackToSala.setOnClickListener { findNavController().popBackStack() }
        binding.btnClear.setOnClickListener { viewModel.onClearClicked() }
        binding.btnOk.setOnClickListener { viewModel.onVerifyClicked() }
        binding.btnHintPuzzle.setOnClickListener { viewModel.onHintClicked() }
        binding.btnShowImage.setOnClickListener { viewModel.onToggleImageClicked() }
        
        // Listener para cerrar la imagen overlay usando el botón X
        binding.btnCloseImageOverlay.setOnClickListener { viewModel.onToggleImageClicked() }

        val botonesMap = mapOf(
            binding.btn0 to 0, binding.btn1 to 1, binding.btn2 to 2, binding.btn3 to 3,
            binding.btn4 to 4, binding.btn5 to 5, binding.btn6 to 6, binding.btn7 to 7,
            binding.btn8 to 8, binding.btn9 to 9
        )

        botonesMap.forEach { (boton, numero) ->
            boton.setOnClickListener { viewModel.onNoteClicked(numero) }
        }
    }

    private fun setupObservers() {
        viewModel.pianoImage.observe(viewLifecycleOwner) { resId ->
            binding.partituraBackground.setImageResource(resId)
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            binding.textEnunciadoPiano.text = enunciado
        }

        viewModel.isPuzzleVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutPuzzlePiano.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonBackToSala.visibility = if (isVisible) View.GONE else View.VISIBLE

            binding.partituraBackground.isClickable = !isVisible
            binding.partituraBackground.isEnabled = !isVisible

            if (isVisible) {
                binding.partituraBackground.setImageResource(R.drawable.piano_partitura)
            } else {
                // Al salir, el ViewModel se encarga de restaurar la imagen correcta.
            }
        }

        viewModel.puzzleDisplayText.observe(viewLifecycleOwner) { text ->
            binding.textDisplayNumeros.text = text
        }

        viewModel.playNoteEvent.observe(viewLifecycleOwner) { noteIndex ->
            noteIndex?.let {
                playLocalSound(it)
                viewModel.onNoteHandled()
            }
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        viewModel.isHintAvailable.observe(viewLifecycleOwner) { isAvailable ->
            binding.btnHintPuzzle.visibility = if (isAvailable) View.VISIBLE else View.GONE
        }

        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            if (!imageUrl.isNullOrEmpty()) {
                binding.btnShowImage.visibility = View.VISIBLE
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.imagenAdjuntaProblema)
            } else {
                binding.btnShowImage.visibility = View.GONE
                binding.imagenAdjuntaProblema.visibility = View.GONE
            }
        }

        viewModel.isImageVisible.observe(viewLifecycleOwner) { isVisible ->
            val hasImage = !viewModel.problemImageUrl.value.isNullOrEmpty()
            if (isVisible && hasImage) {
                binding.imagenAdjuntaProblema.visibility = View.VISIBLE
                binding.btnCloseImageOverlay.visibility = View.VISIBLE
            } else {
                binding.imagenAdjuntaProblema.visibility = View.GONE
                binding.btnCloseImageOverlay.visibility = View.GONE
            }
        }
    }

    private fun playLocalSound(numero: Int) {
        val soundId = soundMap[numero]
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId, 1f, 1f, 0, 0, 1f)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        soundPool.release()
        _binding = null
    }
}