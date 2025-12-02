package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Representa un documento de la colección 'Templates' en Firestore.
 */
data class Template(
    @DocumentId
    var templateId: String = "", // DEBE ser 'var' y SIN @get:Exclude
    var creadorId: String = "",
    var nombreSesion: String = "",
    var tiempoLimiteMin: Int = 0,
    var codigoAcceso: String = "",
    var activa: Boolean = false,
    @ServerTimestamp
    var fechaCreacion: Date? = null // DEBE ser 'var' para que @ServerTimestamp funcione
)
