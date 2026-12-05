package ec.edu.indoamerica.appempleados.model

import java.time.LocalDate

/**
 * Registro de un empleado. Los datos viven solo en memoria (ViewModel),
 * por eso el id lo asigna el ViewModel con un contador.
 */
data class Empleado(
    val id: Int,
    val nombres: String,
    val apellidos: String,
    val cedula: String,
    val cargo: String,
    val departamento: String,
    val correo: String,
    val telefono: String,
    val salario: Double,
    val fechaIngreso: LocalDate
) {
    val nombreCompleto: String get() = "$nombres $apellidos"

    val iniciales: String
        get() = "${nombres.firstOrNull() ?: ' '}${apellidos.firstOrNull() ?: ' '}".uppercase()
}

/** Departamentos de la organización (relacionados con el PIS Paisajes Vivos). */
object Departamentos {
    const val ADMINISTRACION = "Administración"
    const val GUIANZA = "Guianza turística"
    const val CONTENIDOS = "Contenidos y patrimonio"
    const val DISENO = "Diseño y multimedia"
    const val DESARROLLO = "Desarrollo tecnológico"

    val todos = listOf(ADMINISTRACION, GUIANZA, CONTENIDOS, DISENO, DESARROLLO)
}
