package uva.smov.huelgates.ui.camino // Asegúrate de que el package sea el correcto

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCaminoBinding // Importa el ViewBinding generado

class CaminoFragment : Fragment() {

    private var _binding: FragmentCaminoBinding? = null
    // Esta propiedad solo es válida entre onCreateView y onDestroyView.
    private val binding get() = _binding!!

    private var isShovelPicked = false;

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaminoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar el listener para el botón de volver
        binding.buttonBackToArco.setOnClickListener {
            // Navega hacia atrás en el stack de navegación.
            // Esto te llevará al fragmento anterior (el del arco).
            findNavController().popBackStack()
        }

        // Aquí puedes añadir la lógica para otros elementos interactivos
        // Por ejemplo, si la carretilla fuera un botón:
        binding.clickAreaCarretilla.setOnClickListener {
            if(!isShovelPicked){
                binding.caminoBackgroundImage.setImageResource(R.drawable.camino2)

                it.visibility = View.GONE

                isShovelPicked = true;
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
