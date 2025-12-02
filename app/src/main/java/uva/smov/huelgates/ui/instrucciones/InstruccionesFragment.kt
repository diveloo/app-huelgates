package uva.smov.huelgates.ui.instrucciones

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import uva.smov.huelgates.R
import uva.smov.huelgates.databinding.FragmentInstruccionesBinding

class InstruccionesFragment : Fragment() {

    private var _binding: FragmentInstruccionesBinding? = null
    private val binding get() = _binding!!

    private lateinit var instruccionesAdapter: InstruccionesAdapter
    private val instruccionesList = mutableListOf<InstruccionItem>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInstruccionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prepararInstrucciones()

        instruccionesAdapter = InstruccionesAdapter(instruccionesList)
        binding.viewPagerInstrucciones.adapter = instruccionesAdapter

        TabLayoutMediator(binding.tabLayoutDots, binding.viewPagerInstrucciones) { _, _ -> }.attach()

        setupButtonListeners()

        binding.viewPagerInstrucciones.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                actualizarTextoBoton(position)
            }
        })
    }

    private fun prepararInstrucciones() {
        instruccionesList.add(
            InstruccionItem(
                R.drawable.instruccion1,
                "Desliza por el Entorno",
                "Deslízate por las diferentes salas en busca de los objetos y gemas para alzarte con la victoria"
            )
        )
        instruccionesList.add(
            InstruccionItem(
                R.drawable.instruccion2,
                "Resuelve los Puzzles",
                "Usa tu ingenio y los objetos de tu inventario para resolver los acertijos que bloquean tu camino."
            )
        )
        instruccionesList.add(
            InstruccionItem(
                R.drawable.instruccion3,
                "¿Estás atascado?",
                "Hay pistas disponibles en la esquina superior derecha. ¿Estás dispuesto a pagar el precio?"
            )
        )
        instruccionesList.add(
            InstruccionItem(
                R.drawable.instruccion4,
                "Álzate con la Victoria",
                "Tanto los errores como las pistas penalizan puntos, aunque un menor tiempo será mejor recompensado"
            )
        )
        instruccionesList.add(
            InstruccionItem(
                R.drawable.instruccion5,
                "¡Comienza la Aventura!",
                "El tiempo corre en tu contra. ¿Estás listo para descubrir los secretos de Huelgates y alzarte con la victoria?"
            )
        )
    }

    private fun setupButtonListeners() {
        binding.btnContinuar.setOnClickListener {
            val currentPage = binding.viewPagerInstrucciones.currentItem
            if (currentPage < instruccionesList.size - 1) {
                binding.viewPagerInstrucciones.currentItem = currentPage + 1
            } else {
                navegarAlJuego()
            }
        }

        binding.btnOmitir.setOnClickListener {
            navegarAlJuego()
        }
    }

    private fun actualizarTextoBoton(position: Int) {
        if (position == instruccionesList.size - 1) {
            binding.btnContinuar.text = "Comenzar"
        } else {
            binding.btnContinuar.text = "Continuar"
        }
    }

    private fun navegarAlJuego() {
        findNavController().navigate(R.id.action_instrucciones_to_game)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
