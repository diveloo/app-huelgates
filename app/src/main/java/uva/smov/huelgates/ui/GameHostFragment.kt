package uva.smov.huelgates.ui.game // O donde quieras ponerlo

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R

class GameHostFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_game_host, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- MONTAR LA UI PERSISTENTE DEL JUEGO ---
        //val timer = activity?.findViewById<TextView>(R.id.toolbar_timer)
        // timer?.visibility = View.VISIBLE

        val bottomNavContainer = activity?.findViewById<ViewGroup>(R.id.bottom_nav_container)
        val navHostFragment = childFragmentManager.findFragmentById(R.id.game_nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        if (bottomNavContainer != null && bottomNavContainer.childCount == 0) {// Crea la BottomNavigationView aplicando el estilo desde el constructor
            val bottomNavView = BottomNavigationView(requireContext(), null, 0, R.style.GameBottomNavigationView)

            // El resto es solo configuración funcional
            bottomNavView.apply {
                inflateMenu(R.menu.bottom_nav_menu)
                setupWithNavController(navController)
                labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_LABELED
            }

            // Añade la vista ya estilizada al contenedor
            bottomNavContainer.addView(bottomNavView)
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        // --- LIMPIAR LA UI DEL JUEGO AL SALIR ---
        activity?.findViewById<ViewGroup>(R.id.bottom_nav_container)?.removeAllViews()
        //activity?.findViewById<TextView>(R.id.toolbar_timer)?.visibility = View.GONE
    }
}
    