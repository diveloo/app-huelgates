package uva.smov.huelgates

import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.navigation.NavigationView
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import uva.smov.huelgates.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    // En MainActivity.kt, dentro de onCreate()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Configura la Toolbar
        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // 2. Encuentra tu ImageView y asígnale el click listener
        val rightIcon = binding.appBarMain.toolbar.findViewById<ImageView>(R.id.toolbar_icon_right)
        rightIcon.setOnClickListener {
            // Tu lógica de click aquí
            Toast.makeText(this, "Icono pulsado", Toast.LENGTH_SHORT).show()
        }

        val hamburgerIcon = binding.appBarMain.toolbar.findViewById<ImageButton>(R.id.toolbar_hamburger_icon)

        // 2. Asígnale un listener que abra el menú lateral (DrawerLayout)
        hamburgerIcon.setOnClickListener {
            binding.drawerLayout.open()
        }
        // ======================================================================

        // --- CONFIGURACIÓN DE LA NAVEGACIÓN ---
        val navView: NavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_content_main)

        // Conecta el NavigationView al NavController para que los clics en el menú funcionen
        navView.setupWithNavController(navController)
        // ... tu código de NavController y AppBarConfiguration va aquí ...
        // setupActionBarWithNavController(navController, appBarConfiguration)
        // navView.setupWithNavController(navController)

        // 3. (IMPORTANTE) Centra el icono de hamburguesa que añade "setupActionBarWithNavController"
        binding.appBarMain.toolbar.post {
            for (i in 0 until binding.appBarMain.toolbar.childCount) {
                val child = binding.appBarMain.toolbar.getChildAt(i)
                // El icono hamburguesa es un ImageButton, lo buscamos.
                if (child is androidx.appcompat.widget.AppCompatImageButton) {
                    val params = child.layoutParams as Toolbar.LayoutParams
                    params.gravity = Gravity.CENTER_VERTICAL
                    child.layoutParams = params
                    break // Salimos al encontrarlo
                }
            }
        }
    }

    // 4. Elimina o vacía los métodos de menú
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Ya no inflamos nada. Puedes borrar este método o retornas true.
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Ya no se usa para el icono. Puedes borrar el contenido o el método.
        return super.onOptionsItemSelected(item)
    }


    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}