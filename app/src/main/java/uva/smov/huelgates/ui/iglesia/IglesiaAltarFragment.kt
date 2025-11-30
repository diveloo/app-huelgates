package uva.smov.huelgates.ui.iglesia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentIglesiaAltarBinding

class IglesiaAltarFragment : Fragment() {

    private var _binding: FragmentIglesiaAltarBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIglesiaAltarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonBackToIglesia.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.clickAreaCopa.setOnClickListener {
            findNavController().navigate(R.id.action_iglesiaAltarFragment_to_iglesiaCandelabrosFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
