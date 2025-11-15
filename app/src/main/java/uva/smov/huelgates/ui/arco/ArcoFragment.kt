package uva.smov.huelgates.ui.arco

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArcoBinding // 1. Importa el View Binding

class ArcoFragment : Fragment() {

    private var _binding: FragmentArcoBinding? = null
    // Esta propiedad solo es válida entre onCreateView y onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArcoBinding.inflate(inflater, container, false) // 2. Infla la vista con View Binding
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 3. Añade el código para centrar la imagen
        // Usamos post para asegurarnos de que la vista ya se ha medido y dibujado en la pantalla.
        binding.horizontalScrollView.post {
            // Calculamos el ancho total de la imagen
            val imageWidth = binding.imageView3.width
            // Calculamos el ancho de la pantalla visible dentro del ScrollView
            val screenWidth = binding.horizontalScrollView.width

            // Si la imagen es más ancha que la pantalla, la centramos
            if (imageWidth > screenWidth) {
                // La posición para centrar es (ancho total - ancho pantalla) / 2
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollView.scrollTo(scrollTo, 0)
            }
        }

        binding.buttonToCamino.setOnClickListener {
            // Navega hacia CaminoFragment usando la acción que definimos
            findNavController().navigate(R.id.action_arcoFragment_to_caminoFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // 4. Limpia la referencia al binding para evitar fugas de memoria
    }
}
