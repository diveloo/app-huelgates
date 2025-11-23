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

        // Inicializar sonidos de forma segura
        initSoundPool()

        viewModel.checkInitialState()
        setupClickListeners()
        setupObservers()
    }

    private fun initSoundPool() {
        // Usamos un bloque try-catch por si falla la carga de recursos
        try {
            soundPool = SoundPool.Builder().setMaxStreams(5).build()
            val context = requireContext() // Usar requireContext() para evitar nulos

            // Asegúrate de que estos archivos existen en res/raw/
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
            e.printStackTrace() // Ver en Logcat si falla
        }
    }

    private fun setupClickListeners() {
        // CLICK EN EL ATRIL (Aquí es donde te fallaba)
        // Asegúrate de que 'partituraBackground' existe en tu fragment_piano.xml
        binding.partituraBackground.setOnClickListener {
            viewModel.onPartituraAreaClicked()
        }

        binding.btnCerrarPuzle.setOnClickListener { viewModel.onClosePuzzleClicked() }
        binding.buttonBackToSala.setOnClickListener { findNavController().popBackStack() }
        binding.btnClear.setOnClickListener { viewModel.onClearClicked() }
        binding.btnOk.setOnClickListener { viewModel.onVerifyClicked() }

        // Mapeo de teclas (Asegúrate que los IDs btn0...btn9 existen en tu XML)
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
            // Si la imagen no existe, esto podría dar error, verifica que resId sea válido
            binding.partituraBackground.setImageResource(resId)
        }

        viewModel.problemEnunciado.observe(viewLifecycleOwner) { enunciado ->
            // Actualizamos el TextView dentro del ScrollView
            binding.textEnunciadoPiano.text = enunciado
        }

        viewModel.isPuzzleVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutPuzzlePiano.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonBackToSala.visibility = if (isVisible) View.GONE else View.VISIBLE

            binding.partituraBackground.isClickable = !isVisible
            binding.partituraBackground.isEnabled = !isVisible

            if (isVisible) {
                // Al entrar al puzle, ponemos la imagen de la partitura en primer plano (zoom)
                // Asegúrate de que R.drawable.partitura_piano es la imagen correcta del zoom
                binding.partituraBackground.setImageResource(R.drawable.piano_partitura)
            } else {
                // Al salir, el ViewModel ya se encarga de restaurar la imagen correcta (con/sin partitura)
                // mediante el observer de 'pianoImage', así que aquí no tocamos nada o dejamos que fluya.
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
                // Usamos requireContext() para asegurar que hay contexto válido
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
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
