package uva.smov.huelgates.ui.piano

import android.media.SoundPool
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentPianoBinding

class PianoFragment : Fragment() {

    private var _binding: FragmentPianoBinding? = null
    private val binding get() = _binding!!

    // Variables de Sonido
    private lateinit var soundPool: SoundPool
    private val soundMap = mutableMapOf<Int, Int>() // Mapa para vincular Tecla -> ID de sonido cargado

    // Variable para almacenar lo que escribe el usuario
    private var inputActual = ""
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

        // Inicializar el sistema de sonido
        initSoundPool()

        // 1. Click en la partitura -> Abrir el puzle
        binding.partituraBackground.setOnClickListener {
            binding.layoutPuzzlePiano.visibility = View.VISIBLE
            binding.buttonBackToSala.visibility = View.GONE
            inputActual = ""
            actualizarPantalla()
        }

        // 2. Botón para cerrar el puzle
        binding.btnCerrarPuzle.setOnClickListener {
            binding.layoutPuzzlePiano.visibility = View.GONE
            binding.buttonBackToSala.visibility = View.VISIBLE
        }

        // 3. Botón Volver
        binding.buttonBackToSala.setOnClickListener {
            findNavController().popBackStack()
        }

        // 4. Configurar el teclado numérico
        configurarTeclado()
    }

    private fun initSoundPool() {
        // Creamos el SoundPool (máximo 5 sonidos simultáneos para acordes o rapidez)
        soundPool = SoundPool.Builder().setMaxStreams(5).build()

        // Cargar los sonidos desde la carpeta res/raw
        // Asegúrate de tener estos archivos o cambia los nombres
        soundMap[0] = soundPool.load(context, R.raw.nota_do, 1)
        soundMap[1] = soundPool.load(context, R.raw.nota_re, 1)
        soundMap[2] = soundPool.load(context, R.raw.nota_mi, 1)
        soundMap[3] = soundPool.load(context, R.raw.nota_fa, 1)
        soundMap[4] = soundPool.load(context, R.raw.nota_sol, 1)
        soundMap[5] = soundPool.load(context, R.raw.nota_la, 1)
        soundMap[6] = soundPool.load(context, R.raw.nota_si, 1)
        soundMap[7] = soundPool.load(context, R.raw.nota_do_alto, 1) // Do octava alta
        soundMap[8] = soundPool.load(context, R.raw.nota_re_alto, 1)
        soundMap[9] = soundPool.load(context, R.raw.nota_mi_alto, 1)
    }

    private fun reproducirNota(numero: Int) {
        val soundId = soundMap[numero]
        if (soundId != null) {
            // play(id, volumenIzq, volumenDer, prioridad, loop, velocidad)
            soundPool.play(soundId, 1f, 1f, 0, 0, 1f)
        }
    }

    private fun configurarTeclado() {
        // Mapa de botones a números enteros para saber qué nota tocar
        val botonesMap = mapOf(
            binding.btn0 to 0, binding.btn1 to 1, binding.btn2 to 2, binding.btn3 to 3,
            binding.btn4 to 4, binding.btn5 to 5, binding.btn6 to 6, binding.btn7 to 7,
            binding.btn8 to 8, binding.btn9 to 9
        )

        botonesMap.forEach { (boton, numero) ->
            boton.setOnClickListener {
                // 1. Reproducir sonido
                reproducirNota(numero)

                // 2. Lógica del puzle
                if (inputActual.length < 6) {
                    inputActual += numero.toString()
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
            binding.layoutPuzzlePiano.visibility = View.GONE
            binding.buttonBackToSala.visibility = View.VISIBLE
            // Aquí tu lógica de premio...
        } else {
            Toast.makeText(context, "Melodía incorrecta", Toast.LENGTH_SHORT).show()
            inputActual = ""
            actualizarPantalla()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Importante: Liberar memoria del SoundPool
        soundPool.release()
        _binding = null
    }
}
