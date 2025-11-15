package uva.smov.huelgates.ui.arco

import android.media.MediaPlayer // ★★★ 1. Importa la clase MediaPlayer ★★★
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArcoBinding

class ArcoFragment : Fragment() {

    private var _binding: FragmentArcoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArcoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tu código para centrar el ScrollView
        binding.horizontalScrollView.post {
            val imageWidth = binding.imageView3.width
            val screenWidth = binding.horizontalScrollView.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollView.scrollTo(scrollTo, 0)
            }
        }

        binding.buttonToCamino.setOnClickListener {
            // ★★★ 2. Llama a la función para reproducir el sonido ★★★
            playSound()

            // Navega al siguiente fragmento
            findNavController().navigate(R.id.action_arcoFragment_to_caminoFragment)
        }
    }

    // ★★★ 3. Crea la función para reproducir el sonido ★★★
    private fun playSound() {
        // Obtenemos el contexto de forma segura
        context?.let { ctx ->
            // Creamos una instancia de MediaPlayer con nuestro recurso de sonido
            val mediaPlayer = MediaPlayer.create(ctx, R.raw.footsteps) // Usa el nombre de tu archivo

            // Es una buena práctica liberar los recursos cuando el sonido termina
            mediaPlayer.setOnCompletionListener { mp ->
                mp.release()
            }

            // Iniciamos la reproducción
            mediaPlayer.start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
