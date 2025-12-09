package uva.smov.huelgates.ui.camino

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCaminoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class CaminoFragment : Fragment() {

    private var _binding: FragmentCaminoBinding? = null
    private val binding get() = _binding!!

    // 1. Obtenemos las instancias globales (Activity Scope)
    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val sharedLocationViewModel: LocationViewModel by activityViewModels()

    // 2. Inicializamos el ViewModel Local USANDO EL FACTORY para pasarle las dependencias
    private val viewModel: CaminoViewModel by viewModels {
        CaminoViewModelFactory(sharedGameViewModel, sharedLocationViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaminoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicialización: El VM decide qué mostrar
        viewModel.checkInitialState()

        // A) LISTENERS
        binding.buttonBackToArco.setOnClickListener {
            viewModel.onBackClicked()
        }

        binding.clickAreaCarretilla.setOnClickListener {
            viewModel.onCarretillaClicked()
        }

        binding.clickAreaPuertaMonasterio.setOnClickListener {
            viewModel.onPuertaMonasterioClicked()
        }

        // ★ Listener para el botón de pista
        binding.btnHintCamino.setOnClickListener {
            viewModel.onHintRequested()
            showHintDialog()
        }

        // B) OBSERVERS
        setupObservers()
    }

    // ★ Función para mostrar el diálogo de pista
    private fun showHintDialog() {
        // Obtenemos el valor actual del LiveData de la pista
        val currentHint = viewModel.hintText.value ?: "No hay pistas disponibles."

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Pista")
            .setIcon(R.drawable.ic_pista) // Tu icono en el título
            .setMessage(currentHint)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun setupObservers() {
        // 1. Observar cambios visuales (Pala visible/invisible)
        viewModel.showShovelInScene.observe(viewLifecycleOwner) { showShovel ->
            if (showShovel) {
                binding.caminoBackgroundImage.setImageResource(R.drawable.camino)
                binding.clickAreaCarretilla.visibility = View.VISIBLE
            } else {
                binding.caminoBackgroundImage.setImageResource(R.drawable.camino2)
                binding.clickAreaCarretilla.visibility = View.GONE
            }
        }

        // 2. Sonidos
        viewModel.soundEvent.observe(viewLifecycleOwner) { soundResId ->
            soundResId?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }

        // 3. Navegación
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event?.let {
                when (it) {
                    is CaminoNavigationEvent.BackToArco -> {
                        findNavController().popBackStack()
                    }
                    is CaminoNavigationEvent.ToPasillo -> {
                        findNavController().navigate(R.id.action_caminoFragment_to_pasilloFragment)
                    }
                }
                viewModel.onNavigationHandled()
            }
        }

        // 4. Mensajes (Toast)
        viewModel.messageEvent.observe(viewLifecycleOwner) { messageResId ->
            messageResId?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
