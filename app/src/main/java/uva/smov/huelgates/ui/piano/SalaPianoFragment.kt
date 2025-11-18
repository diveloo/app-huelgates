// Archivo: app/src/main/java/uva/smov/huelgates/ui/piano/SalaPianoFragment.kt
package uva.smov.huelgates.ui.piano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentSalaPianoBinding

class SalaPianoFragment : Fragment() {

    private var _binding: FragmentSalaPianoBinding? = null
    private val binding get() = _binding!!

    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSalaPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Centra la imagen al iniciar
        binding.horizontalScrollViewPiano.post {
            val imageWidth = binding.salaPianoBackgroundImage.width
            val screenWidth = binding.horizontalScrollViewPiano.width
            if (imageWidth > screenWidth) {
                val scrollTo = (imageWidth - screenWidth) / 2
                binding.horizontalScrollViewPiano.scrollTo(scrollTo, 0)
            }
        }

        // Funcionalidad al pulsar en la partitura
        binding.buttonPartitura.setOnClickListener {
            binding.salaPianoBackgroundImage.setImageResource(R.drawable.piano_vacio)
            // Oculta el botón de la partitura para que no se pueda volver a pulsar
            it.visibility = View.GONE
            // IMPORTANTE: Se elimina la línea que oculta el botón de volver.
            // binding.buttonBackToPasillo.visibility = View.GONE
        }

        // Funcionalidad al botón de volver
        binding.buttonBackToPasillo.setOnClickListener {
            // Comprueba si la imagen actual es la partitura
            if (binding.salaPianoBackgroundImage.drawable.constantState == resources.getDrawable(R.drawable.piano_vacio, null).constantState) {
                // Si es la partitura, vuelve a la imagen de la sala del piano
                binding.salaPianoBackgroundImage.setImageResource(R.drawable.salapiano_sin)
                // Y vuelve a mostrar el botón de la partitura
                binding.buttonPartitura.visibility = View.VISIBLE
            } else {
                // Si no, vuelve al pasillo como antes
                locationViewModel.updateLocation("PASILLO")
                findNavController().popBackStack()
            }
        }

        binding.buttonAbrirCajonPiano.setOnClickListener {
            findNavController().navigate(R.id.action_salaPianoFragment_to_cajonPianoFragment) // Asegúrate de tener esta acción creada en el navigation graph
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
