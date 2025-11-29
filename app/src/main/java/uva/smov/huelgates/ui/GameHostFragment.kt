package uva.smov.huelgates.ui

import android.content.res.ColorStateList
import android.graphics.Color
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
            ToolConfig("LINTERNA", fabLinterna, R.drawable.linterna), // Asegúrate de tener el drawable
            ToolConfig("ALICATES", fabAlicates, R.drawable.alicates),
            ToolConfig("LLAVE", fabLlave, R.drawable.llave),
            ToolConfig("PALA", fabPala, R.drawable.pala),
            ToolConfig("PARTITURA", fabPartitura, R.drawable.partitura)
        )

        // 1. Botón Principal: Abrir/Cerrar menú
        fabAction.setOnClickListener {
            isToolsMenuOpen = !isToolsMenuOpen
            toolsContainer.visibility = if (isToolsMenuOpen) View.VISIBLE else View.GONE
        }
        fabAction.visibility = View.VISIBLE

        // 2. Observar inventario (Siluetas vs Color)
        viewModel.inventoryItems.observe(viewLifecycleOwner) { items ->
            tools.forEach { tool ->
                tool.fab.visibility = View.VISIBLE // Siempre visibles en el menú

                val haveItem = items.contains(tool.id)

                if (haveItem) {
                    // TIENE EL ITEM: Color original
                    tool.fab.alpha = 1.0f
                    tool.fab.isEnabled = true
                    tool.fab.imageTintList = null // Importante: null para ver colores originales
                    tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F5F0E5"))
                } else {
                    // NO TIENE EL ITEM: Silueta gris
                    tool.fab.alpha = 0.6f
                    tool.fab.isEnabled = false
                    tool.fab.imageTintList = ColorStateList.valueOf(Color.DKGRAY)
                    tool.fab.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
                }
            }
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
                // IMPORTANTE: Ponemos tint a null para que la mano salga con su color original
                fabAction.imageTintList = null
                fabAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F5F0E5"))
                fabAction.contentDescription = "Usar Mano"
            } else {
                // MODO OBJETO
                val tool = tools.find { it.id == selectedId }
                if (tool != null) {
                    fabAction.setImageResource(tool.iconRes)
                    fabAction.imageTintList = null // Color original del objeto
                    fabAction.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFD700")) // Dorado
                    fabAction.contentDescription = "Usar ${tool.id}"
                }
            }

            // B) Resaltar en el menú desplegable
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
        viewModel.toolsMenuVisible.observe(viewLifecycleOwner) { isVisible ->
            if (isVisible) {
                // Si el sistema dice que debe ser visible, mostramos el botón principal
                // (El listener de navegación se encargará de ocultarlo si cambiamos de pestaña,
                // pero aquí aseguramos que si volvemos del puzzle, reaparezca).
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

            // Listener para detectar cambios de pantalla
            navController.addOnDestinationChangedListener { _, destination, _ ->
                // 1. Sincronizar el item seleccionado en la barra inferior
                bottomNavView.menu.findItem(destination.id)?.isChecked = true

                // 2. CONTROL DE VISIBILIDAD DEL MENÚ DE HERRAMIENTAS
                val isManagementTab = when (destination.id) {
                    R.id.nav_inventory -> true // Ajusta este ID al de tu fragmento de inventario
                    R.id.nav_map -> true       // Ajusta este ID al de tu fragmento de mapa
                    R.id.nav_stats -> true // Ajusta este ID
                    else -> false
                }

                if (isManagementTab) {
                    // Ocultar botón principal y cerrar menú si está abierto
                    binding.fabAction.visibility = View.GONE
                    binding.toolsContainer.visibility = View.GONE
                    isToolsMenuOpen = false
                } else {
                    // Estamos en el juego -> Mostrar botón principal
                    binding.fabAction.visibility = View.VISIBLE
                    // El contenedor de herramientas se queda como estaba (cerrado por defecto)
                }
            }

            bottomNavView.setOnItemSelectedListener { item ->
                val builder = NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setRestoreState(true)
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

    override fun onDestroyView() {
        super.onDestroyView()
        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.GONE
        _binding = null
    }
}
