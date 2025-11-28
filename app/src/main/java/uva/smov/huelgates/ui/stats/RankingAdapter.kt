package uva.smov.huelgates.ui.stats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.data.Game
import uva.smov.huelgates.databinding.ItemRankingBinding // Crearemos este layout a continuación

class RankingAdapter : ListAdapter<Game, RankingAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRankingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    class ViewHolder(private val binding: ItemRankingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(game: Game, rank: Int) {
            binding.textRank.text = "#$rank"
            binding.textTeamName.text = game.nombreEquipo
            binding.textScore.text = String.format("%.0f pts", game.puntuacion)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Game>() {
        override fun areItemsTheSame(oldItem: Game, newItem: Game) = oldItem.gameId == newItem.gameId
        override fun areContentsTheSame(oldItem: Game, newItem: Game) = oldItem == newItem
    }
}