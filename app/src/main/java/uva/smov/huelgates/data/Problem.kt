package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

/**
 * Representa un documento de la subcolección 'Problems' dentro de un 'Template'.
 */
data class Problem(
    // Esta propiedad ahora se mapeará al campo 'problemId' de tu documento en Firestore.
    val problemId: String = "",

    // Esta nueva propiedad guardará el ID real del documento, evitando conflictos.
    @get:Exclude
    @DocumentId
    val documentId: String = "",

    val enunciado: String = "",
    val solucion: Any = "",
    val pista: String = "",
    val orden: Any = 0 // Acepta cualquier tipo para evitar crashes
) {
    /**
     * Devuelve el valor de 'orden' como un Int de forma segura,
     * sea cual sea su tipo original en Firestore (String, Long, etc.).
     */
    @get:Exclude
    val ordenInt: Int
        get() = when (orden) {
            is Number -> orden.toInt()
            is String -> orden.toIntOrNull() ?: 0
            else -> 0
        }
}
