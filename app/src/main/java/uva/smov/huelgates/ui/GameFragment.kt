package uva.smov.huelgates.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import uva.smov.huelgates.R

class GameFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Simplemente infla el layout para este fragmento. ¡Nada más!
        return inflater.inflate(R.layout.fragment_game, container, false)
    }
}
