// Archivo: /app/src/main/java/uva/smov/huelgates/ui/salaCapitular/SalaCapitularFragment.kt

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
import uva.smov.huelgates.ui.GameViewModel

class SalaCapitularFragment : Fragment() {

    private var _binding: FragmentSalaCapitularBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()
    private val gameViewModel: GameViewModel by activityViewModels()

    // Se usa la nueva Factory para crear el ViewModel.
    private val viewModel: SalaCapitularViewModel by viewModels {
        SalaCapitularViewModelFactory(gameViewModel)
    }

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

        // Se observa el inventario para saber qué pista mostrar (sin cambios).
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) {
            viewModel.checkHints()
        }

        gameViewModel.consumedItems.observe(viewLifecycleOwner) {
            viewModel.checkHints()
        }

        // Se observa si hay una pista disponible para mostrar el botón.
        viewModel.hintText.observe(viewLifecycleOwner) { hintResId ->
            // Mostramos el botón solo si tenemos un ID válido (!= 0)
            binding.btnHintSalaCapitular.isVisible = (hintResId != null && hintResId != 0)
        }

        // Se modifica el listener del botón de pista.
        binding.btnHintSalaCapitular.setOnClickListener {
            // 1. Primero, se aplica la penalización.
            viewModel.onHintRequested()

            // 2. Después, se muestra la pista al usuario.
            showHintDialog()
        }

        // --- Resto del código (sin cambios) ---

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
        val currentHintId = viewModel.hintText.value ?: return
        if (currentHintId == 0) return
        
        val currentHintString = getString(currentHintId)

        AlertDialog.Builder(requireContext())
            .setTitle("Pista")
            .setIcon(R.drawable.ic_pista)
            .setMessage(currentHintString)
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