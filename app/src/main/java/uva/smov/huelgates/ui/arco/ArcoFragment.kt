package uva.smov.huelgates.ui.arco

import android.app.AlertDialog // Import necesario para el diálogo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels // Import necesario
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArcoBinding
import uva.smov.huelgates.ui.SoundManager

class ArcoFragment : Fragment() {

    private var _binding: FragmentArcoBinding? = null
    private val binding get() = _binding!!

    // ViewModel compartido para ubicación
    private val locationViewModel: LocationViewModel by activityViewModels()

    // ViewModel específico de esta pantalla (para la pista)
    private val arcoViewModel: ArcoViewModel by viewModels()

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

        // --- Lógica existente de Scroll ---
        binding.horizontalScrollView.post {
            val imageWidth = binding.imageView3.width
            val screenWidth = binding.horizontalScrollView.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollView.scrollTo(scrollTo, 0)
            }
        }

        // --- Lógica existente de Navegación ---
        binding.buttonToCamino.setOnClickListener {
            SoundManager.playSound(requireContext(), R.raw.footsteps)
            locationViewModel.updateLocation("CAMINO")
            findNavController().navigate(R.id.action_arcoFragment_to_caminoFragment)
        }

        // --- ★ NUEVA LÓGICA: Botón de Pista ★ ---
        binding.btnHint.setOnClickListener {
            showHintDialog()
        }
    }

    private fun showHintDialog() {
        // Obtenemos el texto del ViewModel
        val hint = arcoViewModel.hintText.value ?: "No hay pista disponible."

        // Mostramos un diálogo bonito
        AlertDialog.Builder(requireContext())
            .setTitle("Pista")
            .setIcon(R.drawable.ic_pista) // Tu icono también en el diálogo
            .setMessage(hint)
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
