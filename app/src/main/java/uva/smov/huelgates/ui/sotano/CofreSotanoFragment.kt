package uva.smov.huelgates.ui.sotano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R 
import uva.smov.huelgates.databinding.FragmentCofreSotanoBinding
import uva.smov.huelgates.ui.GameViewModel
import uva.smov.huelgates.ui.SoundManager

class CofreSotanoFragment : Fragment() {

    private var _binding: FragmentCofreSotanoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()
    private val gameViewModel: GameViewModel by activityViewModels()
    private val viewModel: CofreSotanoViewModel by viewModels {
        CofreSotanoViewModelFactory(gameViewModel)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCofreSotanoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        setupObservers()
    }

    override fun onResume() {
        super.onResume()
        // Comprobar el estado cada vez que se vuelve a esta pantalla
        viewModel.checkPuzzleState()
    }

    private fun setupListeners() {
        binding.buttonBackToSotano.setOnClickListener {
            locationViewModel.updateLocation("SOTANO")
            findNavController().popBackStack()
        }

        binding.cofreBackground.setOnClickListener {
            // Solo navega al puzle si aún no está resuelto
            if (gameViewModel.isSotanoPuzzleSolved.value != true) {
                findNavController().navigate(R.id.action_cofreSotanoFragment_to_cofrePuzzleFragment)
            }
        }

        binding.buttonGemaVerde.setOnClickListener {
            viewModel.onGemClicked()
        }
    }

    private fun setupObservers() {
        viewModel.backgroundImage.observe(viewLifecycleOwner) { resId ->
            binding.cofreBackground.setImageResource(resId)
        }

        viewModel.isGemVisible.observe(viewLifecycleOwner) { isVisible ->
            binding.buttonGemaVerde.visibility = if (isVisible) View.VISIBLE else View.GONE
        }

        viewModel.messageEvent.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.onMessageHandled()
            }
        }

        viewModel.soundEvent.observe(viewLifecycleOwner) { sound ->
            sound?.let {
                SoundManager.playSound(requireContext(), it)
                viewModel.onSoundHandled()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
