package uva.smov.huelgates.ui.salaCapitular.armarioIzq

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
import uva.smov.huelgates.databinding.FragmentArmarioIzqAbiertoBinding // Asegúrate de que este nombre coincida con tu XML
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ArmarioIzqAbiertoFragment : Fragment() {

    private var _binding: FragmentArmarioIzqAbiertoBinding? = null
    private val binding get() = _binding!!

    private val gameViewModel: GameViewModel by activityViewModels()
    private val viewModel: ArmarioIzqViewModel by viewModels {
        ArmarioIzqViewModelFactory(gameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioIzqAbiertoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Importante: Chequear el estado inicial cada vez que entramos
        viewModel.checkInitialState()

        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        // 1. Botón volver atrás
        binding.buttonBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // 2. Área invisible para interactuar con el cofre
        binding.buttonClickCofre.setOnClickListener {
            viewModel.onCofreClicked()
        }

        // 3. Botón cerrar Quiz (X)
        binding.btnCerrarQuiz.setOnClickListener {
            viewModel.onCloseQuizClicked()
        }

        // 4. Opciones del Quiz
        binding.btnOption1.setOnClickListener { viewModel.onAnswerSelected(0) }
        binding.btnOption2.setOnClickListener { viewModel.onAnswerSelected(1) }
        binding.btnOption3.setOnClickListener { viewModel.onAnswerSelected(2) }
        binding.btnOption4.setOnClickListener { viewModel.onAnswerSelected(3) }

        // ★ NUEVO: Listeners para la Imagen Adjunta
        binding.btnShowImage.setOnClickListener { viewModel.onToggleImageClicked() }
        binding.btnCloseImageOverlay.setOnClickListener { viewModel.onToggleImageClicked() }
    }

    private fun setupObservers() {
        // 1. Fondo del armario (Cerrado, Abierto, Vacío)
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.armarioBackground.setImageResource(resId)
        }

        // 2. Visibilidad de botones principales
        viewModel.isBackVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonBack.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        // 3. Visibilidad del contenedor del Quiz
        viewModel.isQuizVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.layoutQuizContainer.visibility = if (isVisible) View.VISIBLE else View.GONE

            if (isVisible) {
                // Si el quiz está visible, comprobamos si hay imagen para mostrar el botón "ojo"
                if (!viewModel.problemImageUrl.value.isNullOrEmpty()) {
                    binding.btnShowImage.visibility = View.VISIBLE
                } else {
                    binding.btnShowImage.visibility = View.GONE
                }
            } else {
                // Si el quiz se cierra, el botón "ojo" también
                binding.btnShowImage.visibility = View.GONE
            }
        }

        // 4. Datos del Quiz (Pregunta y Progreso)
        viewModel.currentQuestion.observe(viewLifecycleOwner) { question ->
            binding.textQuizQuestion.text = question.text

            // Asignar texto a botones
            val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
            // Resetear visibilidad
            buttons.forEach { it.visibility = View.GONE }

            // Mostrar solo las opciones necesarias
            question.options.forEachIndexed { index, text ->
                if (index < buttons.size) {
                    buttons[index].text = text
                    buttons[index].visibility = View.VISIBLE
                }
            }
        }

        viewModel.progressText.observe(viewLifecycleOwner) { progress ->
            binding.textQuizProgress.text = progress
        }

        // ★ NUEVO: Observer de la URL de la imagen
        viewModel.problemImageUrl.observe(viewLifecycleOwner) { imageUrl ->
            if (!imageUrl.isNullOrEmpty()) {
                // Cargar imagen con Glide en el overlay (aunque esté oculto)
                Glide.with(this)
                    .load(imageUrl)
                    .into(binding.imagenAdjuntaProblema)

                // Si el quiz ya estaba abierto, mostrar el botón
                if (viewModel.isQuizVisible.value == true) {
                    binding.btnShowImage.visibility = View.VISIBLE
                }
            } else {
                binding.btnShowImage.visibility = View.GONE
            }
        }

        // ★ NUEVO: Observer para mostrar/ocultar el Overlay grande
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

        // Mensajes y Sonidos
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        viewModel.soundEvent.observe(viewLifecycleOwner) { soundRes ->
            soundRes?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
