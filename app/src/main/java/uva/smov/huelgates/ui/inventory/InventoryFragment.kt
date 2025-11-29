package uva.smov.huelgates.ui.inventory

import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import uva.smov.huelgates.databinding.FragmentInventoryBinding
import uva.smov.huelgates.ui.GameViewModel

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    // Estado Global (Datos crudos)
    private val gameViewModel: GameViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observamos los cambios en el inventario global
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) { items ->

            // 1. ÚTILES
            updateItemView(binding.itemPala, items.contains("PALA"))
            updateItemView(binding.itemLlave, items.contains("LLAVE"))
            updateItemView(binding.itemPartitura, items.contains("PARTITURA"))
            updateItemView(binding.itemLinterna, items.contains("LINTERNA"))
            updateItemView(binding.itemAlicates, items.contains("ALICATES")) // Nota: ID "CIZALLA" para alicates

            // 2. GEMAS
            updateItemView(binding.itemGemaRoja, items.contains("GEMA_ROJA"))
            updateItemView(binding.itemGemaAzul, items.contains("GEMA_AZUL"))
            updateItemView(binding.itemGemaMorada, items.contains("GEMA_MORADA"))
            updateItemView(binding.itemGemaNaranja, items.contains("GEMA_NARANJA"))
            updateItemView(binding.itemGemaVerde, items.contains("GEMA_VERDE"))
        }
    }

    /**
     * Función auxiliar para controlar la apariencia de "silueta" vs "objeto real".
     */
    private fun updateItemView(imageView: ImageView, hasItem: Boolean) {
        if (hasItem) {
            // TIENE EL OBJETO:
            // Quitar tinte (filtro) para ver colores originales
            imageView.clearColorFilter()
            // Opacidad total
            imageView.alpha = 1.0f
        } else {
            // NO TIENE EL OBJETO:
            // Aplicar tinte Negro (Silueta)
            imageView.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)
            // Bajar opacidad para que parezca desactivado/sombra
            imageView.alpha = 0.3f
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
