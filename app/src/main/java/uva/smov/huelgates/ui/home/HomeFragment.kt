package uva.smov.huelgates.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R // Asegúrate de que R está importado
import uva.smov.huelgates.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    // CAMBIO: Añadimos la lógica del botón aquí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Buscamos el botón por su id a través del binding
        binding.button.setOnClickListener {
            // Usamos el NavController para navegar usando la acción que definimos en el XML
            findNavController().navigate(R.id.action_nav_home_to_nav_narrativa)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
