package ec.edu.indoamerica.appempleados.navigation

/** Rutas de Navigation Compose. El id del empleado viaja como argumento. */
object Rutas {
    const val LISTA = "lista"

    const val ARG_ID = "empleadoId"
    const val DETALLE = "detalle/{$ARG_ID}"
    const val FORMULARIO = "formulario?$ARG_ID={$ARG_ID}"

    fun detalle(id: Int) = "detalle/$id"

    /** Sin id = registro nuevo; con id = edición. */
    fun formulario(id: Int? = null) = if (id == null) "formulario" else "formulario?$ARG_ID=$id"
}
