package uva.smov.huelgates.ui.piano

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentPianoBinding // Asegúrate de que el nombre coincide con tu XML

class PianoFragment : Fragment() {

    private var _binding: FragmentPianoBinding? = null
    private val binding get() = _binding!!

    // Variable para almacenar lo que escribe el usuario
    private var inputActual = ""
    // La respuesta correcta al problema de economía
    private val RESPUESTA_CORRECTA = "1500"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPianoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Click en la partitura -> Abrir el puzle
        binding.partituraBackground.setOnClickListener {
            binding.layoutPuzzlePiano.visibility = View.VISIBLE
            binding.buttonBackToSala.visibility = View.GONE // Ocultar botón de atrás
            inputActual = ""
            actualizarPantalla()
        }

        // 2. Botón para cerrar el puzle (la X de arriba)
        binding.btnCerrarPuzle.setOnClickListener {
            binding.layoutPuzzlePiano.visibility = View.GONE
            binding.buttonBackToSala.visibility = View.VISIBLE
        }

        // 3. Botón Volver (Solo visible si el puzle está cerrado)
        binding.buttonBackToSala.setOnClickListener {
            findNavController().popBackStack()
        }

        // 4. Configurar el teclado numérico
        configurarTeclado()
    }

    private fun configurarTeclado() {
        val botonesNumeros = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3,
            binding.btn4, binding.btn5, binding.btn6, binding.btn7,
            binding.btn8, binding.btn9
        )

        // Asignar listener a todos los números
        botonesNumeros.forEach { boton ->
            boton.setOnClickListener {
                if (inputActual.length < 6) { // Límite de caracteres
                    inputActual += boton.text
                    actualizarPantalla()
                }
            }
        }

        // Botón Borrar (C)
        binding.btnClear.setOnClickListener {
            inputActual = ""
            actualizarPantalla()
        }

        // Botón Aceptar (OK)
        binding.btnOk.setOnClickListener {
            verificarRespuesta()
        }
    }

    private fun actualizarPantalla() {
        binding.textDisplayNumeros.text = inputActual
    }

    private fun verificarRespuesta() {
        if (inputActual == RESPUESTA_CORRECTA) {
            Toast.makeText(context, "¡Correcto!", Toast.LENGTH_SHORT).show()

            // AQUÍ PONES LA LÓGICA DE VICTORIA
            // Ejemplo: Navegar, dar un objeto, reproducir sonido...
            binding.layoutPuzzlePiano.visibility = View.GONE
            binding.buttonBackToSala.visibility = View.VISIBLE

        } else {
            Toast.makeText(context, "Respuesta incorrecta", Toast.LENGTH_SHORT).show()
            inputActual = "" // Borrar al fallar
            actualizarPantalla()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
