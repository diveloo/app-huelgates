package uva.smov.huelgates.ui.stats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R
import uva.smov.huelgates.data.RankedGame
import uva.smov.huelgates.databinding.ItemRankingBinding

class RankingAdapter : ListAdapter<RankedGame, RankingAdapter.RankingViewHolder>(RankedGameDiffCallback()) {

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

            // Asignamos los textos
            binding.tvTeamName.text = game.nombreEquipo
            binding.tvPosition.text = "${rankedGame.rank}º"
            binding.tvScore.text = context.getString(R.string.puntos_abreviados, game.puntuacion.toInt())

            // --- CORRECCIÓN DE COLORES ---
            // Ahora usamos el 'rank' calculado.
            // Si hay cinco equipos con rango 1, el 'when' coincidirá con 1 para todos ellos.
            val positionColor = when (rankedGame.rank) {
                1 -> R.color.ranking_gold   // Todos los 1º -> Dorado
                2 -> R.color.ranking_silver // Todos los 2º -> Plateado
                3 -> R.color.ranking_bronze // Todos los 3º -> Bronce
                else -> R.color.ranking_default // Del 4º en adelante -> Marrón
            }

            binding.tvPosition.setTextColor(ContextCompat.getColor(context, positionColor))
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
