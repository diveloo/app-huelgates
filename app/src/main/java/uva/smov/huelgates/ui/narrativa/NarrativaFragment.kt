package uva.smov.huelgates.ui.narrativa

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController // ¡IMPORTANTE! Asegúrate de que esta línea exista.
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentNarrativaBinding

class NarrativaFragment : Fragment() {

    private var _binding: FragmentNarrativaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNarrativaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- LÓGICA PARA MOSTRAR EL TEXTO CON FORMATO ---
        val textoConEtiquetasHtml = getString(R.string.narrativa_introduccion)
        val textoFormateado = Html.fromHtml(textoConEtiquetasHtml, Html.FROM_HTML_MODE_LEGACY)
        binding.narrativeText.text = textoFormateado

        // --- LÓGICA DEL BOTÓN "CONTINUAR" ---
        binding.continueButton.setOnClickListener {
            findNavController().navigate(R.id.action_narrativa_to_crearEquipo)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
