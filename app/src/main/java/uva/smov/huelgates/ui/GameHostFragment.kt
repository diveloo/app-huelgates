package uva.smov.huelgates.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentGameHostBinding // 1. Importa el View Binding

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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // BUSCA EL CONTENEDOR USANDO 'binding' (referencia al layout del fragmento)
        val bottomNavContainer = binding.bottomNavContainer

        // Busca el NavController del NavHost que está DENTRO de este fragmento
        val navHostFragment = childFragmentManager.findFragmentById(R.id.game_nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Solo crear la barra si el contenedor está vacío para evitar duplicados
        if (bottomNavContainer.childCount == 0) {
            // Crea la BottomNavigationView aplicando el estilo desde el constructor
            val bottomNavView = BottomNavigationView(requireContext(), null, 0, R.style.GameBottomNavigationView)

            // ★★★ SOLUCIÓN DEFINITIVA ★★★
            // Forzamos el color de fondo por código para anular cualquier valor del tema DayNight.
            bottomNavView.setBackgroundColor(requireContext().getColor(R.color.light1))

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
        _binding = null // Limpia la referencia para evitar fugas de memoria
    }
}
