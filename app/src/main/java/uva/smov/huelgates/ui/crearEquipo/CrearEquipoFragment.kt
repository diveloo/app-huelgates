// Archivo: /app/src/main/java/uva/smov/huelgates/ui/crearEquipo/CrearEquipoFragment.kt

package uva.smov.huelgates.ui.crearequipo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputLayout
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCrearEquipoBinding
import uva.smov.huelgates.ui.GameViewModel

class CrearEquipoFragment : Fragment() {

    private var _binding: FragmentCrearEquipoBinding? = null
    private val binding get() = _binding!!

    // ViewModel compartido para pasar datos entre fragmentos (templateId y gameId)
    private val gameViewModel: GameViewModel by activityViewModels()

    // ViewModel local para la lógica de esta pantalla (crear la partida en Firestore)
    private val crearEquipoViewModel: CrearEquipoViewModel by viewModels()

    private lateinit var playerFields: List<TextInputLayout>
    private var currentPlayerCount = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearEquipoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupObservers()
    }

    private fun setupUI() {
        playerFields = listOf(
            binding.jugador1Layout,
            binding.jugador2Layout,
            binding.jugador3Layout,
            binding.jugador4Layout
        )

        setupUIListeners()

        binding.startAdventureButton.setOnClickListener {
            crearPartidaYEmpezar()
        }

        setupViewModelObservers()
    }

    private fun crearPartidaYEmpezar() {
        // 1. Recoger el nombre del equipo desde su campo específico y validarlo
        val teamName = binding.equipoNameLayout.editText?.text.toString().trim()
        if (teamName.isEmpty()) {
            Toast.makeText(context, "El nombre del equipo es obligatorio.", Toast.LENGTH_SHORT).show()
            binding.equipoNameLayout.error = "Este campo es obligatorio"
            return // Detenemos la ejecución si está vacío
        } else {
            binding.equipoNameLayout.error = null // Limpiamos el error si estaba puesto
        }

        // 2. Recoger los nombres de los jugadores y validarlos
        val playerNames = playerFields.take(currentPlayerCount)
            .map { it.editText?.text.toString().trim() }
            .filter { it.isNotEmpty() }

        if (playerNames.isEmpty()) {
            Toast.makeText(context, "Debes añadir al menos un jugador.", Toast.LENGTH_SHORT).show()
            binding.jugador1Layout.error = "Este campo es obligatorio"
            return
        } else {
            binding.jugador1Layout.error = null
        }

        // 3. Obtener el ID del template
        val templateId = gameViewModel.currentTemplateId.value
        if (templateId == null) {
            Toast.makeText(context, "Error: No se pudo identificar el juego. Vuelve a intentarlo.", Toast.LENGTH_LONG).show()
            return
        }

        // 4. Llamar al ViewModel con los datos correctos
        crearEquipoViewModel.crearNuevaPartida(templateId, teamName, playerNames)
    }

    private fun setupViewModelObservers() {
        // Observador para el evento de creación de la partida
        crearEquipoViewModel.gameCreatedEvent.observe(viewLifecycleOwner) { gameId ->
            if (gameId != null) {
                gameViewModel.setCurrentGameId(gameId)
                findNavController().navigate(R.id.action_crearEquipo_to_game)
                crearEquipoViewModel.onGameCreationHandled()
            }
        }

        // Observador para mostrar un estado de carga
        crearEquipoViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.startAdventureButton.isEnabled = !isLoading
            // Aquí podrías mostrar un ProgressBar
        }

        // Observador para mostrar errores
        crearEquipoViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                crearEquipoViewModel.onErrorHandled() // Resetear el error
            }
        }
    }

    private fun setupUIListeners() {
        binding.addPlayerButton.setOnClickListener {
            addPlayerField()
        }

        for (i in playerFields.indices) {
            playerFields[i].setEndIconOnClickListener { removePlayerField(i) }
        }
    }

    private fun addPlayerField() {
        if (currentPlayerCount >= playerFields.size) return
        playerFields[currentPlayerCount].visibility = View.VISIBLE
        currentPlayerCount++
        refreshAddButtonState()
    }

    private fun removePlayerField(indexToRemove: Int) {
        if (currentPlayerCount == 1) {
            playerFields[0].editText?.text?.clear()
            return
        }
        for (i in indexToRemove until currentPlayerCount - 1) {
            val nextPlayerText = playerFields[i + 1].editText?.text.toString()
            playerFields[i].editText?.setText(nextPlayerText)
        }
        val lastVisibleIndex = currentPlayerCount - 1
        playerFields[lastVisibleIndex].editText?.text?.clear()
        playerFields[lastVisibleIndex].visibility = View.GONE
        currentPlayerCount--
        refreshAddButtonState()
    }

    private fun refreshAddButtonState() {
        if (currentPlayerCount >= playerFields.size) {
            binding.addPlayerButton.visibility = View.GONE
        } else {
            binding.addPlayerButton.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}