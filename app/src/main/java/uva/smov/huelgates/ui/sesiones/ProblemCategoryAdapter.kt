package uva.smov.huelgates.ui.sesiones

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.data.Problem
import uva.smov.huelgates.databinding.ItemProblemCategoryBinding

class ProblemCategoryAdapter(
    private val onCategoryClick: (Int) -> Unit
) : RecyclerView.Adapter<ProblemCategoryAdapter.CategoryViewHolder>() {

    private val categories = listOf(
        "Sala Piano (resultado numerico)",
        "Claustro (resultado numerico)",
        "Sótano (resultado numerico 4 cifras)",
        "Sala Capitular (tipo test)",
        "Iglesia (V o F)"
    )

    private var problems: List<Problem> = emptyList()

    inner class CategoryViewHolder(private val binding: ItemProblemCategoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(categoryTitle: String, categoryOrder: Int) {
            binding.textCategoryTitle.text = categoryTitle
            
            // Contar cuántos problemas hay para esta categoría (orden)
            val count = problems.count { it.ordenInt == categoryOrder } // Usando el getter seguro
            binding.textProblemCount.text = when (count) {
                0 -> "Sin problemas definidos"
                1 -> "1 problema definido"
                else -> "$count problemas definidos"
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
        holder.bind(categories[position], position + 1)
    }

    override fun getItemCount(): Int = categories.size

    fun updateProblems(newProblems: List<Problem>) {
        problems = newProblems
        notifyDataSetChanged() // Redibuja toda la lista con los nuevos contadores
    }
}
