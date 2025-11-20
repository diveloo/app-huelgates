package uva.smov.huelgates.ui.inventory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import uva.smov.huelgates.databinding.FragmentInventoryBinding
import uva.smov.huelgates.ui.GameViewModel

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    // 1. Estado Global (Datos crudos: ["PALA", "LLAVE"])
    private val gameViewModel: GameViewModel by activityViewModels()

    // 2. Lógica de Presentación (Transforma datos en UI)
    private val viewModel: InventoryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observamos el estado global del juego
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) { items ->

            // Le pedimos al ViewModel local qué recurso pintar
            val palaRes = viewModel.getPalaImageResource(items)

            // Actualizamos la UI
            if (palaRes != null) {
                binding.itemPala.setImageResource(palaRes)
            } else {
                binding.itemPala.setImageDrawable(null)
            }

            // Repetir para otros items...
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
