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

    // ViewModel Local (Scope: Fragment)
    private val viewModel: IglesiaViewModel by viewModels {
        IglesiaViewModelFactory(requireActivity().application, sharedGameViewModel)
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

        // 1. Comprobar estado inicial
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
            locationViewModel.updateLocation(getString(R.string.location_pasillo))
            findNavController().popBackStack()
        }

        // Ir al Sepulcro (Cambiamos el listener directo por una llamada al ViewModel)
        binding.clickAreaPuertaSepulcro.setOnClickListener {
            viewModel.onPuertaSepulcroClicked()
        }

        // Ir al Altar (Donde está el libro de candelabros)
        binding.clickAreaAltar.setOnClickListener {
            findNavController().navigate(R.id.action_iglesiaFragment_to_iglesiaAltarFragment)
        }

        // ★ Listener para el botón de pista
        binding.btnHintIglesia.setOnClickListener {
            viewModel.onHintRequested()
            showHintDialog()
        }
    }

    // ★ Función para mostrar el diálogo de pista
    private fun showHintDialog() {
        val currentHint = viewModel.hintText.value ?: getString(R.string.no_pista_disponible)

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.pista)
            .setIcon(R.drawable.ic_pista)
            .setMessage(currentHint)
            .setPositiveButton(R.string.entendido) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun setupObservers() {
        // Navegación (Nuevo)
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event?.let {
                when (it) {
                    IglesiaNavigationEvent.ToSepulcro -> {
                        locationViewModel.updateLocation(getString(R.string.location_sepulcro))
                        findNavController().navigate(R.id.action_iglesiaFragment_to_salaSepulcroFragment)
                    }
                }
                viewModel.onNavigationHandled()
            }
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
