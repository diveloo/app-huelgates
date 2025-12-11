package uva.smov.huelgates.ui.crearEquipo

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

    private val gameViewModel: GameViewModel by activityViewModels()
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
        setupListeners()
        setupObservers()
    }

    private fun setupUI() {
        playerFields = listOf(
            binding.jugador1Layout,
            binding.jugador2Layout,
            binding.jugador3Layout,
            binding.jugador4Layout
        )
    }

    private fun setupListeners() {
        binding.startAdventureButton.setOnClickListener {
            crearPartidaYEmpezar()
        }
        binding.addPlayerButton.setOnClickListener {
            addPlayerField()
        }
        for (i in playerFields.indices) {
            playerFields[i].setEndIconOnClickListener { removePlayerField(i) }
        }
    }

    private fun setupObservers() {
        crearEquipoViewModel.gameCreatedEvent.observe(viewLifecycleOwner) { gameId ->
            if (gameId != null) {
                gameViewModel.setCurrentGameId(gameId)
                gameViewModel.resetGameState()
                findNavController().navigate(R.id.action_crearEquipo_to_instrucciones)
                crearEquipoViewModel.onGameCreationHandled()
            }
        }
        crearEquipoViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.startAdventureButton.isEnabled = !isLoading
        }
        crearEquipoViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                crearEquipoViewModel.onErrorHandled()
            }
        }
    }

    private fun crearPartidaYEmpezar() {
        // 1. Limpiar todos los errores previos
        binding.equipoNameLayout.error = null
        playerFields.forEach { it.error = null }

        var hayErrores = false

        // 2. Validar nombre de equipo
        val teamName = binding.equipoNameLayout.editText?.text.toString().trim()
        if (teamName.isBlank()) {
            binding.equipoNameLayout.error = "Este campo es obligatorio"
            hayErrores = true
        }

        // 3. Validar nombres de jugadores
        val playerNames = mutableListOf<String>()
        val visiblePlayerFields = playerFields.take(currentPlayerCount)

        for (field in visiblePlayerFields) {
            val playerName = field.editText?.text.toString().trim()
            if (playerName.isBlank()) {
                field.error = "El nombre no puede estar vacío"
                hayErrores = true
            } else {
                playerNames.add(playerName)
            }
        }

        // 4. Si se encontró algún error, mostrar un solo Toast y salir.
        if (hayErrores) {
            Toast.makeText(context, "Por favor, revisa los campos marcados", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (playerNames.isEmpty()) {
            Toast.makeText(context, "Debes añadir al menos un jugador.", Toast.LENGTH_SHORT).show()
            return
        }

        val templateId = gameViewModel.currentTemplateId.value
        if (templateId == null) {
            Toast.makeText(context, "Error: No se pudo identificar el juego. Vuelve a intentarlo.", Toast.LENGTH_LONG).show()
            return
        }

        crearEquipoViewModel.crearNuevaPartida(templateId, teamName, playerNames)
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
        binding.addPlayerButton.visibility = if (currentPlayerCount >= playerFields.size) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}