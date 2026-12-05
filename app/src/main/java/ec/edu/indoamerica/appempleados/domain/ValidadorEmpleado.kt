package ec.edu.indoamerica.appempleados.domain

import java.time.LocalDate

/** Campos del formulario; sirven como clave del mapa de errores. */
enum class Campo {
    NOMBRES, APELLIDOS, CEDULA, CARGO, DEPARTAMENTO, CORREO, TELEFONO, SALARIO, FECHA_INGRESO
}

/** Lo que el usuario escribió en el formulario, todavía sin convertir. */
data class DatosFormulario(
    val nombres: String = "",
    val apellidos: String = "",
    val cedula: String = "",
    val cargo: String = "",
    val departamento: String = "",
    val correo: String = "",
    val telefono: String = "",
    val salario: String = "",
    val fechaIngreso: LocalDate? = null
)

/**
 * Reglas de validación. No depende de Android, así se puede probar con JUnit
 * (ver ValidadorEmpleadoTest).
 */
object ValidadorEmpleado {

    const val OBLIGATORIO = "Este campo es obligatorio"

    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val regexNombre = Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ' ]{2,}$")
    private val regexTelefono = Regex("^0\\d{8,9}$")   // fijo (9) o celular (10)

    /** Devuelve un mapa vacío cuando todo es correcto. */
    fun validar(d: DatosFormulario, hoy: LocalDate = LocalDate.now()): Map<Campo, String> {
        val errores = mutableMapOf<Campo, String>()

        validarNombre(d.nombres, "nombres")?.let { errores[Campo.NOMBRES] = it }
        validarNombre(d.apellidos, "apellidos")?.let { errores[Campo.APELLIDOS] = it }
        validarCedula(d.cedula)?.let { errores[Campo.CEDULA] = it }

        if (d.cargo.isBlank()) errores[Campo.CARGO] = OBLIGATORIO
        if (d.departamento.isBlank()) errores[Campo.DEPARTAMENTO] = "Seleccione un departamento"

        validarCorreo(d.correo)?.let { errores[Campo.CORREO] = it }
        validarTelefono(d.telefono)?.let { errores[Campo.TELEFONO] = it }
        validarSalario(d.salario)?.let { errores[Campo.SALARIO] = it }

        when {
            d.fechaIngreso == null -> errores[Campo.FECHA_INGRESO] = "Seleccione la fecha de ingreso"
            d.fechaIngreso.isAfter(hoy) -> errores[Campo.FECHA_INGRESO] = "La fecha no puede ser futura"
        }
        return errores
    }

    fun validarNombre(valor: String, etiqueta: String): String? = when {
        valor.isBlank() -> OBLIGATORIO
        !regexNombre.matches(valor.trim()) -> "Ingrese $etiqueta válidos (solo letras)"
        else -> null
    }

    fun validarCedula(cedula: String): String? = when {
        cedula.isBlank() -> OBLIGATORIO
        cedula.length != 10 || !cedula.all { it.isDigit() } -> "La cédula debe tener 10 dígitos"
        !digitoVerificadorCorrecto(cedula) -> "Cédula no válida (dígito verificador incorrecto)"
        else -> null
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> OBLIGATORIO
        !regexCorreo.matches(correo.trim()) -> "Correo no válido (ej. nombre@dominio.com)"
        else -> null
    }

    fun validarTelefono(telefono: String): String? = when {
        telefono.isBlank() -> OBLIGATORIO
        !regexTelefono.matches(telefono) -> "Teléfono no válido (ej. 0991234567)"
        else -> null
    }

    fun validarSalario(salario: String): String? {
        if (salario.isBlank()) return OBLIGATORIO
        val valor = convertirSalario(salario) ?: return "El salario debe ser numérico"
        return if (valor <= 0.0) "El salario debe ser mayor a 0" else null
    }

    /** Acepta coma o punto como separador decimal. */
    fun convertirSalario(texto: String): Double? = texto.trim().replace(',', '.').toDoubleOrNull()

    /**
     * Algoritmo del Registro Civil del Ecuador (módulo 10):
     * provincia 01-24 o 30, tercer dígito < 6, coeficientes 2-1-2-1...
     */
    fun digitoVerificadorCorrecto(cedula: String): Boolean {
        val provincia = cedula.substring(0, 2).toInt()
        if (provincia !in 1..24 && provincia != 30) return false
        if (cedula[2].digitToInt() >= 6) return false

        var suma = 0
        for (i in 0 until 9) {
            var producto = cedula[i].digitToInt() * if (i % 2 == 0) 2 else 1
            if (producto > 9) producto -= 9
            suma += producto
        }
        val verificador = (10 - suma % 10) % 10
        return verificador == cedula[9].digitToInt()
    }
}
