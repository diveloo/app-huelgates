package uva.smov.huelgates.ui.problemas

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.ItemProblemBinding

class ProblemAdapter(
    private var problems: List<Problem>,
    private val onEditClick: (Problem) -> Unit, // Listener para el clic de edición
    private val onDeleteClick: (Problem) -> Unit // Listener para el clic de eliminación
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

            // Configurar el listener para el botón de eliminación
            binding.btnDeleteProblem.setOnClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle("Eliminar Problema")
                    .setMessage("¿Estás seguro de que quieres eliminar este problema? Esta acción no se puede deshacer.")
                    .setPositiveButton("Eliminar") { _, _ ->
                        onDeleteClick(problem)
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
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
