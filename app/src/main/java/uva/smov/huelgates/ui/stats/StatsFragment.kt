package uva.smov.huelgates.ui.stats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.navigateUp
import androidx.recyclerview.widget.LinearLayoutManager
import uva.smov.huelgates.databinding.FragmentStatsBinding // Asegúrate de tener ViewBinding
import uva.smov.huelgates.ui.GameViewModel

class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    // ViewModel local para la lógica de esta pantalla
    private val viewModel: StatsViewModel by viewModels()

    // ViewModel compartido para obtener datos de la sesión (templateId)
    private val gameViewModel: GameViewModel by activityViewModels()

    private lateinit var rankingAdapter: RankingAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()

        // 1. Recuperar argumento manualmente del Bundle (Modo Consulta desde Sesiones)
        val idFromArgs = arguments?.getString("templateId")

        // 2. Recuperar del ViewModel (Modo Juego / Game Over)
        val idFromGame = gameViewModel.currentTemplateId.value

        // --- LÓGICA DE VISIBILIDAD DEL BOTÓN ATRÁS ---
        if (idFromArgs != null) {
            // Si HAY argumento, significa que venimos de "Sesiones" -> MOSTRAR BOTÓN
            binding.btnBackStats.visibility = View.VISIBLE
            binding.btnBackStats.setOnClickListener {
                findNavController().navigateUp()
            }
        } else {
            // Si NO hay argumento, venimos de una partida -> MANTENER OCULTO
            binding.btnBackStats.visibility = View.GONE
        }
        // ---------------------------------------------

        // Decidimos qué ID cargar
        val idToLoad = idFromArgs ?: idFromGame

        if (!idToLoad.isNullOrBlank()) {
            viewModel.loadLeaderboard(idToLoad)
        } else {
            Toast.makeText(context, "No se encontró ID de la sesión", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        rankingAdapter = RankingAdapter()
        binding.recyclerRanking.apply {
            adapter = rankingAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupObservers() {
        viewModel.leaderboard.observe(viewLifecycleOwner) { gameList ->
            // Cuando la lista de juegos llegue, la pasamos al adapter
            rankingAdapter.submitList(gameList)
            binding.emptyView.visibility = if (gameList.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            // Muestra un ProgressBar mientras se carga
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}