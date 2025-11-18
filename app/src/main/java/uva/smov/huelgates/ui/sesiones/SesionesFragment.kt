package uva.smov.huelgates.ui.sesiones

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import uva.smov.huelgates.databinding.FragmentSesionesBinding

class SesionesFragment : Fragment() {

    private var _binding: FragmentSesionesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSesionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Configurar RecyclerView con datos de prueba
        val datosPrueba = listOf(
            Sesion("Sesión 4º ESO", "50 MIN", "47893"),
            Sesion("Sesión 3º ESO", "30 MIN", "92661"),
            Sesion("Sesión 1º BACH", "90 MIN", "61728", activa = true), // Una activa por defecto
            Sesion("Sesión 2º ESO", "40 MIN", "20192")
        )

        val adapter = SesionesAdapter(datosPrueba)
        binding.recyclerSesiones.layoutManager = LinearLayoutManager(context)
        binding.recyclerSesiones.adapter = adapter

        // 2. Botón Nueva Sesión
        binding.btnNuevaSesion.setOnClickListener {
            Toast.makeText(context, "Crear nueva sesión...", Toast.LENGTH_SHORT).show()
            // Aquí navegarías al fragmento de crear sesión si existiera
        }

        // 3. Botón Atrás
        binding.btnBackSesiones.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
