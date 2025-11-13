package uva.smov.huelgates.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentGameHostBinding // 1. Importa el View Binding
import androidx.core.view.isEmpty
import androidx.navigation.NavOptions
import androidx.navigation.ui.onNavDestinationSelected

import androidx.navigation.ui.onNavDestinationSelected
import androidx.navigation.ui.setupWithNavController

class GameHostFragment : Fragment() {

    private var _binding: FragmentGameHostBinding? = null
    // Esta propiedad solo es válida entre onCreateView y onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Usa View Binding para inflar el layout, es más seguro
        _binding = FragmentGameHostBinding.inflate(inflater, container, false)
        return binding.root
    }

    // En uva/smov/huelgates/ui/GameHostFragment.kt


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // --- INICIO: Lógica para mostrar/ocultar el contador ---
        // Busca el contador en la Toolbar de la Activity
        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        // Lo hace visible cuando se muestra este fragmento
        timerTextView?.visibility = View.VISIBLE

        // --- FIN: Lógica del contador ---
        val bottomNavContainer = binding.bottomNavContainer
        val navHostFragment = childFragmentManager.findFragmentById(R.id.game_nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        if (bottomNavContainer.isEmpty()) {
            val bottomNavView = BottomNavigationView(
                requireContext(),
                null,
                0,
                R.style.GameBottomNavigationView
            )
            bottomNavView.inflateMenu(R.menu.bottom_nav_menu)
            bottomNavView.labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_LABELED
            bottomNavView.setBackgroundColor(requireContext().getColor(R.color.light1))

            // --- INICIO DE LA IMPLEMENTACIÓN SIMPLIFICADA Y CORRECTA ---

            // 1. GESTIÓN VISUAL: Se encarga solo de resaltar el ítem correcto cuando cambia el destino.
            navController.addOnDestinationChangedListener { _, destination, _ ->
                // Si el destino tiene un ítem de menú correspondiente, lo marca.
                bottomNavView.menu.findItem(destination.id)?.isChecked = true
            }

            // 2. GESTIÓN DE CLICS Y ESTADO: Nuestro listener personalizado que hace toda la magia.
            bottomNavView.setOnItemSelectedListener { item ->
                val builder = NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setRestoreState(true)
                    .setPopUpTo(
                        destinationId = navController.graph.startDestinationId,
                        inclusive = false,
                        saveState = true
                    )

                val options = builder.build()

                try {
                    navController.navigate(item.itemId, null, options)
                    true // Clic manejado
                } catch (e: IllegalArgumentException) {
                    false // Destino no encontrado, probablemente por un clic rápido
                }
            }

            // --- FIN DE LA IMPLEMENTACIÓN ---

            bottomNavContainer.addView(bottomNavView)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Limpia la referencia para evitar fugas de memoria
    }
}
