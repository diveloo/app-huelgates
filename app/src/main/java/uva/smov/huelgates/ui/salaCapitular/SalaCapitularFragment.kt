package uva.smov.huelgates.ui.salaCapitular

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSalaCapitularBinding
// 1. IMPORTANTE: Importamos GameViewModel en lugar de InventoryViewModel para los datos
import uva.smov.huelgates.ui.GameViewModel

class SalaCapitularFragment : Fragment() {

    private var _binding: FragmentSalaCapitularBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    // 2. CAMBIO: Usamos GameViewModel para acceder al inventario global
    private val gameViewModel: GameViewModel by activityViewModels()

    private val viewModel: SalaCapitularViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalaCapitularBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Lógica de Pistas ---

        // 3. CAMBIO: Observamos 'inventoryItems' desde gameViewModel
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) { items ->
            // items es un Set<String>, lo pasamos tal cual
            viewModel.checkHints(items as Set<String>)
        }

        // 2. Observamos si hay pista disponible
        viewModel.hintText.observe(viewLifecycleOwner) { hint ->
            binding.btnHintSalaCapitular.isVisible = hint.isNotEmpty()
        }

        // 3. Click en el botón de pista
        binding.btnHintSalaCapitular.setOnClickListener {
            showHintDialog()
        }

        // -------------------------

        // Centrar imagen
        binding.horizontalScrollViewCapitular.post {
            val imageWidth = binding.salaCapitularBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewCapitular.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewCapitular.scrollTo(scrollTo, 0)
            }
        }

        // Navegación
        binding.clickablePuertaIzquierda.setOnClickListener {
            findNavController().navigate(R.id.action_salaCapitular_to_armarioFragment)
        }

        binding.clickablePuertaDerecha.setOnClickListener {
            findNavController().navigate(R.id.action_salaCapitular_to_armarioAbiertoFragment)
        }

        binding.clickableSillaDerecha.setOnClickListener {
            findNavController().navigate(R.id.action_salaCapitular_to_sillaFragment)
        }

        binding.buttonBackToPasilloFromCapitular.setOnClickListener {
            locationViewModel.updateLocation("PASILLO")
            findNavController().popBackStack()
        }
    }

    private fun showHintDialog() {
        val currentHint = viewModel.hintText.value ?: return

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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
