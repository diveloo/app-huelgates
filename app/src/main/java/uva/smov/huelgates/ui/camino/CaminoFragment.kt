package uva.smov.huelgates.ui.camino // Asegúrate de que el package sea el correcto

import android.media.MediaPlayer // ★ 1. Importa MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels // ★ 2. Importa el delegado de ViewModel
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel // ★ 3. Importa nuestro ViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentCaminoBinding

class CaminoFragment : Fragment() {

    private var _binding: FragmentCaminoBinding? = null
    private val binding get() = _binding!!

    // ★ 4. Obtén la instancia del ViewModel compartido
    private val locationViewModel: LocationViewModel by activityViewModels()

    private var isShovelPicked = false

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
            // ★ Actualiza la ubicación al volver atrás
            locationViewModel.updateLocation("ARCO")
            findNavController().popBackStack()
        }

        // Lógica para la carretilla
        binding.clickAreaCarretilla.setOnClickListener {
            if(!isShovelPicked){
                binding.caminoBackgroundImage.setImageResource(R.drawable.camino2)
                it.visibility = View.GONE
                isShovelPicked = true
            }
        }

        // ★★★ 5. AÑADE LA LÓGICA PARA LA PUERTA DEL MONASTERIO ★★★
        binding.clickAreaPuertaMonasterio.setOnClickListener {
            // 1. Reproduce el sonido de la puerta
            playSound(R.raw.abrir_monasterio)

            // 2. Actualiza la ubicación en el ViewModel
            locationViewModel.updateLocation("PASILLO") // Usamos "PASILLO" como identificador

            // 3. Navega al nuevo fragmento usando la acción que definimos en el nav_graph
            findNavController().navigate(R.id.action_caminoFragment_to_pasilloFragment)
        }
    }

    // ★ 6. Función reutilizable para reproducir sonidos
    private fun playSound(soundId: Int) {
        context?.let { ctx ->
            val mediaPlayer = MediaPlayer.create(ctx, soundId)
            mediaPlayer.setOnCompletionListener { mp ->
                mp.release() // Libera recursos cuando el sonido termina
            }
            mediaPlayer.start()
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
