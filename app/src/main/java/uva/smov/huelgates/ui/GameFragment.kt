package uva.smov.huelgates.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomnavigation.BottomNavigationView
import uva.smov.huelgates.R

class GameFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Infla el layout para este fragmento
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Encuentra la BottomNavigationView que está en la Activity
        val bottomNav = activity?.findViewById<BottomNavigationView>(R.id.bottom_nav_view)

        // ¡La hacemos VISIBLE!
        bottomNav?.visibility = View.VISIBLE
    }
}
