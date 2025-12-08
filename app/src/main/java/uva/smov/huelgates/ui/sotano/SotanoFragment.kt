package uva.smov.huelgates.ui.sotano

import android.app.AlertDialog // ★ Importante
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
import uva.smov.huelgates.databinding.FragmentSotanoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class SotanoFragment : Fragment() {

    private var _binding: FragmentSotanoBinding? = null
    private val binding get() = _binding!!

    // 1. GameViewModel Compartido
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // 2. ViewModel Local
    private val viewModel: SotanoViewModel by viewModels {
        SotanoViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSotanoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar lógica (¿Oscuro? ¿Interruptor? ¿Luz?)
        viewModel.checkInitialState()

        setupInitialScroll()
        setupClickListeners()
        setupObservers()
    }

    private fun setupInitialScroll() {
        binding.horizontalScrollViewSotano.post {
            val imageWidth = binding.sotanoBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewSotano.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewSotano.scrollTo(scrollTo, 0)
            }
        }
    }

    private fun setupClickListeners() {
        // 1. Interruptor
        binding.clickAreaInterruptor.setOnClickListener {
            viewModel.onInterruptorClicked()
        }

        // 2. Cofre
        binding.clickAreaCofre.setOnClickListener {
            viewModel.onCofreClicked()
        }

        // 3. Volver
        binding.buttonBackToPasilloFromSotano.setOnClickListener {
            viewModel.onBackClicked()
        }

        // 4. Click general en la imagen de fondo (para feedback si está oscuro)
        binding.sotanoBackgroundImage.setOnClickListener {
            viewModel.onScreenClickedEnOscuridad()
        }

        // ★ 5. Listener para el botón de pista
        binding.btnHintSotano.setOnClickListener {
            viewModel.onHintRequested()
            showHintDialog()
        }
    }

    // ★ Función para mostrar el diálogo de pista
    private fun showHintDialog() {
        val hintResId = viewModel.hintText.value
        val currentHint = if (hintResId != null) getString(hintResId) else getString(R.string.no_hay_pistas)

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.pista))
            .setIcon(R.drawable.ic_pista)
            .setMessage(currentHint)
            .setPositiveButton(getString(R.string.entendido)) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun setupObservers() {
        // A. Imagen de Fondo
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.sotanoBackgroundImage.setImageResource(resId)
        }

        // B. Estado Interruptor
        viewModel.isInterruptorEnabled.observe(viewLifecycleOwner) { isEnabled ->
            binding.clickAreaInterruptor.isEnabled = isEnabled
            // Opcional: Si quieres que sea clickable solo si está habilitado
            binding.clickAreaInterruptor.isClickable = isEnabled
        }

        // C. Estado Cofre
        viewModel.isCofreEnabled.observe(viewLifecycleOwner) { isEnabled ->
            binding.clickAreaCofre.isEnabled = isEnabled
            binding.clickAreaCofre.isClickable = isEnabled
            // Opcional: Cambiar visibilidad si quieres ocultar el área de click
        }

        // D. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // E. Mensajes
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                val messageText = if (it is Int) getString(it) else it.toString()
                Toast.makeText(requireContext(), messageText, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // F. Navegación (Ir al Cofre)
        viewModel.navigateToCofre.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().navigate(R.id.action_sotanoFragment_to_cofreSotanoFragment)
                viewModel.onNavigationHandled()
            }
        }

        // G. Navegación (Volver)
        viewModel.navigateBack.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                findNavController().popBackStack()
                viewModel.onNavigationHandled()
            }
        }

        // H. Visibilidad del botón de pista
        viewModel.isHintVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.btnHintSotano.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        sharedGameViewModel.selectedItem.observe(viewLifecycleOwner) {
            viewModel.refreshState()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
