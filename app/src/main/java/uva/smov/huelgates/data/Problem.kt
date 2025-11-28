package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties // Importante: Evita crashes si hay campos extra en la BD
data class Problem(
    @get:PropertyName("problemID") @set:PropertyName("problemID")
    var problemId: String = "",

    var documentId: String = "",
    val enunciado: String = "",
    val solucion: Any? = "",
    val pista: String? = "",

    // TRUCO: Cámbialo a Any (Cualquiera) temporalmente.
    // Esto "se come" lo que sea que venga de Firebase (Number o String) sin explotar.
    val orden: Any? = 0,

    val urlImagenAdjunta: String = "",

    val activa: Boolean = true,
    val opciones: List<String>? = emptyList() // Cambiado a nullable
) {
    // Constructor vacío OBLIGATORIO para Firebase
    constructor() : this("", "", "", "", "", 0, "", true, emptyList())

    // Propiedad auxiliar para usar el número limpio en tu código
    @get:Exclude
    val ordenInt: Int
        get() {
            return when (orden) {
                is Number -> orden.toInt()
                is String -> orden.toIntOrNull() ?: 0
                else -> 0
            }
        }
}
