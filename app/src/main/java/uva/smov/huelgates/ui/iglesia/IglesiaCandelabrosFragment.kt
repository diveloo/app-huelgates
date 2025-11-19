package uva.smov.huelgates.ui.iglesia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.databinding.FragmentIglesiaCandelabrosBinding

// Clase de datos para las preguntas
// type: 0 = FIJO, 1 = VARIABLE
data class CostQuestion(val concept: String, val type: Int)

class IglesiaCandelabrosFragment : Fragment() {

    private var _binding: FragmentIglesiaCandelabrosBinding? = null
    private val binding get() = _binding!!

    // Variables del juego
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0
    private val TOTAL_QUESTIONS = 6
    private var isQuizCompleted = false

    // 0 = Coste Fijo, 1 = Coste Variable
    private val TYPE_FIJO = 0
    private val TYPE_VARIABLE = 1

    // Lista de 6 preguntas
    private val questionsList = listOf(
        CostQuestion("Alquiler mensual del local", TYPE_FIJO),
        CostQuestion("Materia prima (harina para pan)", TYPE_VARIABLE),
        CostQuestion("Salario del personal de seguridad", TYPE_FIJO),
        CostQuestion("Comisiones de venta por producto", TYPE_VARIABLE),
        CostQuestion("Seguro anual contra incendios", TYPE_FIJO),
        CostQuestion("Gastos de envío de pedidos", TYPE_VARIABLE)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIglesiaCandelabrosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Botón Volver
        binding.buttonBackToAltar.setOnClickListener {
            findNavController().popBackStack()
        }

        // 2. Abrir el Quiz (Botón Libro)
        binding.btnLibroCostes.setOnClickListener {
            if(isQuizCompleted) {
                Toast.makeText(context, "Ya has completado este estudio.", Toast.LENGTH_SHORT).show()
            } else {
                startQuiz()
            }
        }

        // 3. Cerrar Quiz
        binding.btnCerrarQuiz.setOnClickListener {
            binding.layoutQuizLibro.visibility = View.GONE
            binding.buttonBackToAltar.visibility = View.VISIBLE
        }

        // 4. Botones de respuesta
        binding.btnFijo.setOnClickListener { checkAnswer(TYPE_FIJO) }
        binding.btnVariable.setOnClickListener { checkAnswer(TYPE_VARIABLE) }
    }

    private fun startQuiz() {
        binding.layoutQuizLibro.visibility = View.VISIBLE
        binding.buttonBackToAltar.visibility = View.GONE

        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun loadQuestion() {
        if (currentQuestionIndex < questionsList.size) {
            val q = questionsList[currentQuestionIndex]

            binding.textQuizProgress.text = "Pregunta ${currentQuestionIndex + 1}/$TOTAL_QUESTIONS"
            binding.textQuizQuestion.text = q.concept
        }
    }

    private fun checkAnswer(selectedType: Int) {
        val currentQ = questionsList[currentQuestionIndex]

        if (selectedType == currentQ.type) {
            // ACIERTO
            correctAnswersCount++
            Toast.makeText(context, "¡Correcto!", Toast.LENGTH_SHORT).show()

            // Avanzar a la siguiente pregunta
            currentQuestionIndex++

            if (currentQuestionIndex >= TOTAL_QUESTIONS) {
                finishQuiz()
            } else {
                loadQuestion()
            }
        } else {
            // FALLO - REINICIO
            Toast.makeText(context, "Incorrecto. ¡Debes empezar de nuevo!", Toast.LENGTH_LONG).show()

            // Reiniciamos el test desde el principio
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }


    private fun finishQuiz() {
        binding.layoutQuizLibro.visibility = View.GONE
        binding.buttonBackToAltar.visibility = View.VISIBLE

        if (correctAnswersCount == TOTAL_QUESTIONS) {
            // VICTORIA (6 de 6)
            isQuizCompleted = true
            Toast.makeText(context, "¡Excelente! Has clasificado todos los costes.", Toast.LENGTH_LONG).show()

            // Aquí puedes dar una recompensa o pista
            // Ejemplo: InventoryManager.addPista("Clave del libro")

        } else {
            // DERROTA
            Toast.makeText(context, "Has fallado ${TOTAL_QUESTIONS - correctAnswersCount}. ¡Inténtalo de nuevo!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
