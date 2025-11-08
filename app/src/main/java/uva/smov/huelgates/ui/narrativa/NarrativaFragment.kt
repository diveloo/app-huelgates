package uva.smov.huelgates.ui.narrativa

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentNarrativaBinding

// CAMBIO 1: La clase ahora hereda de Fragment, no de AppCompatActivity
class NarrativaFragment : Fragment() {

    // CAMBIO 2: La variable _binding y binding ahora usan el tipo del Fragment
    private var _binding: FragmentNarrativaBinding? = null
    private val binding get() = _binding!!

    // CAMBIO 3: Se usa onCreateView para inflar el layout del Fragment
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Asegúrate de que tu archivo de layout se llama 'fragment_narrativa.xml'
        _binding = FragmentNarrativaBinding.inflate(inflater, container, false)
        return binding.root
    }

    // CAMBIO 4: Toda la lógica va en onViewCreated
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- LÓGICA PARA MOSTRAR EL TEXTO CON FORMATO ---
        // Esto lee el texto desde strings.xml y aplica las negritas y saltos de línea.
        val textoConEtiquetasHtml = getString(R.string.narrativa_introduccion)
        val textoFormateado = Html.fromHtml(textoConEtiquetasHtml, Html.FROM_HTML_MODE_LEGACY)
        binding.narrativeText.text = textoFormateado

        // --- LÓGICA DEL BOTÓN "CONTINUAR" ---
        binding.continueButton.setOnClickListener {
            // Este es el momento de navegar a la siguiente pantalla.
            // Como 'crear_equipo' no existe, lo dejamos comentado.
            // Cuando tengas la siguiente pantalla, la navegación sería así:
            // findNavController().navigate(R.id.action_narrativa_to_siguiente_pantalla)
        }
    }

    // CAMBIO 5: Se usa onDestroyView para limpiar la referencia al binding
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}