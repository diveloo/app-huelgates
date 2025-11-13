package uva.smov.huelgates.ui.crearequipo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputLayout
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCrearEquipoBinding

class CrearEquipoFragment : Fragment() {

    private var _binding: FragmentCrearEquipoBinding? = null
    private val binding get() = _binding!!

    // Lista para gestionar los campos de jugador
    private lateinit var playerFields: List<TextInputLayout>
    private var currentPlayerCount = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val crearEquipoViewModel =
            ViewModelProvider(this).get(CrearEquipoViewModel::class.java)

        _binding = FragmentCrearEquipoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializamos la lista con los layouts de los jugadores
        playerFields = listOf(
            binding.jugador1Layout,
            binding.jugador2Layout,
            binding.jugador3Layout,
            binding.jugador4Layout
        )

        // Configuración del listener para el botón "Añadir Jugador"
        binding.addPlayerButton.setOnClickListener {
            addPlayerField()
        }

        // Configuración del listener para el botón "Comenzar la aventura"
        binding.startAdventureButton.setOnClickListener {
            // Aquí irá la lógica para guardar los nombres y navegar a la siguiente pantalla
            // Por ejemplo:
            findNavController().navigate(R.id.action_crearEquipo_to_game)
        }
    }

    private fun addPlayerField() {
        // Si ya hemos mostrado 4 jugadores, no hacemos nada
        if (currentPlayerCount >= playerFields.size) {
            binding.addPlayerButton.isEnabled = false // Opcional: deshabilitar el botón
            return
        }

        // Hacemos visible el siguiente campo de jugador
        playerFields[currentPlayerCount].visibility = View.VISIBLE
        currentPlayerCount++

        // Si después de añadir, ya hemos llegado al máximo, deshabilitamos el botón
        if (currentPlayerCount >= playerFields.size) {
            binding.addPlayerButton.visibility = View.GONE // Ocultamos el botón
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
