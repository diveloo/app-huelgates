package uva.smov.huelgates.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isEmpty
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels // IMPORTANTE
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController // Para navegación global si es necesario
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentGameHostBinding
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.activityViewModels

class GameHostFragment : Fragment() {

    private var _binding: FragmentGameHostBinding? = null
    private val binding get() = _binding!!

   // Usamos activityViewModels para compartir la instancia con los fragmentos hijos (Sepulcro, Inventario...)
    private val viewModel: GameViewModel by activityViewModels()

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
                // Aquí definimos qué pasa si pulsa atrás.
                // Si lo dejamos vacío, simplemente no hace nada (el botón se ignora).

                // Opción: Mostrar un mensaje al usuario
                Toast.makeText(
                    context,
                    "La aventura ha comenzado. ¡No puedes volver atrás!",
                    Toast.LENGTH_SHORT
                ).show()

                // Si quisieras permitir navegar HACIA ATRÁS dentro del juego (ej. de Pasillo a Camino)
                // pero NO salir del juego, descomenta esto:
                /*
                val navHostFragment = childFragmentManager.findFragmentById(R.id.game_nav_host_fragment) as NavHostFragment
                if (!navHostFragment.navController.popBackStack()) {
                    // Si no hay historial interno, mostramos el mensaje de bloqueo
                    Toast.makeText(context, "¡Debes terminar la misión!", Toast.LENGTH_SHORT).show()
                }
                */
            }
        }

        // Vinculamos el callback al ciclo de vida de este fragmento
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.VISIBLE

        viewModel.iniciarAventura()

        viewModel.tiempoRestante.observe(viewLifecycleOwner) { tiempo ->
            timerTextView?.text = tiempo
        }

        // --- LÓGICA DE FIN DE JUEGO ---
        viewModel.juegoTerminado.observe(viewLifecycleOwner) { terminado ->
            if (terminado) {
                // 1. Ocultar el timer
                val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
                timerTextView?.visibility = View.GONE

                // 2. Navegar a GameOver indicando DERROTA (false)
                try {
                    // Creamos el bundle con el argumento
                    val bundle = Bundle().apply {
                        putBoolean("hasWon", false)
                    }

                    findNavController().navigate(R.id.action_game_to_gameOver, bundle)

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        viewModel.juegoGanado.observe(viewLifecycleOwner) { ganado ->
            if (ganado) {
                // 1. Ocultar el timer visualmente
                val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
                timerTextView?.visibility = View.GONE

                // 2. Navegar a GameOver indicando VICTORIA (true)
                try {
                    val bundle = Bundle().apply {
                        putBoolean("hasWon", true) // <--- Aquí está la clave
                    }
                    // Usamos la misma acción que para la derrota, pero con diferente bundle
                    findNavController().navigate(R.id.action_game_to_gameOver, bundle)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // --- LÓGICA EXISTENTE DEL BOTTOM NAV (Sin cambios) ---
        val bottomNavContainer = binding.bottomNavContainer
        val navHostFragment = childFragmentManager.findFragmentById(R.id.game_nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        if (bottomNavContainer.isEmpty()) {
            val bottomNavView = BottomNavigationView(
                requireContext(), null, 0, R.style.GameBottomNavigationView
            )
            bottomNavView.inflateMenu(R.menu.bottom_nav_menu)
            bottomNavView.labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_LABELED
            bottomNavView.setBackgroundColor(requireContext().getColor(R.color.light1))

            navController.addOnDestinationChangedListener { _, destination, _ ->
                bottomNavView.menu.findItem(destination.id)?.isChecked = true
            }

            bottomNavView.setOnItemSelectedListener { item ->
                val builder = NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setRestoreState(true)
                    .setPopUpTo(
                        navController.graph.startDestinationId,
                        inclusive = false,
                        saveState = true
                    )
                val options = builder.build()
                try {
                    navController.navigate(item.itemId, null, options)
                    true
                } catch (e: IllegalArgumentException) {
                    false
                }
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
        // Opcional: Ocultar el timer al salir del modo juego si quieres
        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.GONE

        _binding = null
    }
}
