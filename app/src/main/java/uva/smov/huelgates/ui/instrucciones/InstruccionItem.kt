package uva.smov.huelgates.ui.instrucciones

import androidx.annotation.DrawableRes

data class InstruccionItem(
    @DrawableRes val imagen: Int,
    val titulo: String,
    val descripcion: String
)
