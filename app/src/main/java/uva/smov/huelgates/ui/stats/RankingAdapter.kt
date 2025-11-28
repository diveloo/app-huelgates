package uva.smov.huelgates.ui.stats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R
import uva.smov.huelgates.data.Game
import uva.smov.huelgates.databinding.ItemRankingBinding

class RankingAdapter : ListAdapter<Game, RankingAdapter.RankingViewHolder>(GameDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingViewHolder {
        val binding = ItemRankingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RankingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RankingViewHolder, position: Int) {
        val game = getItem(position)
        holder.bind(game, position)
    }

    inner class RankingViewHolder(private val binding: ItemRankingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(game: Game, position: Int) {
            val context = binding.root.context

            // Asignar datos a las vistas
            binding.tvTeamName.text = game.nombreEquipo
            binding.tvPosition.text = "${position + 1}º"
            binding.tvScore.text = "${game.puntuacion.toInt()}\nptos"

            // --- Lógica para aplicar colores según la posición ---
            val positionColor = when (position) {
                0 -> R.color.ranking_gold // 1er puesto
                1 -> R.color.ranking_silver // 2º puesto
                2 -> R.color.ranking_bronze // 3er puesto
                else -> R.color.ranking_default // Resto de puestos
            }

            binding.tvPosition.setTextColor(ContextCompat.getColor(context, positionColor))
        }
    }

    class GameDiffCallback : DiffUtil.ItemCallback<Game>() {
        override fun areItemsTheSame(oldItem: Game, newItem: Game): Boolean {
            return oldItem.gameId == newItem.gameId
        }

        override fun areContentsTheSame(oldItem: Game, newItem: Game): Boolean {
            return oldItem == newItem
        }
    }
}