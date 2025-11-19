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

    private lateinit var playerFields: List<TextInputLayout>
    private var currentPlayerCount = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val crearEquipoViewModel = ViewModelProvider(this).get(CrearEquipoViewModel::class.java)
        _binding = FragmentCrearEquipoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        playerFields = listOf(
            binding.jugador1Layout, // index 0
            binding.jugador2Layout, // index 1
            binding.jugador3Layout, // index 2
            binding.jugador4Layout  // index 3
        )

        // Configurar botón de añadir
        binding.addPlayerButton.setOnClickListener {
            addPlayerField()
        }

        // Configurar botones de eliminar (Solo para jugadores 2, 3 y 4)
        // Empezamos en index 1 porque el Jugador 1 no se suele eliminar
        for (i in playerFields.indices) {
            playerFields[i].setEndIconOnClickListener {
                removePlayerField(i)
            }
        }

        binding.startAdventureButton.setOnClickListener {
            findNavController().navigate(R.id.action_crearEquipo_to_game)
        }
    }

    private fun addPlayerField() {
        if (currentPlayerCount >= playerFields.size) return

        // Hacemos visible el siguiente campo
        playerFields[currentPlayerCount].visibility = View.VISIBLE
        currentPlayerCount++

        refreshAddButtonState()
    }

    private fun removePlayerField(indexToRemove: Int) {
        // Caso especial: Si intentamos borrar el último jugador que queda visible
        // (es decir, solo hay 1 jugador activo), no lo ocultamos, solo borramos texto.
        if (currentPlayerCount == 1) {
            playerFields[0].editText?.text?.clear()
            return
        }

        // 1. Desplazar los textos de los jugadores inferiores hacia arriba
        for (i in indexToRemove until currentPlayerCount - 1) {
            val nextPlayerText = playerFields[i + 1].editText?.text.toString()
            playerFields[i].editText?.setText(nextPlayerText)
        }

        // 2. Limpiar el último campo que estaba visible
        val lastVisibleIndex = currentPlayerCount - 1
        playerFields[lastVisibleIndex].editText?.text?.clear()
        playerFields[lastVisibleIndex].visibility = View.GONE

        // 3. Reducir el contador
        currentPlayerCount--

        refreshAddButtonState()
    }

    private fun refreshAddButtonState() {
        // Controla la visibilidad/estado del botón añadir
        if (currentPlayerCount >= playerFields.size) {
            binding.addPlayerButton.visibility = View.GONE
        } else {
            binding.addPlayerButton.visibility = View.VISIBLE
            binding.addPlayerButton.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
