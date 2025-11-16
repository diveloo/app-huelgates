package uva.smov.huelgates.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isEmpty
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentGameHostBinding

class GameHostFragment : Fragment() {

    private var _binding: FragmentGameHostBinding? = null
    // Esta propiedad solo es válida entre onCreateView y onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameHostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lógica de la UI (contador y BottomNavigationView) sin cambios...
        val timerTextView = activity?.findViewById<TextView>(R.id.toolbar_timer)
        timerTextView?.visibility = View.VISIBLE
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
        // ★ CORRECCIÓN: Llama a start() en lugar de resume() ★
        // Esto iniciará la música la primera vez que se entre al fragmento
        // (si la preferencia está activada) y la reanudará las veces siguientes.
        SoundManager.startMusic(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        // Consideración: Si este es el único fragmento con música, aquí se podría
        // llamar a MusicManager.release(), pero si se navega a otro fragmento y
        // luego se vuelve, la música se crearía de nuevo. La gestión en MainActivity
        // para release() sigue siendo la más robusta para evitar fugas al cerrar la app.
    }
}
