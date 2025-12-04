package uva.smov.huelgates.ui.inventory

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import uva.smov.huelgates.R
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

        // Observamos AMBAS listas
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) {
            refreshInventoryUI()
        }

        gameViewModel.consumedItems.observe(viewLifecycleOwner) {
            refreshInventoryUI()
        }
    }

    private fun refreshInventoryUI() {
        val currentItems = gameViewModel.inventoryItems.value ?: emptySet()
        val consumedItems = gameViewModel.consumedItems.value ?: emptySet()

        // 1. ÚTILES
        updateItemView(binding.itemPala, getString(R.string.item_pala), currentItems, consumedItems)
        updateItemView(binding.itemLlave, getString(R.string.item_llave), currentItems, consumedItems)
        updateItemView(binding.itemPartitura, getString(R.string.item_partitura), currentItems, consumedItems)
        updateItemView(binding.itemLinterna, getString(R.string.item_linterna), currentItems, consumedItems)
        updateItemView(binding.itemAlicates, getString(R.string.item_alicates), currentItems, consumedItems)

        // 2. GEMAS
        updateItemView(binding.itemGemaRoja, getString(R.string.item_gema_roja), currentItems, consumedItems)
        updateItemView(binding.itemGemaAzul, getString(R.string.item_gema_azul), currentItems, consumedItems)
        updateItemView(binding.itemGemaMorada, getString(R.string.item_gema_morada), currentItems, consumedItems)
        updateItemView(binding.itemGemaNaranja, getString(R.string.item_gema_naranja), currentItems, consumedItems)
        updateItemView(binding.itemGemaVerde, getString(R.string.item_gema_verde), currentItems, consumedItems)
    }

    /**
     * Función auxiliar para manejar los 3 ESTADOS visuales:
     * 1. EN INVENTARIO -> Color Original
     * 2. CONSUMIDO -> Blanco y Negro (Escala de grises)
     * 3. NO ENCONTRADO -> Silueta Negra
     */
    private fun updateItemView(
        imageView: ImageView,
        itemId: String,
        inventory: Set<String>,
        consumed: Set<String>
    ) {
        when {
            // ESTADO 1: LO TENGO (Activo y a color)
            inventory.contains(itemId) -> {
                imageView.clearColorFilter() // Quitamos filtros
                imageView.alpha = 1.0f       // Opacidad total
            }

            // ESTADO 2: YA LO USÉ (Historial - Blanco y Negro)
            consumed.contains(itemId) -> {
                // Creamos una matriz de color con saturación 0 (Escala de grises)
                val matrix = ColorMatrix()
                matrix.setSaturation(0f)
                val filter = ColorMatrixColorFilter(matrix)

                imageView.colorFilter = filter

                // Un poco transparente para indicar que ya no está activo
                imageView.alpha = 0.5f
            }

            // ESTADO 3: NO LO HE ENCONTRADO (Silueta Negra)
            else -> {
                // Filtro NEGRO plano para que parezca una sombra
                imageView.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)
                // Muy transparente
                imageView.alpha = 0.3f
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
