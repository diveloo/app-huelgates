package uva.smov.huelgates.ui.arco

import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArcoBinding

class ArcoFragment : Fragment() {

    private var _binding: FragmentArcoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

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

        binding.horizontalScrollView.post {
            val imageWidth = binding.imageView3.width
            val screenWidth = binding.horizontalScrollView.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollView.scrollTo(scrollTo, 0)
            }
        }

        binding.buttonToCamino.setOnClickListener {
            playSound()

            // ★ ESTE ES EL CAMBIO CLAVE ★
            // Ahora actualizamos la ubicación con una etiqueta String.
            locationViewModel.updateLocation("CAMINO")

            // La navegación sigue funcionando igual.
            findNavController().navigate(R.id.action_arcoFragment_to_caminoFragment)
        }
    }

    private fun playSound() {
        context?.let { ctx ->
            val mediaPlayer = MediaPlayer.create(ctx, R.raw.footsteps)
            mediaPlayer.setOnCompletionListener { mp ->
                mp.release()
            }
            mediaPlayer.start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
