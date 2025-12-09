// Archivo: /app/src/main/java/uva/smov/huelgates/ui/arco/ArcoFragment.kt

package uva.smov.huelgates.ui.arco

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArcoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class ArcoFragment : Fragment() {

    private var _binding: FragmentArcoBinding? = null
    private val binding get() = _binding!!

    // ViewModel compartido para ubicación.
    private val locationViewModel: LocationViewModel by activityViewModels()

    // ViewModel compartido para el estado del juego y la puntuación.
    private val gameViewModel: GameViewModel by activityViewModels()

    // ViewModel específico de esta pantalla, creado con la Factory para poder pasarle el gameViewModel.
    private val arcoViewModel: ArcoViewModel by viewModels {
        ArcoViewModelFactory(requireActivity().application, gameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArcoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lógica de Scroll (sin cambios)
        binding.horizontalScrollView.post {
            val imageWidth = binding.imageView3.width
            val screenWidth = binding.horizontalScrollView.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollView.scrollTo(scrollTo, 0)
            }
        }

        // Lógica de Navegación (sin cambios)
        binding.buttonToCamino.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.footsteps)
            locationViewModel.updateLocation(getString(R.string.location_camino))
            findNavController().navigate(R.id.action_arcoFragment_to_caminoFragment)
        }

        // Listener del botón de pista modificado.
        binding.btnHint.setOnClickListener {
            // 1. Primero, se aplica la penalización.
            arcoViewModel.onHintRequested()

            // 2. Después, se muestra la pista al usuario.
            showHintDialog()
        }
    }

    private fun showHintDialog() {
        // Lógica para mostrar el diálogo (sin cambios)
        val hintResId = arcoViewModel.hintResourceId.value ?: R.string.no_pista_disponible
        val hint = getString(hintResId)

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.pista)
            .setIcon(R.drawable.ic_pista)
            .setMessage(hint)
            .setPositiveButton(R.string.entendido) { dialog, _ ->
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
