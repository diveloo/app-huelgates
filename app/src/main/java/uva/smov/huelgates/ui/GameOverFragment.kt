package uva.smov.huelgates.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R
import uva.smov.huelgates.ui.stats.RankingAdapter
import uva.smov.huelgates.ui.stats.StatsViewModel

class GameOverFragment : Fragment(R.layout.fragment_game_over) {

    // ViewModels
    private val gameViewModel: GameViewModel by activityViewModels()
    private val statsViewModel: StatsViewModel by viewModels()

    private lateinit var rankingAdapter: RankingAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        SoundManager.pauseMusic()

        val hasWon = arguments?.getBoolean("hasWon") ?: false

        // Referencias a las vistas
        val ivIcon = view.findViewById<ImageView>(R.id.iv_result_icon) // Referencia a la imagen
        val tvTitle = view.findViewById<TextView>(R.id.tv_game_result_title)
        val tvMessage = view.findViewById<TextView>(R.id.tv_game_result_message)
        val btnHome = view.findViewById<Button>(R.id.btn_back_to_home)

        // Referencias a las vistas de stats
        val tvScore = view.findViewById<TextView>(R.id.tv_stat_score)
        val tvTime = view.findViewById<TextView>(R.id.tv_stat_time)
        val tvLoc = view.findViewById<TextView>(R.id.tv_stat_hint_loc)
        val tvForm = view.findViewById<TextView>(R.id.tv_stat_hint_form)

        // Configurar UI Resultado (Texto e Icono)
        if (hasWon) {
            // VICTORIA
            tvTitle.text = "¡MISIÓN CUMPLIDA!"
            tvTitle.setTextColor(Color.parseColor("#388E3C")) // Verde
            tvMessage.text = "Has logrado colocar todas las gemas en la corona."

            // Cambiar icono a corona completa
            ivIcon.setImageResource(R.drawable.corona)
        } else {
            // DERROTA
            tvTitle.text = "¡TIEMPO AGOTADO!"
            tvTitle.setTextColor(Color.parseColor("#D32F2F")) // Rojo
            tvMessage.text = "Se acabó el tiempo. No has logrado completar la misión."

            // Cambiar icono a corona vacía
            ivIcon.setImageResource(R.drawable.corona_huecos)
        }

        // 1. CARGAR ESTADÍSTICAS DEL EQUIPO ACTUAL
        gameViewModel.loadFinalGameStats()

        gameViewModel.finalGameStats.observe(viewLifecycleOwner) { game ->
            if (game != null) {
                tvScore.text = "Puntuación: ${game.puntuacion.toInt()}"

                // Formatear tiempo (segundos a MM:SS)
                val min = game.tiempoEmpleadoSeg / 60
                val sec = game.tiempoEmpleadoSeg % 60
                tvTime.text = String.format("Tiempo: %02d:%02d", min, sec)

                tvLoc.text = "Pistas Ubic.: ${game.pistasUbicacion}"
                tvForm.text = "Pistas Fórm.: ${game.pistasFormula}"
            }
        }

        // 2. CARGAR RANKING (TABLA DE PUNTUACIONES)
        val rvScores = view.findViewById<RecyclerView>(R.id.rv_scores)
        rankingAdapter = RankingAdapter(isOwner = false) {}
        rvScores.adapter = rankingAdapter
        rvScores.layoutManager = LinearLayoutManager(context)

        val templateId = gameViewModel.currentTemplateId.value
        if (templateId != null) {
            statsViewModel.loadLeaderboard(templateId)
        }

        statsViewModel.leaderboard.observe(viewLifecycleOwner) { list ->
            rankingAdapter.submitList(list)
        }

        // Botón volver
        btnHome.setOnClickListener {
            // Importante: Resetear el estado del juego antes de volver al inicio
            gameViewModel.resetGameState()
            findNavController().navigate(R.id.action_gameOver_to_home)
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Importante: Resetear el estado del juego antes de volver al inicio
                gameViewModel.resetGameState()
                findNavController().navigate(R.id.action_gameOver_to_home)
            }
        })
    }
}
