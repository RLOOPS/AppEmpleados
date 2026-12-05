package ec.edu.indoamerica.appempleados.data

import ec.edu.indoamerica.appempleados.model.Departamentos
import ec.edu.indoamerica.appempleados.model.Empleado
import java.time.LocalDate

/**
 * Empleados de prueba para iniciar la app con datos.
 * Las cédulas cumplen el algoritmo de verificación (módulo 10).
 */
object DatosEjemplo {
    val empleados = listOf(
        Empleado(1, "María José", "Guamán Tituaña", "1722601810", "Coordinadora general",
            Departamentos.ADMINISTRACION, "maria.guaman@paisajesvivos.ec", "0991234567",
            1450.0, LocalDate.of(2023, 3, 1)),
        Empleado(2, "Luis Alberto", "Quishpe Andrango", "1729083012", "Guía nativo",
            Departamentos.GUIANZA, "luis.quishpe@paisajesvivos.ec", "0987654321",
            620.0, LocalDate.of(2024, 6, 15)),
        Empleado(3, "Ana Lucía", "Cabascango Pilataxi", "1736131861", "Investigadora de patrimonio",
            Departamentos.CONTENIDOS, "ana.cabascango@paisajesvivos.ec", "0998877665",
            980.0, LocalDate.of(2024, 1, 8)),
        Empleado(4, "Diego Fernando", "Morales Chicaiza", "1009139096", "Diseñador multimedia",
            Departamentos.DISENO, "diego.morales@paisajesvivos.ec", "0961122334",
            900.0, LocalDate.of(2025, 2, 3)),
        Empleado(5, "Carla Estefanía", "Paredes Lema", "1846030821", "Desarrolladora móvil",
            Departamentos.DESARROLLO, "carla.paredes@paisajesvivos.ec", "0975566778",
            1200.0, LocalDate.of(2025, 9, 22)),
        Empleado(6, "Jorge Iván", "Simbaña Tupiza", "1726281940", "Guía de aviturismo",
            Departamentos.GUIANZA, "jorge.simbana@paisajesvivos.ec", "0954433221",
            650.0, LocalDate.of(2026, 4, 10))
    )
}
