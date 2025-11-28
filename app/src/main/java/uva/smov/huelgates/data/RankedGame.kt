package uva.smov.huelgates.data

/**
 * Contenedor que une los datos de un 'Game' con su 'rank' calculado para la clasificación.
 */
data class RankedGame(
    val game: Game,
    val rank: Int
)