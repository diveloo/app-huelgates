package uva.smov.huelgates.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Representa un documento de la colección 'Game' en Firestore, es decir, una partida jugada.
 */
data class Game(
    @DocumentId
    val gameId: String = "",
    val templateId: String = "",
    val nombreEquipo: String = "",
    val integrantes: List<String> = emptyList(),
    @ServerTimestamp
    val timestampInicio: Date? = null, // Firebase lo establece al crear
    val tiempoEmpleadoSeg: Int = 0,
    val puntuacion: Double = 0.0,
    val pistasUbicacion: Int = 0,
    val pistasFormula: Int = 0,
    val pistasResultado: Int = 0
)
