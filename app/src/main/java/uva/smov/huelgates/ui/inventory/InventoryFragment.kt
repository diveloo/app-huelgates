package uva.smov.huelgates.ui.inventory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import uva.smov.huelgates.databinding.FragmentInventoryBinding
import uva.smov.huelgates.ui.GameViewModel

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    // 1. Estado Global (Datos crudos)
    private val gameViewModel: GameViewModel by activityViewModels()

    // 2. Lógica de Presentación
    private val viewModel: InventoryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observamos los cambios en el inventario global
        gameViewModel.inventoryItems.observe(viewLifecycleOwner) { items ->

            // ==================================================
            // 1. ACTUALIZAR ÚTILES (Incluida la LLAVE)
            // ==================================================

            // PALA
            val palaRes = viewModel.getPalaImageResource(items)
            if (palaRes != null) binding.itemPala.setImageResource(palaRes)
            else binding.itemPala.setImageDrawable(null)

            // LLAVE (¡ESTA ES LA QUE FALTABA!)
            val llaveRes = viewModel.getLlaveImageResource(items)
            if (llaveRes != null) binding.itemLlave.setImageResource(llaveRes)
            else binding.itemLlave.setImageDrawable(null)

            // PARTITURA
            val partituraRes = viewModel.getPartituraImageResource(items)
            if (partituraRes != null) binding.itemPartitura.setImageResource(partituraRes)
            else binding.itemPartitura.setImageDrawable(null)

            // LINTERNA
            val linternaRes = viewModel.getLinternaImageResource(items)
            if (linternaRes != null) binding.itemLinterna.setImageResource(linternaRes)
            else binding.itemLinterna.setImageDrawable(null)

            // ALICATES
            val alicatesRes = viewModel.getAlicatesImageResource(items)
            if (alicatesRes != null) binding.itemAlicates.setImageResource(alicatesRes)
            else binding.itemAlicates.setImageDrawable(null)


            // ==================================================
            // 2. ACTUALIZAR GEMAS
            // ==================================================

            val rojaRes = viewModel.getGemaRojaImageResource(items)
            if (rojaRes != null) binding.itemGemaRoja.setImageResource(rojaRes)
            else binding.itemGemaRoja.setImageDrawable(null)

            val azulRes = viewModel.getGemaAzulImageResource(items)
            if (azulRes != null) binding.itemGemaAzul.setImageResource(azulRes)
            else binding.itemGemaAzul.setImageDrawable(null)

            val moradaRes = viewModel.getGemaMoradaImageResource(items)
            if (moradaRes != null) binding.itemGemaMorada.setImageResource(moradaRes)
            else binding.itemGemaMorada.setImageDrawable(null)

            val naranjaRes = viewModel.getGemaNaranjaImageResource(items)
            if (naranjaRes != null) binding.itemGemaNaranja.setImageResource(naranjaRes)
            else binding.itemGemaNaranja.setImageDrawable(null)

            val verdeRes = viewModel.getGemaVerdeImageResource(items)
            if (verdeRes != null) binding.itemGemaVerde.setImageResource(verdeRes)
            else binding.itemGemaVerde.setImageDrawable(null)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
