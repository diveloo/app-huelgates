package uva.smov.huelgates.ui.iglesia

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
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentIglesiaBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class IglesiaFragment : Fragment() {

    private var _binding: FragmentIglesiaBinding? = null
    private val binding get() = _binding!!

    // ViewModels compartidos (Scope: Activity)
    private val locationViewModel: LocationViewModel by activityViewModels()
    private val sharedGameViewModel: GameViewModel by activityViewModels()

    // ViewModel Local (Scope: Fragment) - Encargado de la lógica de la Gema
    private val viewModel: IglesiaViewModel by viewModels {
        IglesiaViewModelFactory(sharedGameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIglesiaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Comprobar estado inicial (¿Debe aparecer la gema naranja?)
        viewModel.checkInitialState()

        // 2. Configuración inicial de la UI (Scroll)
        setupInitialScroll()

        // 3. Configurar Listeners (Clicks)
        setupListeners()

        // 4. Configurar Observers (Reaccionar a cambios del ViewModel)
        setupObservers()
    }

    private fun setupInitialScroll() {
        binding.horizontalScrollViewIglesia.post {
            val imageWidth = binding.iglesiaBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewIglesia.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewIglesia.scrollTo(scrollTo, 0)
            }
        }
    }

    private fun setupListeners() {
        // Volver al pasillo
        binding.buttonBackToPasilloFromIglesia.setOnClickListener {
            locationViewModel.updateLocation("PASILLO")
            findNavController().popBackStack()
        }

        // Ir al Sepulcro
        binding.clickAreaPuertaSepulcro.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.abrir_puerta)
            locationViewModel.updateLocation("SEPULCRO")
            findNavController().navigate(R.id.action_iglesiaFragment_to_salaSepulcroFragment)
        }

        // Ir al Altar (Donde está el libro de candelabros)
        binding.clickAreaAltar.setOnClickListener {
            findNavController().navigate(R.id.action_iglesiaFragment_to_iglesiaAltarFragment)
        }

        // ★★★ NUEVO: Coger la Gema Naranja ★★★
        binding.buttonGemaNaranja.setOnClickListener {
            viewModel.onGemaClicked()
        }

        // ★ Listener para el botón de pista
        binding.btnHintIglesia.setOnClickListener {
            viewModel.onHintRequested()
            showHintDialog()
        }
    }

    // ★ Función para mostrar el diálogo de pista
    private fun showHintDialog() {
        val currentHint = viewModel.hintText.value ?: "No hay pistas disponibles."

        AlertDialog.Builder(requireContext())
            .setTitle("Pista")
            .setIcon(R.drawable.ic_pista)
            .setMessage(currentHint)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun setupObservers() {
        // Observar visibilidad de la Gema Naranja
        viewModel.isGemaNaranjaVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaNaranja.visibility = if (isVisible) View.VISIBLE else View.GONE
            binding.buttonGemaNaranja.isEnabled = isVisible
        }

        // Observar mensajes (Toast)
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        // Observar eventos de sonido
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundId ->
            soundId?.let {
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
