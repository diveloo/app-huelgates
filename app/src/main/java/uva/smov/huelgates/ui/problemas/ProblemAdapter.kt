package uva.smov.huelgates.ui.problemas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.ItemProblemBinding

class ProblemAdapter(
    private var problems: List<Problem>,
    private val onEditClick: (Problem) -> Unit // Listener para el clic de edición
) : RecyclerView.Adapter<ProblemAdapter.ProblemViewHolder>() {

    inner class ProblemViewHolder(private val binding: ItemProblemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(problem: Problem) {
            binding.textProblemId.text = "ID: ${problem.problemId}"
            binding.textProblemDescription.text = problem.enunciado
            binding.textProblemSolution.text = "Solución: ${problem.solucion.toString()}"

            // Configurar el listener para el botón de edición
            binding.btnEditProblem.setOnClickListener {
                onEditClick(problem)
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
