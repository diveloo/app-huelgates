package uva.smov.huelgates.ui.sesiones

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.ItemProblemCategoryBinding

class ProblemCategoryAdapter(
    private val categoryNames: ArrayList<String>, // Lista de nombres de categorías
    private val onCategoryClick: (Int) -> Unit
) : RecyclerView.Adapter<ProblemCategoryAdapter.CategoryViewHolder>() {

    private var problems: List<Problem> = emptyList()

    inner class CategoryViewHolder(private val binding: ItemProblemCategoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(categoryTitle: String, categoryOrder: Int) {
            val context = itemView.context
            binding.textCategoryTitle.text = categoryTitle
            
            // Contar cuántos problemas hay para esta categoría (orden)
            val count = problems.count { it.ordenInt == categoryOrder }
            binding.textProblemCount.text = when (count) {
                0 -> context.getString(R.string.count_no_problems)
                1 -> context.getString(R.string.count_one_problem)
                else -> context.getString(R.string.count_problems_fmt, count)
            }

            // Configurar el click listener para toda la tarjeta
            itemView.setOnClickListener {
                onCategoryClick(categoryOrder)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemProblemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        // El 'orden' en la BBDD es 1-5, la posición en la lista es 0-4
        holder.bind(categoryNames[position], position + 1)
    }

    override fun getItemCount(): Int = categoryNames.size

    fun updateProblems(newProblems: List<Problem>) {
        problems = newProblems
        notifyDataSetChanged() // Redibuja toda la lista con los nuevos contadores
    }
}
