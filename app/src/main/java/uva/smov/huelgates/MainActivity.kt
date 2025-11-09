package uva.smov.huelgates

import android.os.Bundle
import androidx.core.view.GravityCompat
import com.google.android.material.navigation.NavigationView
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import uva.smov.huelgates.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_content_main)

        // --- SOLUCIÓN DEFINITIVA: NAVEGACIÓN MANUAL DEL MENÚ ---
        // Reemplazamos setupWithNavController por este código manual que sí funciona.
        navView.setNavigationItemSelectedListener { menuItem ->
            // Esta función se encarga de navegar y de limpiar la pila al volver a home.
            val handled = NavigationUI.onNavDestinationSelected(menuItem, navController)

            // Si la navegación se realizó, cerramos el menú.
            if (handled) {
                drawerLayout.closeDrawer(GravityCompat.START)
            }

            handled
        }

        // Esto ya estaba bien: configura tu botón para abrir el menú.
        binding.appBarMain.toolbarHamburgerIcon.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }
}
