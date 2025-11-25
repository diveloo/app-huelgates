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

    private val viewModel: CrearEquipoViewModel by viewModels()
    private val gameViewModel: GameViewModel by activityViewModels()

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

        binding.addPlayerButton.setOnClickListener { addPlayerField() }

        for (i in playerFields.indices) {
            playerFields[i].setEndIconOnClickListener { removePlayerField(i) }
        }

        binding.startAdventureButton.setOnClickListener {
            val teamName = binding.equipoNameEditText.text.toString().trim()
            
            // Recopilar nombres de jugadores visibles y no vacíos
            val players = mutableListOf<String>()
            for (i in 0 until currentPlayerCount) {
                val name = playerFields[i].editText?.text.toString().trim()
                if (name.isNotEmpty()) {
                    players.add(name)
                }
            }

            val currentTemplateId = gameViewModel.currentTemplateId.value ?: "sBmVIRrlyWfR0gONDafn"
            viewModel.startGame(teamName, players, currentTemplateId)
        }
    }

    private fun setupObservers() {
        viewModel.errorText.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.onErrorShown()
            }
        }

        viewModel.navigateToGame.observe(viewLifecycleOwner) { gameId ->
            gameId?.let {
                // Aquí podrías guardar el ID de la partida en el GameViewModel si fuera necesario
                // gameViewModel.setGameId(it)
                
                // Iniciar la aventura (cronómetro, etc.)
                gameViewModel.iniciarAventura()
                
                findNavController().navigate(R.id.action_crearEquipo_to_game)
                viewModel.onNavigationHandled()
            }
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
             binding.startAdventureButton.isEnabled = !isLoading
             binding.addPlayerButton.isEnabled = !isLoading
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
            binding.addPlayerButton.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
