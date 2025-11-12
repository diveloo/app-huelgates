package uva.smov.huelgates.ui.game

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R

class GameFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- MONTAR LA UI DEL JUEGO ---


        // 2. Encuentra el contenedor para la barra de navegación
        val bottomNavContainer = activity?.findViewById<ViewGroup>(R.id.bottom_nav_container)

        // 3. Si el contenedor existe y está vacío, crea y añade la BottomNavigationView
        if (bottomNavContainer != null && bottomNavContainer.childCount == 0) {
            val bottomNavView = BottomNavigationView(requireContext()).apply {
                inflateMenu(R.menu.bottom_nav_menu)
                setupWithNavController(findNavController())
                // Opcional: Dale un color de fondo si es necesario
                setBackgroundColor(resources.getColor(R.color.light3, null))

                labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_LABELED
            }
            bottomNavContainer.addView(bottomNavView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        // --- LIMPIAR LA UI DEL JUEGO AL SALIR ---

        // 1. Limpia la barra de navegación para que no persista en otras pantallas
        val bottomNavContainer = activity?.findViewById<ViewGroup>(R.id.bottom_nav_container)
        bottomNavContainer?.removeAllViews()

    }
}
