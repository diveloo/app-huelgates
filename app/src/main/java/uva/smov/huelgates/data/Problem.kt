package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

/**
 * Representa un documento de la subcolección 'Problems' dentro de un 'Template'.
 * Los campos son nulables para evitar crashes si faltan en Firestore.
 */
data class Problem(
    val problemId: String? = null,

    @get:Exclude
    @DocumentId
    val documentId: String = "",

    val enunciado: String? = null,
    val solucion: Any? = null,
    val pista: String? = null,
    val orden: Any? = null,
    val opciones: List<String>? = null // Nuevo campo para las opciones
) {
    /**
     * Devuelve el valor de 'orden' como un Int de forma segura,
     * sea cual sea su tipo original en Firestore (String, Long, etc.).
     */
    @get:Exclude
    val ordenInt: Int
        get() = when (orden) {
            is Number -> orden.toInt()
            is String -> orden.toString().toIntOrNull() ?: 0
            else -> 0
        }
}
