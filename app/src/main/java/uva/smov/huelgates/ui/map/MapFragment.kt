package uva.smov.huelgates.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import uva.smov.huelgates.LocationViewModel
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentMapBinding

class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    // Obtén la instancia del ViewModel compartido que vive en la MainActivity
    private val locationViewModel: LocationViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Infla el layout usando ViewBinding
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observa el LiveData del ViewModel.
        // El código dentro de este bloque se ejecutará cada vez que la ubicación cambie
        // y también la primera vez que se observa.
        locationViewModel.currentLocation.observe(viewLifecycleOwner) { locationName ->
            // El LiveData ahora emite un String (ej. "ARCO", "CAMINO")
            updateMapIndicators(locationName)
        }
    }

    // Esta es la función clave que actualiza los indicadores visuales
    private fun updateMapIndicators(locationName: String) {
        // Primero, resetea todos los indicadores al estado "vacío"
        binding.indicatorArco.setImageResource(R.drawable.indicator_location_empty)
        binding.indicatorCamino.setImageResource(R.drawable.indicator_location_empty)
        binding.indicatorClaustro.setImageResource(R.drawable.indicator_location_empty)
        binding.indicatorSotano.setImageResource(R.drawable.indicator_location_empty)
        binding.indicatorIglesia.setImageResource(R.drawable.indicator_location_empty)
        binding.indicatorPiano.setImageResource(R.drawable.indicator_location_empty)
        binding.indicatorSepulcro.setImageResource(R.drawable.indicator_location_empty)
        // Añade aquí el resto de indicadores que tengas (ej. binding.indicatorTuSala.setImageResource(...))

        // Luego, establece el indicador "seleccionado" solo para la ubicación actual usando el String
        when (locationName) {
            getString(R.string.location_arco) -> binding.indicatorArco.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_camino) -> binding.indicatorCamino.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_claustro) -> binding.indicatorClaustro.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_sotano) -> binding.indicatorSotano.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_iglesia) -> binding.indicatorIglesia.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_piano) -> binding.indicatorPiano.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_sepulcro) -> binding.indicatorSepulcro.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_capitular) -> binding.indicatorCapitular.setImageResource(R.drawable.indicator_location)
            getString(R.string.location_pasillo) -> binding.indicatorPasillo.setImageResource(R.drawable.indicator_location)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Libera la referencia al binding para evitar memory leaks
        _binding = null
    }
}
