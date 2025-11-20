package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId

/**
 * Representa un documento de la subcolección 'Problems' dentro de un 'Template'.
 */
data class Problem(
    @DocumentId
    val problemId: String = "",
    val enunciado: String = "",
    val solucion: String = "",
    val pista: String = "",
    val orden: Int = 0 // Campo para ordenar los problemas
)
