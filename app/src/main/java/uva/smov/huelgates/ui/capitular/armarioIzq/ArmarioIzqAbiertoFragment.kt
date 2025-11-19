package uva.smov.huelgates.ui.capitular.armarioIzq

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentArmarioIzqAbiertoBinding
import uva.smov.huelgates.ui.SoundManager

// Clase simple para guardar los datos de cada pregunta
data class Question(
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int // 0, 1 o 2
)

class ArmarioIzqAbiertoFragment : Fragment() {

    private var _binding: FragmentArmarioIzqAbiertoBinding? = null
    private val binding get() = _binding!!

    // Variables del juego
    private var currentQuestionIndex = 0
    private var correctAnswersCount = 0
    private val TOTAL_QUESTIONS_TO_WIN = 5

    // --- ESTADOS DEL COFRE ---
    private var isChestOpen = false       // ¿Se ha completado el quiz?
    private var isAlicatesPicked = false  // ¿Se han recogido los alicates?

    // Lista de preguntas de economía
    private val questionsList = listOf(
        Question(
            "¿Qué mide el PIB?",
            listOf("El valor de todas las empresas", "El valor monetario de bienes y servicios finales producidos", "El dinero que tiene el gobierno"),
            1
        ),
        Question(
            "¿Qué es el coste de oportunidad?",
            listOf("El coste de producir una unidad más", "El valor de la mejor alternativa rechazada", "El precio de mercado de un bien"),
            1
        ),
        Question(
            "Si aumenta la demanda y la oferta se mantiene constante, el precio...",
            listOf("Sube", "Baja", "Se mantiene igual"),
            0
        ),
        Question(
            "¿Qué es la inflación?",
            listOf("La bajada generalizada de precios", "El aumento de la producción", "El aumento generalizado y sostenido de los precios"),
            2
        ),
        Question(
            "¿Qué mercado tiene un único vendedor?",
            listOf("Oligopolio", "Monopolio", "Competencia Perfecta"),
            1
        ),
        Question(
            "El punto donde se cruzan oferta y demanda se llama:",
            listOf("Punto de ruptura", "Punto de equilibrio", "Punto muerto"),
            1
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArmarioIzqAbiertoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Botón Volver
        binding.buttonBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // 2. Interacción con el COFRE (Gestiona los 3 estados)
        binding.buttonClickCofre.setOnClickListener {

            if (!isChestOpen) {
                // ESTADO 1: Cofre Cerrado -> Iniciar Quiz
                startQuiz()
            }
            else if (!isAlicatesPicked) {
                // ESTADO 2: Cofre Abierto con Alicates -> Coger Alicates
                pickUpAlicates()
            }
            else {
                // ESTADO 3: Cofre Vacío -> Mensaje informativo
                Toast.makeText(context, "El cofre ya está vacío.", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Botón Cerrar Quiz (X)
        binding.btnCerrarQuiz.setOnClickListener {
            binding.layoutQuizContainer.visibility = View.GONE
            binding.buttonBack.visibility = View.VISIBLE
        }

        // 4. Listeners para las opciones
        binding.btnOption1.setOnClickListener { checkAnswer(0) }
        binding.btnOption2.setOnClickListener { checkAnswer(1) }
        binding.btnOption3.setOnClickListener { checkAnswer(2) }
    }

    private fun startQuiz() {
        binding.layoutQuizContainer.visibility = View.VISIBLE
        binding.buttonBack.visibility = View.GONE
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    private fun loadQuestion() {
        if (currentQuestionIndex >= questionsList.size) {
            currentQuestionIndex = 0
        }
        val q = questionsList[currentQuestionIndex]

        binding.textQuizProgress.text = "Pregunta ${correctAnswersCount + 1}/$TOTAL_QUESTIONS_TO_WIN"
        binding.textQuizQuestion.text = q.text
        binding.btnOption1.text = q.options[0]
        binding.btnOption2.text = q.options[1]
        binding.btnOption3.text = q.options[2]
    }

    private fun checkAnswer(selectedType: Int) {
        val currentQ = questionsList[currentQuestionIndex]

        // CAMBIO AQUÍ: Usamos correctOptionIndex en vez de type
        if (selectedType == currentQ.correctOptionIndex) {
            // ACIERTO
            correctAnswersCount++
            Toast.makeText(context, "¡Correcto!", Toast.LENGTH_SHORT).show()

            // Avanzamos a la siguiente pregunta solo si acertamos
            currentQuestionIndex++

            if (currentQuestionIndex >= TOTAL_QUESTIONS_TO_WIN) { // Asegúrate de usar la constante correcta
                victory() // Llamada a la victoria, no finishQuiz()
            } else {
                loadQuestion()
            }

        } else {
            // FALLO - REINICIO
            Toast.makeText(context, "Incorrecto. ¡Debes empezar de nuevo!", Toast.LENGTH_LONG).show()

            // Reiniciamos todo a cero
            restartQuiz()
        }
    }

    private fun restartQuiz() {
        currentQuestionIndex = 0
        correctAnswersCount = 0
        loadQuestion()
    }

    // Se llama al ganar el Quiz
    private fun victory() {
        binding.layoutQuizContainer.visibility = View.GONE
        binding.buttonBack.visibility = View.VISIBLE

        // Marcamos que el cofre se ha abierto (pero aún no se han cogido los alicates)
        isChestOpen = true

        Toast.makeText(context, "¡Has abierto el cofre!", Toast.LENGTH_SHORT).show()

        // CAMBIAR IMAGEN: Cofre abierto CON alicates
        // Asegúrate de tener esta imagen en drawable, por ejemplo: cofre_alicates_abierto.png/jpg
        // Si no la tienes, usa temporalmente otra y recuerda añadirla.
        binding.armarioBackground.setImageResource(R.drawable.cofre_alicates_abierto)
    }

    // Se llama al hacer clic en el cofre abierto
    private fun pickUpAlicates() {
        isAlicatesPicked = true


        SoundManager.playSound(requireContext(), R.raw.item_pickup)

        // CAMBIAR IMAGEN: Cofre vacío
        binding.armarioBackground.setImageResource(R.drawable.cofre_alicates_vacio)

        // AQUI: Lógica para añadir al inventario real
        // InventoryManager.addItem("alicates")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
