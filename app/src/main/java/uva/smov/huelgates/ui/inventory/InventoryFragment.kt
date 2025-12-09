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
import androidx.core.content.ContextCompat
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

    // CONSTANTES DE IDs INTERNOS (Independientes del idioma)
    // Deben coincidir con los de GameHostFragment y ViewModels
    private val ID_LINTERNA = "LINTERNA"
    private val ID_ALICATES = "ALICATES"
    private val ID_LLAVE = "LLAVE"
    private val ID_PALA = "PALA"
    private val ID_PARTITURA = "PARTITURA"

    private val ID_GEMA_ROJA = "GEMA_ROJA"
    private val ID_GEMA_AZUL = "GEMA_AZUL"
    private val ID_GEMA_MORADA = "GEMA_MORADA"
    private val ID_GEMA_NARANJA = "GEMA_NARANJA"
    private val ID_GEMA_VERDE = "GEMA_VERDE"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observamos AMBAS listas y la SELECCIÓN
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) {
            refreshInventoryUI()
        }

        gameViewModel.consumedItems.observe(viewLifecycleOwner) {
            refreshInventoryUI()
        }

        // NUEVO: Observamos el item seleccionado para actualizar el borde
        gameViewModel.selectedItem.observe(viewLifecycleOwner) {
            refreshInventoryUI()
        }
    }

    private fun refreshInventoryUI() {
        val currentItems = gameViewModel.inventoryItems.value ?: emptySet()
        val consumedItems = gameViewModel.consumedItems.value ?: emptySet()

        // 1. ÚTILES - Usamos IDs Fijos
        updateItemView(binding.itemPala, ID_PALA, currentItems, consumedItems)
        updateItemView(binding.itemLlave, ID_LLAVE, currentItems, consumedItems)
        updateItemView(binding.itemPartitura, ID_PARTITURA, currentItems, consumedItems)
        updateItemView(binding.itemLinterna, ID_LINTERNA, currentItems, consumedItems)
        updateItemView(binding.itemAlicates, ID_ALICATES, currentItems, consumedItems)

        // 2. GEMAS - Usamos IDs Fijos
        updateItemView(binding.itemGemaRoja, ID_GEMA_ROJA, currentItems, consumedItems)
        updateItemView(binding.itemGemaAzul, ID_GEMA_AZUL, currentItems, consumedItems)
        updateItemView(binding.itemGemaMorada, ID_GEMA_MORADA, currentItems, consumedItems)
        updateItemView(binding.itemGemaNaranja, ID_GEMA_NARANJA, currentItems, consumedItems)
        updateItemView(binding.itemGemaVerde, ID_GEMA_VERDE, currentItems, consumedItems)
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
        // Obtenemos el ítem seleccionado actualmente
        val selectedItem = gameViewModel.selectedItem.value

        // Limpiamos cualquier listener previo
        imageView.setOnClickListener(null)

        // IMPORTANTE: Permitir re-equipar objetos consumidos si están en consumedItems
        // La lógica original separaba estrictamente, pero para herramientas reutilizables puede ser necesario.
        // Aquí mantenemos la lógica visual de "Consumido = B&N" pero ajustaremos si el usuario quiere que sea siempre utilizable.
        // Asumiendo que "Consumido" significa "Usado en un puzzle y gastado", B&N es correcto.
        // Si significa "Usado pero reutilizable", debería seguir en inventory.

        when {
            // ESTADO 1: LO TENGO (Activo y a color)
            // IMPORTANTE: Aseguramos que se comprueba ignorando mayúsculas/minúsculas para evitar errores
            inventory.any { it.equals(itemId, ignoreCase = true) } -> {
                imageView.clearColorFilter() // Quitamos filtros
                imageView.alpha = 1.0f       // Opacidad total

                // LOGIC DE SELECCIÓN
                // Si lo tengo, puedo hacer click para seleccionarlo/deseleccionarlo
                imageView.setOnClickListener {
                    gameViewModel.selectItem(itemId)
                }

                // FEEDBACK VISUAL DE SELECCIÓN
                // Eliminado a petición: ya no se muestra recuadro amarillo
                imageView.background = ContextCompat.getDrawable(requireContext(), R.drawable.inventory_slot_background)
            }

            // ESTADO 2: YA LO USÉ (Historial - Blanco y Negro)
            consumed.any { it.equals(itemId, ignoreCase = true) } -> {
                // Si permitimos reusar objetos consumidos, deberíamos hacerlos clickables también
                // Pero visualmente distintos.
                
                // Creamos una matriz de color con saturación 0 (Escala de grises)
                val matrix = ColorMatrix()
                matrix.setSaturation(0f)
                val filter = ColorMatrixColorFilter(matrix)

                imageView.colorFilter = filter

                // Un poco transparente para indicar que ya no está activo
                imageView.alpha = 0.5f
                imageView.background = ContextCompat.getDrawable(requireContext(), R.drawable.inventory_slot_background)
                
                // Si quieres que sigan siendo seleccionables aunque estén "gastados" (ej. llave usada en una puerta pero sirve para otra),
                // descomenta esto:
                 imageView.setOnClickListener {
                     gameViewModel.selectItem(itemId)
                 }
                 // Feedback eliminado también aquí
            }

            // ESTADO 3: NO LO HE ENCONTRADO (Silueta Negra)
            else -> {
                // Filtro NEGRO plano para que parezca una sombra
                imageView.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)
                // Muy transparente
                imageView.alpha = 0.3f
                imageView.background = ContextCompat.getDrawable(requireContext(), R.drawable.inventory_slot_background)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
