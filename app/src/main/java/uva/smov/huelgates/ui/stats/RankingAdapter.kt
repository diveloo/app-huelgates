package uva.smov.huelgates.ui.stats

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R
import uva.smov.huelgates.data.Game
import uva.smov.huelgates.data.RankedGame
import uva.smov.huelgates.databinding.ItemRankingBinding

class RankingAdapter(
    private val isOwner: Boolean,
    private val onDeleteClick: (Game) -> Unit
) : ListAdapter<RankedGame, RankingAdapter.RankingViewHolder>(RankedGameDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingViewHolder {
        val binding = ItemRankingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RankingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RankingViewHolder, position: Int) {
        val rankedGame = getItem(position)
        holder.bind(rankedGame)
    }

    inner class RankingViewHolder(private val binding: ItemRankingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(rankedGame: RankedGame) {
            val context = binding.root.context
            val game = rankedGame.game

            binding.tvTeamName.text = game.nombreEquipo
            binding.tvPosition.text = "${rankedGame.rank}º"
            binding.tvScore.text = "${game.puntuacion.toInt()}\nptos"
            binding.tvTeamMembers.text = game.integrantes.joinToString(", ")

            val positionColor = when (rankedGame.rank) {
                1 -> R.color.ranking_gold
                2 -> R.color.ranking_silver
                3 -> R.color.ranking_bronze
                else -> R.color.ranking_default
            }
            binding.tvPosition.setTextColor(ContextCompat.getColor(context, positionColor))

            if (isOwner) {
                binding.btnDeleteGame.visibility = View.VISIBLE
                binding.btnDeleteGame.setOnClickListener {
                    AlertDialog.Builder(context)
                        .setTitle("Eliminar Equipo")
                        .setMessage("¿Estás seguro de que quieres eliminar a '${game.nombreEquipo}' del ranking? Esta acción no se puede deshacer.")
                        .setPositiveButton("Eliminar") { _, _ ->
                            onDeleteClick(game)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
            } else {
                binding.btnDeleteGame.visibility = View.GONE
            }
        }
    }

    class RankedGameDiffCallback : DiffUtil.ItemCallback<RankedGame>() {
        override fun areItemsTheSame(oldItem: RankedGame, newItem: RankedGame): Boolean {
            return oldItem.game.gameId == newItem.game.gameId
        }

        override fun areContentsTheSame(oldItem: RankedGame, newItem: RankedGame): Boolean {
            return oldItem == newItem
        }
    }
}
