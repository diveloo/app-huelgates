package uva.smov.huelgates.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isEmpty
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentGameHostBinding

class GameHostFragment : Fragment() {

    private var _binding: FragmentGameHostBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GameViewModel by activityViewModels()

    private var isToolsMenuOpen = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameHostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                Toast.makeText(context, "La aventura ha comenzado. ¡No puedes volver atrás!", Toast.LENGTH_SHORT).show()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.VISIBLE
        viewModel.iniciarAventura()
        viewModel.tiempoRestante.observe(viewLifecycleOwner) { tiempo ->
            timerTextView?.text = tiempo
        }

        setupToolsMenu()
        setupGameOverLogic()
        setupBottomNavigation()
    }

    private fun setupToolsMenu() {
        val fabAction = binding.fabAction
        val toolsContainer = binding.toolsContainer

        // Referencias a los botones
        val fabLinterna = binding.fabToolLinterna
        val fabAlicates = binding.fabToolAlicates
        val fabLlave = binding.fabToolLlave
        val fabPala = binding.fabToolPala
        val fabPartitura = binding.fabToolPartitura

        // Clase auxiliar
        data class ToolConfig(val id: String, val fab: FloatingActionButton, val iconRes: Int)

        // DEFINIMOS EL ORDEN DEL INVENTARIO AQUÍ
        val tools = listOf(
            ToolConfig("LINTERNA", fabLinterna, R.drawable.linterna),
            ToolConfig("ALICATES", fabAlicates, R.drawable.alicates), // O "CIZALLA", según uses en VM
            ToolConfig("LLAVE", fabLlave, R.drawable.llave),
            ToolConfig("PALA", fabPala, R.drawable.pala),
            ToolConfig("PARTITURA", fabPartitura, R.drawable.partitura)
        )

        // 1. Botón Principal: Abrir/Cerrar menú
        fabAction.setOnClickListener {
            isToolsMenuOpen = !isToolsMenuOpen

            if (isToolsMenuOpen) {
                // ABRIR: Preparamos la vista invisible pero ocupando espacio, y subimos alfa
                toolsContainer.alpha = 0f
                toolsContainer.visibility = View.VISIBLE
                toolsContainer.animate()
                    .alpha(1f)
                    .setDuration(250) // Duración en milisegundos
                    .withEndAction(null) // Limpiamos acciones anteriores
                    .start()
            } else {
                // CERRAR: Bajamos alfa y LUEGO ocultamos la vista (GONE)
                toolsContainer.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction {
                        toolsContainer.visibility = View.GONE
                    }
                    .start()
            }
        }
        fabAction.visibility = View.VISIBLE

        // --- FUNCIÓN AUXILIAR PARA ACTUALIZAR APARIENCIA DE HERRAMIENTAS ---
        fun updateToolsUI(currentItems: Set<String>, consumedItems: Set<String>) {
            tools.forEach { tool ->
                tool.fab.visibility = View.VISIBLE // Siempre visibles en el menú

                when {
                    // CASO 1: LO TIENES (Activo y a Color)
                    currentItems.contains(tool.id) -> {
                        tool.fab.alpha = 1.0f
                        tool.fab.isEnabled = true

                        // Limpiamos filtros para ver el color real
                        tool.fab.clearColorFilter()
                        tool.fab.imageTintList = null

                        tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F5F0E5"))
                    }

                    // CASO 2: YA LO USASTE (Blanco y Negro / Historial)
                    consumedItems.contains(tool.id) -> {
                        tool.fab.alpha = 0.6f
                        tool.fab.isEnabled = false // Ya no se puede equipar

                        // Filtro Escala de Grises (Blanco y Negro detallado)
                        val matrix = ColorMatrix()
                        matrix.setSaturation(0f)
                        val filter = ColorMatrixColorFilter(matrix)

                        tool.fab.imageTintList = null
                        tool.fab.colorFilter = filter

                        tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
                    }

                    // CASO 3: NO LO HAS ENCONTRADO (Silueta Negra / Sombra)
                    else -> {
                        tool.fab.alpha = 0.3f
                        tool.fab.isEnabled = false

                        // Filtro Negro Plano (Silueta)
                        tool.fab.colorFilter = null // Limpiamos filtros complejos
                        tool.fab.imageTintList = null
                        tool.fab.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)

                        tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
                    }
                }
            }
        }

        // 2. Observar Inventario Y Consumidos
        // Necesitamos observar ambos para refrescar la UI correctamente
        viewModel.inventoryItems.observe(viewLifecycleOwner) { items ->
            val consumed = viewModel.consumedItems.value ?: emptySet()
            updateToolsUI(items, consumed)
        }

        viewModel.consumedItems.observe(viewLifecycleOwner) { consumed ->
            val items = viewModel.inventoryItems.value ?: emptySet()
            updateToolsUI(items, consumed)
        }

        // 3. Listeners para seleccionar
        tools.forEach { tool ->
            tool.fab.setOnClickListener {
                viewModel.selectItem(tool.id)
                isToolsMenuOpen = false
                toolsContainer.visibility = View.GONE
            }
        }

        // 4. Observar selección para cambiar el botón principal
        viewModel.selectedItem.observe(viewLifecycleOwner) { selectedId ->

            // A) Actualizar Botón Principal
            if (selectedId == null) {
                // MODO MANO
                fabAction.setImageResource(R.drawable.mano)
                // IMPORTANTE: Ponemos tint a null y quitamos filtros
                fabAction.imageTintList = null
                fabAction.clearColorFilter()
                fabAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F5F0E5"))
                fabAction.contentDescription = "Usar Mano"
            } else {
                // MODO OBJETO SELECCIONADO
                val tool = tools.find { it.id == selectedId }
                if (tool != null) {
                    fabAction.setImageResource(tool.iconRes)
                    fabAction.imageTintList = null
                    fabAction.clearColorFilter() // Ver a color
                    fabAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFD700")) // Dorado
                    fabAction.contentDescription = "Usar ${tool.id}"
                }
            }

            // B) Resaltar en el menú desplegable (Solo fondo dorado si está seleccionado)
            tools.forEach { tool ->
                if (tool.fab.isEnabled) {
                    if (tool.id == selectedId) {
                        tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFD700"))
                    } else {
                        tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F5F0E5"))
                    }
                }
            }
        }

        // 5. Observar visibilidad forzada (para puzzles como el piano)
        viewModel.toolsMenuVisible.observe(viewLifecycleOwner) { isVisible ->
            if (isVisible) {
                // Si el sistema dice que debe ser visible, mostramos el botón principal
                fabAction.visibility = View.VISIBLE
            } else {
                // Ocultar forzosamente
                fabAction.visibility = View.GONE
                toolsContainer.visibility = View.GONE
                isToolsMenuOpen = false
            }
        }
    }

    private fun setupGameOverLogic() {
        viewModel.juegoTerminado.observe(viewLifecycleOwner) { terminado ->
            if (terminado) navigateToGameOver(false)
        }
        viewModel.juegoGanado.observe(viewLifecycleOwner) { ganado ->
            if (ganado) navigateToGameOver(true)
        }
    }

    private fun navigateToGameOver(hasWon: Boolean) {
        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.GONE
        try {
            val bundle = Bundle().apply { putBoolean("hasWon", hasWon) }
            findNavController().navigate(R.id.action_game_to_gameOver, bundle)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNavContainer = binding.bottomNavContainer
        val navHostFragment = childFragmentManager.findFragmentById(R.id.game_nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        if (bottomNavContainer.isEmpty()) {
            val bottomNavView = BottomNavigationView(requireContext(), null, 0, R.style.GameBottomNavigationView)
            bottomNavView.inflateMenu(R.menu.bottom_nav_menu)
            bottomNavView.labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_LABELED
            bottomNavView.setBackgroundColor(requireContext().getColor(R.color.light1))

            // Listener para detectar cambios de pantalla y sincronizar selección
            navController.addOnDestinationChangedListener { _, destination, _ ->
                // 1. Sincronizar el item seleccionado
                bottomNavView.menu.findItem(destination.id)?.isChecked = true

                // 2. Controlar visibilidad del botón flotante (tools)
                val isManagementTab = when (destination.id) {
                    R.id.nav_inventory -> true
                    R.id.nav_map -> true
                    R.id.nav_stats -> true
                    else -> false
                }

                if (isManagementTab) {
                    binding.fabAction.visibility = View.GONE
                    binding.toolsContainer.visibility = View.GONE
                    isToolsMenuOpen = false
                } else {
                    // Estamos en juego -> Mostrar botón
                    binding.fabAction.visibility = View.VISIBLE
                }
            }

            // Listener de clicks en la barra inferior
            bottomNavView.setOnItemSelectedListener { item ->
                val builder = NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setRestoreState(true)
                    // --- HE ELIMINADO LAS ANIMACIONES DE AQUÍ ---
                    // Al quitarlas, el fragmento cambia instantáneamente,
                    // pero la barra inferior sigue haciendo su efecto de selección de color.
                    .setPopUpTo(navController.graph.startDestinationId, inclusive = false, saveState = true)

                val options = builder.build()
                try {
                    navController.navigate(item.itemId, null, options)
                    true
                } catch (e: IllegalArgumentException) { false }
            }
            bottomNavContainer.addView(bottomNavView)
        }
    }

    override fun onResume() {
        super.onResume()
        SoundManager.startMusic(requireContext())
    }

    // Se han eliminado onPause() y onDestroyView() que pausaban la música
    // para que la música continúe al abrir Ajustes.
    
    override fun onDestroyView() {
        super.onDestroyView()
        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.GONE
        _binding = null
    }
}
