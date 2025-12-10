package uva.smov.huelgates

import android.os.Bundle
import androidx.activity.viewModels // ★ 1. AÑADE ESTA IMPORTACIÓN
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI
import com.google.android.material.navigation.NavigationView
import uva.smov.huelgates.databinding.ActivityMainBinding
import uva.smov.huelgates.ui.SoundManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    // ★ 2. AÑADE ESTA LÍNEA PARA INSTANCIAR EL VIEWMODEL
    private val locationViewModel: LocationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_content_main)

        // --- SOLUCIÓN DEFINITIVA: NAVEGACIÓN MANUAL DEL MENÚ ---
        // Reemplazamos setupWithNavController por este código manual que sí funciona.
        // --- SOLUCIÓN DEFINITIVA: NAVEGACIÓN MANUAL DEL MENÚ ---
        navView.setNavigationItemSelectedListener { menuItem ->
            // 1. CIERRA EL MENÚ INCONDICIONALMENTE
            // Esto asegura que el menú siempre se oculte al pulsar una opción.
            drawerLayout.closeDrawer(GravityCompat.START)

            // 2. REALIZA LA NAVEGACIÓN
            // Esta función se encarga de navegar y de limpiar la pila al volver a home.
            val handled = NavigationUI.onNavDestinationSelected(menuItem, navController)

            // 3. Devuelve si la navegación se manejó.
            handled
        }

        // Esto ya estaba bien: configura tu botón para abrir el menú.
        binding.appBarMain.toolbarHamburgerIcon.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    override fun onResume() {
        super.onResume()
        // Reanudamos la música si ya estaba iniciada (si el juego comenzó)
        SoundManager.resumeMusicIfStarted(this)
    }

    override fun onPause() {
        super.onPause()
        // Pausamos la música al salir de la app (Home, minimizar)
        SoundManager.pauseMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.releaseMusic()
    }
}
