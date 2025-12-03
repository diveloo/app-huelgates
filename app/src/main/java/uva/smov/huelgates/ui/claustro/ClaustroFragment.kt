package uva.smov.huelgates.ui.claustro

import android.app.AlertDialog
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
import uva.smov.huelgates.databinding.FragmentClaustroBinding
import uva.smov.huelgates.ui.GameViewModel

class ClaustroFragment : Fragment() {

    private var _binding: FragmentClaustroBinding? = null
    private val binding get() = _binding!!

    // 1. Obtenemos las instancias globales
    private val sharedGameViewModel: GameViewModel by activityViewModels()
    private val sharedLocationViewModel: LocationViewModel by activityViewModels()

    // 2. Inicializamos el ViewModel Local usando el FACTORY
    private val viewModel: ClaustroViewModel by viewModels {
        ClaustroViewModelFactory(requireActivity().application, sharedGameViewModel, sharedLocationViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClaustroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializamos lógica de pistas
        viewModel.checkHintState()

        viewModel.checkVisualState()

        setupInitialScroll() // Lógica puramente visual
        setupClickListeners()
        setupObservers()
    }

    private fun setupInitialScroll() {
        binding.horizontalScrollViewClaustro.post {
            val imageWidth = binding.claustroBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewClaustro.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewClaustro.scrollTo(scrollTo, 0)
            }
        }
    }

    private fun setupClickListeners() {
        // Botón Volver
        binding.buttonBackToPasilloFromClaustro.setOnClickListener {
            viewModel.onBackClicked()
        }

        // Área Central
        binding.areaCentro.setOnClickListener {
            viewModel.onAreaCentroClicked()
        }

        // Otras áreas de tierra
        binding.tierraArea1.setOnClickListener {
            viewModel.onTierraIzquierdaClicked()
        }

        binding.tierraArea2.setOnClickListener {
            viewModel.onTierraDerechaClicked()
        }
        
        // ★ Listener del Botón de Pista
        binding.btnHintClaustro.setOnClickListener {
            viewModel.onHintRequested()
            showHintDialog()
        }
    }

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
        // 1. Navegación
        viewModel.navigationEvent.observe(viewLifecycleOwner) { event ->
            event?.let {
                when (it) {
                    is ClaustroNavigationEvent.BackToPasillo -> {
                        findNavController().popBackStack()
                    }
                    is ClaustroNavigationEvent.ToCentroClaustro -> {
                        findNavController().navigate(R.id.action_claustroFragment_to_centroClaustroFragment)
                    }
                    is ClaustroNavigationEvent.ToClaustroCaja -> {
                        findNavController().navigate(R.id.action_claustroFragment_to_claustroCajaFragment)
                    }
                    is ClaustroNavigationEvent.ToClaustroSinCaja -> {
                        findNavController().navigate(R.id.action_claustroFragment_to_claustroSinCajaFragment)
                    }
                }
                viewModel.onNavigationHandled()
            }
        }

        // 2. Mensajes (Feedback al usuario si no tiene la pala)
        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.onMessageHandled()
            }
        }

        // 3. Visibilidad del Botón de Pista
        viewModel.isHintVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.btnHintClaustro.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.claustroImage.observe(viewLifecycleOwner) { resourceId ->
            // Asegúrate de que el ID de tu ImageView en el XML sea correcto (ej: backgroundImage)
            binding.claustroBackgroundImage.setImageResource(resourceId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
