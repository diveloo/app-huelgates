package uva.smov.huelgates.data

/**
 * Enum que define el orden (ID numérico) de los problemas en la base de datos.
 * Esto evita usar números mágicos en el código.
 */
enum class ProblemOrder(val id: Int) {
    // Puedes añadir aquí todos los problemas que tengas
    PIANO(1),    // Ejemplo: si el claustro fuera el 1
    CLAUSTRO(2),  // Ejemplo
    SOTANO(3),  // Ejemplo
    IGLESIA(4),  // Ejemplo
    CAPITULAR(5);       // El que nos interesa ahora

    // Helper por si alguna vez necesitas buscar el Enum por su número
    companion object {
        fun fromId(id: Int): ProblemOrder? = entries.find { it.id == id }
    }
}
