package uva.smov.huelgates.ui.problemas

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import uva.smov.huelgates.R
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.ItemProblemBinding

class ProblemAdapter(
    private var problems: List<Problem>,
    private val onEditClick: (Problem) -> Unit, // Listener para el clic de edición
    private val onDeleteClick: (Problem) -> Unit // Listener para el clic de eliminación
) : RecyclerView.Adapter<ProblemAdapter.ProblemViewHolder>() {

    inner class ProblemViewHolder(private val binding: ItemProblemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(problem: Problem) {
            val context = itemView.context
            binding.textProblemId.text = context.getString(R.string.id_form) + " ${problem.problemId}"
            binding.textProblemDescription.text = problem.enunciado
            binding.textProblemSolution.text = context.getString(R.string.solucion_form) + " ${problem.solucion.toString()}"

            // Cargar imagen si existe
            if (problem.urlImagenAdjunta.isNotEmpty()) {
                binding.imageProblem.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(problem.urlImagenAdjunta)
                    .into(binding.imageProblem)
            } else {
                binding.imageProblem.visibility = View.GONE
            }
            if (!problem.pista.isNullOrEmpty()) {
                binding.textProblemHint.visibility = View.VISIBLE
                binding.textProblemHint.text = context.getString(R.string.pista_form) + " ${problem.pista}"
            } else {
                binding.textProblemHint.visibility = View.GONE
            }

            // Configurar el listener para el botón de edición
            binding.btnEditProblem.setOnClickListener {
                onEditClick(problem)
            }

            // Configurar el listener para el botón de eliminación
            binding.btnDeleteProblem.setOnClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle(R.string.dialog_eliminar_problema_titulo)
                    .setMessage(R.string.dialog_eliminar_problema_msg)
                    .setPositiveButton(R.string.eliminar) { _, _ ->
                        onDeleteClick(problem)
                    }
                    .setNegativeButton(R.string.cancelar, null)
                    .show()
            }

            // Mostrar opciones si es un problema de tipo test o V/F
            binding.optionsContainer.removeAllViews() // Limpiar vistas anteriores
            if ((problem.ordenInt == 4 || problem.ordenInt == 5) && !problem.opciones.isNullOrEmpty()) {
                binding.optionsContainer.visibility = View.VISIBLE
                problem.opciones.forEachIndexed { index, optionText ->
                    val textView = TextView(itemView.context).apply {
                        text = "$index - $optionText"
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        setPadding(8, 4, 8, 4)
                        setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Medium)
                    }
                    binding.optionsContainer.addView(textView)
                }
            } else {
                binding.optionsContainer.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProblemViewHolder {
        val binding = ItemProblemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProblemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProblemViewHolder, position: Int) {
        holder.bind(problems[position])
    }

    override fun getItemCount(): Int = problems.size

    fun updateProblems(newProblems: List<Problem>) {
        problems = newProblems
        notifyDataSetChanged()
    }
}
