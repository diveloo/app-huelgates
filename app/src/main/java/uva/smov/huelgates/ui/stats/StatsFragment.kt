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
import androidx.recyclerview.widget.LinearLayoutManager
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentStatsBinding // Asegúrate de tener ViewBinding
import uva.smov.huelgates.ui.GameViewModel

class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StatsViewModel by viewModels()
    private val gameViewModel: GameViewModel by activityViewModels()

    private lateinit var rankingAdapter: RankingAdapter
    private var isOwner: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val idFromArgs = arguments?.getString("templateId")
        val idFromGame = gameViewModel.currentTemplateId.value

        isOwner = idFromArgs != null

        if (isOwner) {
            binding.btnBackStats.visibility = View.VISIBLE
            binding.btnBackStats.setOnClickListener {
                findNavController().navigateUp()
            }
        } else {
            binding.btnBackStats.visibility = View.GONE
        }

        setupRecyclerView()
        setupObservers()

        val idToLoad = idFromArgs ?: idFromGame

        if (!idToLoad.isNullOrBlank()) {
            viewModel.loadLeaderboard(idToLoad)
        } else {
            Toast.makeText(context, R.string.error_no_session_id.toString(), Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        rankingAdapter = RankingAdapter(isOwner) { game ->
            viewModel.deleteGame(game)
        }
        binding.recyclerRanking.apply {
            adapter = rankingAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupObservers() {
        viewModel.leaderboard.observe(viewLifecycleOwner) { gameList ->
            rankingAdapter.submitList(gameList)
            binding.emptyView.visibility = if (gameList.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.gameDeletedEvent.observe(viewLifecycleOwner) { hasBeenDeleted ->
            if (hasBeenDeleted) {
                Toast.makeText(context, "Equipo eliminado correctamente", Toast.LENGTH_SHORT).show()
                viewModel.onGameDeleted()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}