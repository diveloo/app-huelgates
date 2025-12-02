package uva.smov.huelgates.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController // Usar esta extensión de Kotlin es mejor
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    // Esta propiedad es válida solo entre onCreateView y onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón "Comenzar la Aventura" -> Ir a Código de Juego
        binding.button.setOnClickListener {
            findNavController().navigate(R.id.action_nav_home_to_nav_codigo_juego)
        }

        // Botón "Crear Aventura" -> Ir a Narrativa (o donde definas)
        binding.buttonCreateAdventure.setOnClickListener {
            findNavController().navigate(R.id.action_nav_home_to_nav_inicio_sesion)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
