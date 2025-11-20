package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Representa un documento de la colección 'Templates' en Firestore.
 */
data class Template(
    @DocumentId
    val templateId: String = "",
    val creadorId: String = "",
    val nombreSesion: String = "",
    val tiempoLimiteMin: Int = 0,
    val codigoAcceso: String = "",
    val activa: Boolean = false,
    @ServerTimestamp
    val fechaCreacion: Date? = null // Se inicializa a null, Firebase lo establece en el servidor
)
